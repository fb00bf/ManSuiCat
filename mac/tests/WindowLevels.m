#import <AppKit/AppKit.h>
#include <limits.h>
#include <stdlib.h>

// Read WindowServer's actual ordering for this test's windows only.
int main(int argc, char **argv) {
    if (argc != 3) return 2;
    @autoreleasepool {
        pid_t pid = atoi(argv[1]);
        int expected = atoi(argv[2]);
        CGWindowLevel dock = CGWindowLevelForKey(kCGDockWindowLevelKey);
        NSArray *windows = CFBridgingRelease(CGWindowListCopyWindowInfo(
            kCGWindowListOptionOnScreenOnly | kCGWindowListExcludeDesktopElements, kCGNullWindowID));
        int found = 0, previous = INT_MAX;
        for (NSDictionary *window in windows) {
            if ([window[(__bridge NSString *)kCGWindowOwnerPID] intValue] != pid ||
                [window[(__bridge NSString *)kCGWindowAlpha] doubleValue] <= 0) continue;
            CGRect bounds;
            NSDictionary *frame = window[(__bridge NSString *)kCGWindowBounds];
            if (!frame || !CGRectMakeWithDictionaryRepresentation((__bridge CFDictionaryRef)frame, &bounds)) continue;
            // The 100 pt menu must appear before the 128 pt sprite, even
            // when the sprite has been hidden and shown again.
            if (bounds.size.width != 128 && bounds.size.width != 100) continue;
            if (bounds.size.width != (found == 0 && expected == 2 ? 100 : 128)) return 1;
            int level = [window[(__bridge NSString *)kCGWindowLayer] intValue];
            fprintf(stderr, "%s: level %d (Dock %d)\n", bounds.size.width == 128 ? "Pet" : "Menu", level, dock);
            if (level <= dock || level >= previous) return 1;
            previous = level;
            found++;
        }
        return found == expected ? 0 : 1;
    }
}
