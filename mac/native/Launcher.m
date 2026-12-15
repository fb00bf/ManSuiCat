#import <Foundation/Foundation.h>
#import <ServiceManagement/ServiceManagement.h>
#include <unistd.h>

// ServiceManagement needs the signed app's bundle identity. The JVM has its own
// executable, so handle these requests here without starting another desktop pet.
API_AVAILABLE(macos(13.0))
static int loginItem(NSString *action) {
    SMAppService *service = SMAppService.mainAppService;
    BOOL enable = [action isEqualToString:@"enable"];
    BOOL disable = [action isEqualToString:@"disable"];
    BOOL migrate = [action isEqualToString:@"migrate"];
    BOOL legacy = [action isEqualToString:@"legacy-status"];
    if (!enable && !disable && !migrate && !legacy && ![action isEqualToString:@"status"]) return 2;

    SMAppServiceStatus status = service.status;
    NSError *error = nil;
    // On a fresh installation there may be no background task record yet.
    BOOL absent = status == SMAppServiceStatusNotRegistered || status == SMAppServiceStatusNotFound;
    if (legacy || (migrate && absent)) {
        // Java checked ownership of this exact file. Respect any system veto.
        NSString *path = [NSHomeDirectory() stringByAppendingPathComponent:
                          @"Library/LaunchAgents/org.mansui.cat.login.plist"];
        BOOL allowed = [SMAppService statusForLegacyURL:[NSURL fileURLWithPath:path]] == SMAppServiceStatusEnabled;
        if (legacy || !allowed) {
            puts(allowed ? "enabled" : "disabled");
            return 0;
        }
    }
    if ((enable || migrate) && absent) {
        [service registerAndReturnError:&error];
        status = service.status;
    } else if (disable && (status == SMAppServiceStatusEnabled || status == SMAppServiceStatusRequiresApproval)) {
        [service unregisterAndReturnError:&error];
        status = service.status;
    }
    if (error) fprintf(stderr, "ManSuiCat login item: %s\n", error.description.UTF8String);
    switch (status) {
        case SMAppServiceStatusEnabled:
            if (disable) return 1;
            puts("enabled");
            return 0;
        case SMAppServiceStatusNotRegistered:
        case SMAppServiceStatusNotFound:
            if (enable || migrate) return 1;
            puts("disabled");
            return 0;
        case SMAppServiceStatusRequiresApproval:
            if (disable) return 1;
            if (enable) [SMAppService openSystemSettingsLoginItems];
            puts("approval");
            return 0;
        default:
            fprintf(stderr, "ManSuiCat login item unavailable (%ld)\n", (long)status);
            return 1;
    }
}

// A Mach-O entry point retains its signature when ZIP tools discard file attributes.
int main(int argc, const char *argv[]) {
    @autoreleasepool {
        BOOL request = argc > 1 && strcmp(argv[1], "--login-item") == 0;
        const char *mode = "legacy";
        if (@available(macOS 13.0, *)) {
            if (request) return argc == 3 ? loginItem(@(argv[2])) : 2;
            mode = "native";
        } else if (request) {
            return 2;
        }
        NSString *script = [NSBundle.mainBundle.resourcePath stringByAppendingPathComponent:@"launch.sh"];
        if (!script) return 1;
        execl("/bin/bash", "bash", script.fileSystemRepresentation, mode, (char *)NULL);
        perror("ManSuiCat launch");
        return 1;
    }
}
