#import <AppKit/AppKit.h>
#include <jni.h>

// The bundled JDK 17 stores its NSWindow in the platform peer. Resolve it
// on the AWT event thread, then retain the window in the AppKit queue block.
static jfieldID peerID, pointerID;
static jmethodID platformID;

static BOOL resolveWindowPeer(JNIEnv *env) {
    if (pointerID) return YES;
    jclass component = (*env)->FindClass(env, "java/awt/Component");
    if (!component) return NO;
    jclass peer = (*env)->FindClass(env, "sun/lwawt/LWWindowPeer");
    if (!peer) return NO;
    jclass holder = (*env)->FindClass(env, "sun/lwawt/macosx/CFRetainedResource");
    if (!holder) return NO;
    peerID = (*env)->GetFieldID(env, component, "peer", "Ljava/awt/peer/ComponentPeer;");
    if (!peerID) return NO;
    platformID = (*env)->GetMethodID(env, peer, "getPlatformWindow", "()Lsun/lwawt/PlatformWindow;");
    if (!platformID) return NO;
    pointerID = (*env)->GetFieldID(env, holder, "ptr", "J");
    return pointerID != NULL;
}

static NSWindow *awtWindow(JNIEnv *env, jobject source) {
    if (!resolveWindowPeer(env)) return nil;
    jobject peer = (*env)->GetObjectField(env, source, peerID);
    if (!peer) return nil;
    jobject platform = (*env)->CallObjectMethod(env, peer, platformID);
    if (!platform) return nil;
    return (__bridge NSWindow *)(void *)(intptr_t)(*env)->GetLongField(env, platform, pointerID);
}
