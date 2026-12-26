#import <AppKit/AppKit.h>
#import <ApplicationServices/ApplicationServices.h>
#include <jni.h>
#include <unistd.h>
#import "AWTWindow.h"

static NSString *const dockID = @"com.apple.dock";

// AWT's floating level is below the Dock. Set the level once per show,
// without making the sprite key or repeatedly moving it to the front.
JNIEXPORT void JNICALL Java_org_mansui_macos_Geometry_setOverlayLevel(
        JNIEnv *env, jclass type, jobject source, jboolean menu) {
    (void)type;
    NSWindow *window = awtWindow(env, source);
    if (!window) return;
    dispatch_async(dispatch_get_main_queue(), ^{
        if (!window.contentView) return;
        NSWindowCollectionBehavior behavior = window.collectionBehavior;
        behavior &= ~(NSWindowCollectionBehaviorMoveToActiveSpace | NSWindowCollectionBehaviorFullScreenPrimary |
                      NSWindowCollectionBehaviorFullScreenNone);
        window.collectionBehavior = behavior | NSWindowCollectionBehaviorCanJoinAllSpaces |
                                    NSWindowCollectionBehaviorFullScreenAuxiliary;
        window.level = CGWindowLevelForKey(kCGOverlayWindowLevelKey) + (menu ? 1 : 0);
    });
}

// These bubbles must never intercept a click intended for another app or pet.
JNIEXPORT jboolean JNICALL Java_org_mansui_macos_Geometry_passThrough(
        JNIEnv *env, jclass type, jobject source) {
    (void)type;
    NSWindow *window = awtWindow(env, source);
    if (!window) return JNI_FALSE;
    dispatch_async(dispatch_get_main_queue(), ^{ window.ignoresMouseEvents = YES; });
    return JNI_TRUE;
}

// The active application alone is insufficient: macOS can keep it active
// after its last window is minimized. Require the front visible window's PID.
JNIEXPORT jstring JNICALL Java_org_mansui_macos_Geometry_foregroundBundle(
        JNIEnv *env, jclass type, jint pid) {
    (void)type;
    @autoreleasepool {
        NSRunningApplication *app = NSWorkspace.sharedWorkspace.frontmostApplication;
        if (!app || app.hidden || app.processIdentifier != pid || !app.bundleIdentifier) return NULL;
        return (*env)->NewStringUTF(env, app.bundleIdentifier.UTF8String);
    }
}

// WindowServer orders these front to back, even when a menu or an accessory
// app temporarily owns keyboard focus. Read geometry only, in AWT screen points.
JNIEXPORT jint JNICALL Java_org_mansui_macos_Geometry_frontWindow(
        JNIEnv *env, jclass type, jintArray output, jboolean required) {
    (void)type;
    if (!output || (*env)->GetArrayLength(env, output) < 6) return 0;
    // Mouse-down bypasses idle throttling immediately, including live resize.
    if (!required && !CGEventSourceButtonState(kCGEventSourceStateCombinedSessionState, kCGMouseButtonLeft)) {
        return -1;
    }
    @autoreleasepool {
        NSArray *windows = CFBridgingRelease(CGWindowListCopyWindowInfo(
            kCGWindowListOptionOnScreenOnly | kCGWindowListExcludeDesktopElements, kCGNullWindowID));
        for (NSDictionary *window in windows) {
            if ([window[(__bridge NSString *)kCGWindowLayer] intValue] != 0 ||
                [window[(__bridge NSString *)kCGWindowAlpha] doubleValue] <= 0) continue;
            pid_t pid = [window[(__bridge NSString *)kCGWindowOwnerPID] intValue];
            int number = [window[(__bridge NSString *)kCGWindowNumber] intValue];
            if (pid <= 0 || pid == getpid() || !number) continue;
            NSDictionary *bounds = window[(__bridge NSString *)kCGWindowBounds];
            CGRect rect;
            if (!bounds || !CGRectMakeWithDictionaryRepresentation((__bridge CFDictionaryRef)bounds, &rect) ||
                CGRectIsEmpty(rect) || CGRectIsInfinite(rect)) continue;
            NSRunningApplication *owner = [NSRunningApplication runningApplicationWithProcessIdentifier:pid];
            if (!owner || owner.activationPolicy != NSApplicationActivationPolicyRegular) continue;
            jint x = (jint)floor(CGRectGetMinX(rect));
            jint y = (jint)floor(CGRectGetMinY(rect));
            jint frame[] = {pid, number, x, y, (jint)ceil(CGRectGetMaxX(rect)) - x,
                            (jint)ceil(CGRectGetMaxY(rect)) - y};
            (*env)->SetIntArrayRegion(env, output, 0, 6, frame);
            return 1;
        }
        return 0;
    }
}

static id attribute(AXUIElementRef element, CFStringRef name) {
    CFTypeRef value = NULL;
    if (AXUIElementCopyAttributeValue(element, name, &value) != kAXErrorSuccess) return nil;
    return CFBridgingRelease(value);
}

static BOOL readValue(id value, AXValueType type, void *out) {
    return value && CFGetTypeID((__bridge CFTypeRef)value) == AXValueGetTypeID() &&
           AXValueGetValue((__bridge AXValueRef)value, type, out);
}

static CGRect windowFrame(AXUIElementRef window) {
    CGRect frame;
    if (readValue(attribute(window, CFSTR("AXFrame")), kAXValueTypeCGRect, &frame)) return frame;
    if (readValue(attribute(window, kAXPositionAttribute), kAXValueTypeCGPoint, &frame.origin) &&
        readValue(attribute(window, kAXSizeAttribute), kAXValueTypeCGSize, &frame.size)) return frame;
    return CGRectNull;
}

static BOOL setPosition(AXUIElementRef window, CGPoint point) {
    AXValueRef value = AXValueCreate(kAXValueTypeCGPoint, &point);
    if (!value) return NO;
    AXError error = AXUIElementSetAttributeValue(window, kAXPositionAttribute, value);
    CFRelease(value);
    return error == kAXErrorSuccess;
}

// A floating menu may obscure the focused window. Match both PID and geometry
// before carrying out a move requested by the original window actions.
JNIEXPORT jboolean JNICALL Java_org_mansui_macos_Geometry_moveWindow(
        JNIEnv *env, jclass type, jintArray expected, jint x, jint y) {
    (void)type;
    if (!expected || (*env)->GetArrayLength(env, expected) < 6 || !AXIsProcessTrusted()) return JNI_FALSE;
    @autoreleasepool {
        jint frame[6];
        (*env)->GetIntArrayRegion(env, expected, 0, 6, frame);
        if (frame[0] <= 0 || NSWorkspace.sharedWorkspace.frontmostApplication.processIdentifier != frame[0]) return JNI_FALSE;
        AXUIElementRef app = AXUIElementCreateApplication(frame[0]);
        if (!app) return JNI_FALSE;
        AXUIElementSetMessagingTimeout(app, 0.1f);
        __attribute__((objc_precise_lifetime)) id focused = attribute(app, kAXFocusedWindowAttribute);
        CFRelease(app);
        if (!focused) return JNI_FALSE;
        AXUIElementRef window = (__bridge AXUIElementRef)focused;
        AXUIElementSetMessagingTimeout(window, 0.1f);
        CGRect bounds = CGRectMake(frame[2], frame[3], frame[4], frame[5]);
        return CGRectEqualToRect(bounds, windowFrame(window)) && setPosition(window, CGPointMake(x, y));
    }
}

JNIEXPORT void JNICALL Java_org_mansui_macos_Geometry_restoreWindows(
        JNIEnv *env, jclass type, jint pid, jint x, jint y, jint width, jint height) {
    (void)env;
    (void)type;
    if (pid <= 0 || !AXIsProcessTrusted()) return;
    @autoreleasepool {
        AXUIElementRef app = AXUIElementCreateApplication(pid);
        if (!app) return;
        AXUIElementSetMessagingTimeout(app, 0.1f);
        NSArray *windows = attribute(app, kAXWindowsAttribute);
        CFRelease(app);
        CGRect screen = CGRectMake(x, y, width, height);
        for (id element in windows) {
            AXUIElementRef window = (__bridge AXUIElementRef)element;
            AXUIElementSetMessagingTimeout(window, 0.1f);
            CGRect frame = windowFrame(window);
            if (!CGRectIsEmpty(frame) && !CGRectIntersectsRect(screen, frame)) setPosition(window, screen.origin);
        }
    }
}

// Recent versions of macOS can expose a full-screen compositing window for the
// Dock. Its accessibility list, in contrast, spans only the actual items.
static CGRect measuredFrame(CGRect screen, int inset) {
    if (!AXIsProcessTrusted()) return CGRectNull;  // Never trigger a permission dialog.
    NSRunningApplication *app = [NSRunningApplication runningApplicationsWithBundleIdentifier:dockID].firstObject;
    if (!app || app.processIdentifier <= 0) return CGRectNull;
    AXUIElementRef dock = AXUIElementCreateApplication(app.processIdentifier);
    if (!dock) return CGRectNull;
    AXUIElementSetMessagingTimeout(dock, 0.1f);
    NSArray *children = attribute(dock, kAXChildrenAttribute);
    CFRelease(dock);
    for (id child in children) {
        AXUIElementRef list = (__bridge AXUIElementRef)child;
        AXUIElementSetMessagingTimeout(list, 0.1f);
        if (![attribute(list, kAXRoleAttribute) isEqual:(__bridge NSString *)kAXListRole]) continue;
        CGRect frame = windowFrame(list);
        if (CGRectIsNull(frame)) continue;

        // AX includes padding above the icon row. Use the screen inset for
        // height, and only accept a horizontal list at this display's bottom.
        CGFloat top = CGRectGetMaxY(screen) - inset;
        if (frame.size.width > frame.size.height && CGRectGetMinY(frame) < top + inset / 2.0 &&
            CGRectGetMaxY(frame) > top && CGRectContainsPoint(screen, CGPointMake(CGRectGetMidX(frame),
                                                                               CGRectGetMidY(frame)))) {
            return CGRectIntersection(frame, screen);
        }
    }
    return CGRectNull;
}

// At half height the Dock is one continuous interval, including its corners.
// Probe the middle and both ends to support centered and pinned Docks.
static CGRect dockInterval(CGRect screen, int inset, BOOL (^hit)(NSInteger)) {
    NSInteger start = CGRectGetMinX(screen), end = CGRectGetMaxX(screen);
    if (end - start <= inset) return CGRectNull;
    NSInteger seed = start + (end - start) / 2;
    if (!hit(seed)) {
        seed = start + inset / 2;
        if (!hit(seed)) {
            seed = end - 1 - inset / 2;
            if (!hit(seed)) return CGRectNull;
        }
    }

    NSInteger left = start, right = seed;
    while (left < right) {
        NSInteger mid = left + (right - left) / 2;
        if (hit(mid)) right = mid;
        else left = mid + 1;
    }
    NSInteger first = left;
    right = end;
    left = seed + 1;
    while (left < right) {
        NSInteger mid = left + (right - left) / 2;
        if (hit(mid)) left = mid + 1;
        else right = mid;
    }
    // Ignore whole-screen hit masks, partial overlays and changing boundaries.
    if (right - first <= inset || (first == start && right == end) ||
        (first > start + inset && right < end - inset && labs((first - start) - (end - right)) > 2) ||
        !hit(first) || !hit(right - 1) || (first > start && hit(first - 1)) ||
        (right < end && hit(right))) return CGRectNull;
    return CGRectMake(first, CGRectGetMaxY(screen) - inset, right - first, inset);
}

// WindowServer hit testing follows the actual Dock shape, even when its
// compositing window covers the entire display. No events are generated.
static CGRect hitTestFrame(CGRect screen, int inset) {
    pid_t pid = [NSRunningApplication runningApplicationsWithBundleIdentifier:dockID].firstObject.processIdentifier;
    if (pid <= 0) return CGRectNull;
    NSArray *windows = CFBridgingRelease(CGWindowListCopyWindowInfo(kCGWindowListOptionOnScreenOnly, kCGNullWindowID));
    NSInteger above = 0;
    NSMutableSet *targets = [NSMutableSet set];
    for (NSDictionary *window in windows) {
        NSNumber *number = window[(__bridge NSString *)kCGWindowNumber];
        if ([window[(__bridge NSString *)kCGWindowOwnerPID] intValue] == pid &&
            [window[(__bridge NSString *)kCGWindowLayer] intValue] == kCGDockWindowLevel) {
            [targets addObject:number];
        } else if (!targets.count) {
            // Start immediately below the preceding window to skip our own pets.
            above = number.integerValue;
        }
    }
    if (!targets.count) return CGRectNull;

    CGRect (^measure)(void) = ^{
        NSScreen *primary = NSScreen.screens.firstObject;
        if (!primary) return CGRectNull;
        CGFloat y = NSMaxY(primary.frame) - CGRectGetMaxY(screen) + inset / 2.0;
        return dockInterval(screen, inset, ^BOOL(NSInteger x) {
            NSInteger number = [NSWindow windowNumberAtPoint:NSMakePoint(x, y) belowWindowWithWindowNumber:above];
            return [targets containsObject:@(number)];
        });
    };
    if (NSThread.isMainThread) return measure();
    // AWT and AppKit can be waiting on one another. Never dispatch_sync.
    dispatch_semaphore_t finished = dispatch_semaphore_create(0);
    __block CGRect result;
    dispatch_async(dispatch_get_main_queue(), ^{
        result = measure();
        dispatch_semaphore_signal(finished);
    });
    if (dispatch_semaphore_wait(finished, dispatch_time(DISPATCH_TIME_NOW, 25 * NSEC_PER_MSEC))) return CGRectNull;
    return result;
}

// As a last resort, estimate from Dock preferences and unpinned running
// applications. Only counts are returned. No titles, paths or IDs are stored.
static CGRect estimatedFrame(CGRect screen, int inset) {
    NSDictionary *prefs = [NSUserDefaults.standardUserDefaults persistentDomainForName:dockID];
    NSArray *pinned = prefs[@"persistent-apps"];
    NSArray *other = prefs[@"persistent-others"];
    if (!pinned || !other) return CGRectNull;
    NSArray *recent = [prefs[@"show-recents"] isEqual:@NO] ? @[] : prefs[@"recent-apps"];
    NSMutableSet *known = [NSMutableSet setWithObject:@"com.apple.finder"];
    for (NSDictionary *tile in [pinned arrayByAddingObjectsFromArray:recent ?: @[]]) {
        NSString *bundle = tile[@"tile-data"][@"bundle-identifier"];
        if (bundle) [known addObject:bundle];
    }
    NSUInteger extra = 0;
    if (![prefs[@"static-only"] boolValue]) {
        for (NSRunningApplication *app in NSWorkspace.sharedWorkspace.runningApplications) {
            if (app.activationPolicy != NSApplicationActivationPolicyRegular) continue;
            NSString *bundle = app.bundleIdentifier;
            if (!bundle || [known containsObject:bundle]) continue;
            [known addObject:bundle];
            ++extra;
        }
    }

    // Finder and Trash are implicit. Separators take about 45% of an icon
    // pitch. The reported inset also accounts for automatic icon shrinking.
    CGFloat tiles = pinned.count + recent.count + extra + other.count + 2;
    CGFloat separators = (recent.count + extra > 0) ? 2 : 1;
    CGFloat size = [prefs[@"tilesize"] doubleValue];
    CGFloat pitch = size > 0 ? size + 4 : MAX(1, inset - 22);
    if (NSProcessInfo.processInfo.operatingSystemVersion.majorVersion >= 26 && inset > 22) {
        pitch = MIN(pitch, inset - 22);
    }
    CGFloat width = MIN(screen.size.width, round((tiles + separators * 0.45) * pitch + 17));
    CGFloat x = round(CGRectGetMidX(screen) - width / 2);
    if ([prefs[@"pinning"] isEqual:@"start"]) x = CGRectGetMinX(screen);
    if ([prefs[@"pinning"] isEqual:@"end"]) x = CGRectGetMaxX(screen) - width;
    return CGRectMake(x, CGRectGetMaxY(screen) - inset, width, inset);
}

// 2 = measured, 1 = estimated, 0 = no visible bottom Dock or no usable span.
JNIEXPORT jint JNICALL Java_org_mansui_macos_Geometry_dockSpan(
        JNIEnv *env, jclass type, jint screenX, jint screenY, jint width, jint height,
        jint bottomInset, jintArray output) {
    (void)type;
    if (!output || (*env)->GetArrayLength(env, output) < 2) return 0;
    if (width <= 0 || bottomInset <= 3 || bottomInset >= height) return 0;
    @autoreleasepool {
        // The shared layout task samples each display once a second.
        CGRect screen = CGRectMake(screenX, screenY, width, height);
        CGRect frame = measuredFrame(screen, bottomInset);
        if (CGRectIsNull(frame)) frame = hitTestFrame(screen, bottomInset);
        int source = 2;
        if (CGRectIsNull(frame)) {
            frame = estimatedFrame(screen, bottomInset);
            if (CGRectIsNull(frame)) return 0;
            source = 1;
        }
        jint span[] = {(jint)floor(CGRectGetMinX(frame)), (jint)ceil(CGRectGetMaxX(frame))};
        (*env)->SetIntArrayRegion(env, output, 0, 2, span);
        return source;
    }
}
