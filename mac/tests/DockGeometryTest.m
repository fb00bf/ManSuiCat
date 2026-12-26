// Exercise the search with synthetic window hit masks, without an active Dock.
#import "../native/DockGeometry.m"
#include <assert.h>

static void checkInterval(CGRect screen, NSInteger start, NSInteger end, BOOL valid) {
    __block int queries = 0;
    CGRect result = dockInterval(screen, 89, ^BOOL(NSInteger x) {
        assert(x >= CGRectGetMinX(screen) && x < CGRectGetMaxX(screen));
        ++queries;
        return x >= start && x < end;
    });
    assert(queries < 32);
    if (valid) {
        CGRect expected = CGRectMake(start, CGRectGetMaxY(screen) - 89, end - start, 89);
        assert(CGRectEqualToRect(result, expected));
    } else {
        assert(CGRectIsNull(result));
    }
}

int main(void) {
    CGRect display = CGRectMake(0, 0, 1800, 1169);
    checkInterval(display, 125, 1675, YES);
    checkInterval(display, 0, 410, YES);
    checkInterval(display, 1390, 1800, YES);
    checkInterval(CGRectMake(-1000, -100, 1000, 900), -950, -50, YES);
    checkInterval(CGRectMake(1800, 50, 1601, 900), 1890, 3312, YES);
    checkInterval(display, 0, 0, NO);
    checkInterval(display, 0, 1800, NO);
    checkInterval(display, 890, 910, NO);
    checkInterval(display, 205, 1630, NO);  // Partially obscured by other windows.

    __block BOOL seenLeft = NO;
    CGRect moving = dockInterval(display, 89, ^BOOL(NSInteger x) {
        if (x == 125) {
            if (seenLeft) return NO;
            seenLeft = YES;
        }
        return x >= 125 && x < 1675;
    });
    assert(CGRectIsNull(moving));
    return 0;
}
