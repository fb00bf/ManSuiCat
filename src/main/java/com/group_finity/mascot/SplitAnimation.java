package com.group_finity.mascot;

import com.group_finity.mascot.animation.Animation;
import com.group_finity.mascot.environment.Border;
import com.group_finity.mascot.image.ImagePairs;
import com.group_finity.mascot.image.MascotImage;
import java.awt.Rectangle;

/** A short visual overlay. Normal motion resumes at the same animation tick. */
final class SplitAnimation {
    private final Animation frames;
    private final Border contact;
    final boolean right;
    private int time = -1;

    SplitAnimation(Mascot parent, Animation frames, boolean right) {
        this.frames = frames;
        this.right = right;
        var env = parent.getEnvironment();
        var p = parent.getAnchor();
        contact = env.getFloor().isOn(p) ? env.getFloor()
                : env.getCeiling().isOn(p) ? env.getCeiling() : env.getWall();
    }

    boolean advance(Mascot parent) {
        if (++time >= frames.getDuration()) return false;
        // Follow a moving window while the previous behavior is on hold.
        if (!contact.isOn(parent.getAnchor())) parent.setAnchor(contact.move(parent.getAnchor()));
        return true;
    }

    MascotImage image() {
        var pose = frames.getPoseAt(Math.max(0, time));
        return ImagePairs.getImage(pose.getImageName(), right);
    }

    Rectangle bounds(Mascot parent) {
        var pose = image();
        var original = parent.getBounds();
        int x = original.isEmpty() ? parent.getAnchor().x : original.x + original.width / 2;
        int y = original.isEmpty() ? parent.getAnchor().y : original.y + original.height;
        int width = pose.getSize().width, height = pose.getSize().height;
        var area = parent.getEnvironment().getWorkArea();
        // The last frame is wider than the parent. Keep both silhouettes on screen.
        int left = Math.max(area.getLeft(), Math.min(x - pose.getCenter().x, area.getRight() - width));
        int top = Math.max(area.getTop(), Math.min(y - height, area.getBottom() - height));
        return new Rectangle(left, top, width, height);
    }
}
