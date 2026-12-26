#import "AWTWindow.h"

extern void GlassPresent(void *, void *, int, int, int, int, long long);
extern void GlassRemove(void *);
#define METHOD(name) Java_com_group_1finity_mascot_mac_Glass_##name

JNIEXPORT jboolean JNICALL METHOD(ready)(JNIEnv *env, jclass type) {
    if (@available(macOS 26.0, *)) return resolveWindowPeer(env);
    return JNI_FALSE;
}
JNIEXPORT jboolean JNICALL METHOD(display)(JNIEnv *env, jclass type, jobject source, jintArray array,
                                           jint width, jint height, jint crop, jint alpha, jlong key) {
    @autoreleasepool {
        NSWindow *window = awtWindow(env, source);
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
    NSWindow *window = awtWindow(env, source);
    if (window)
        dispatch_async(dispatch_get_main_queue(), ^{
          GlassRemove((__bridge void *)window);
        });
}
