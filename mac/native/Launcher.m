#import <Foundation/Foundation.h>
#include <unistd.h>

// A Mach-O entry point retains its signature when ZIP tools discard file attributes.
int main(void) {
    @autoreleasepool {
        NSString *script = [NSBundle.mainBundle.resourcePath stringByAppendingPathComponent:@"launch.sh"];
        if (!script) return 1;
        execl("/bin/bash", "bash", script.fileSystemRepresentation, (char *)NULL);
        perror("ManSuiCat launch");
        return 1;
    }
}
