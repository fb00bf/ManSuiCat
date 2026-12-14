#import <AppKit/AppKit.h>
#import <jni.h>

extern void GlassPresent(void *, void *, int, int, int, int, long long);
extern void GlassRemove(void *);
#define METHOD(name) Java_com_group_1finity_mascot_mac_Glass_##name

// Access only on the AWT event thread. The window remains retained while
// AppKit updates its overlay on the main queue. Tied to the bundled JDK 17.
static jfieldID peerID, pointerID;
static jmethodID platformID;
JNIEXPORT jboolean JNICALL METHOD(ready)(JNIEnv *env, jclass type) {
    if (@available(macOS 26.0, *)) {
        jclass component = (*env)->FindClass(env, "java/awt/Component");
        jclass peer = (*env)->FindClass(env, "sun/lwawt/LWWindowPeer");
        jclass holder = (*env)->FindClass(env, "sun/lwawt/macosx/CFRetainedResource");
        if (!component || !peer || !holder)
            return JNI_FALSE;
        peerID = (*env)->GetFieldID(env, component, "peer", "Ljava/awt/peer/ComponentPeer;");
        platformID = (*env)->GetMethodID(env, peer, "getPlatformWindow", "()Lsun/lwawt/PlatformWindow;");
        pointerID = (*env)->GetFieldID(env, holder, "ptr", "J");
        return peerID && platformID && pointerID;
    }
    return JNI_FALSE;
}
static NSWindow *owner(JNIEnv *env, jobject source) {
    jobject peer = (*env)->GetObjectField(env, source, peerID);
    if (!peer)
        return nil;
    jobject platform = (*env)->CallObjectMethod(env, peer, platformID);
    if (!platform)
        return nil;
    return (__bridge NSWindow *)(void *)(intptr_t)(*env)->GetLongField(env, platform, pointerID);
}
JNIEXPORT jboolean JNICALL METHOD(display)(JNIEnv *env, jclass type, jobject source, jintArray array,
                                           jint width, jint height, jint crop, jint alpha, jlong key) {
    @autoreleasepool {
        NSWindow *window = owner(env, source);
        if (!window || !array || (*env)->GetArrayLength(env, array) < width * height)
            return JNI_FALSE;
        NSMutableData *bytes = [NSMutableData dataWithLength:(NSUInteger)width * height * 4];
        (*env)->GetIntArrayRegion(env, array, 0, width * height, bytes.mutableBytes);
        dispatch_async(dispatch_get_main_queue(), ^{
          if (window.contentView)
              GlassPresent((__bridge void *)window, bytes.mutableBytes, width, height, crop, alpha, key);
        });
        return JNI_TRUE;
    }
}
JNIEXPORT void JNICALL METHOD(clear)(JNIEnv *env, jclass type, jobject source) {
    NSWindow *window = owner(env, source);
    if (window)
        dispatch_async(dispatch_get_main_queue(), ^{
          GlassRemove((__bridge void *)window);
        });
}
