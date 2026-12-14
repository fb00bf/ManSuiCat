/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.animation;

import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.image.ImagePair;
import com.group_finity.mascot.image.ImagePairs;

public class Pose {
    private final String image;
    private final int dx;
    private final int dy;
    private final int duration;

    public Pose(String image) {
        this(image, "", 0, 0, 1);
    }

    public Pose(String image, int duration) {
        this(image, "", 0, 0, duration);
    }

    public Pose(String image, int dx, int dy, int duration) {
        this(image, "", dx, dy, duration);
    }

    public Pose(String image, String rightImage) {
        this(image, rightImage, 0, 0, 1);
    }

    public Pose(String image, String rightImage, int duration) {
        this(image, rightImage, 0, 0, duration);
    }

    public Pose(String image, String rightImage, int dx, int dy, int duration) {
        this.image = (image == null ? "" : image) + (rightImage == null ? "" : rightImage);
        this.dx = dx;
        this.dy = dy;
        this.duration = duration;
    }

    public String toString() {
        return "Pose (" + getImageName() + "," + this.getDx() + "," + this.getDy() + "," + this.getDuration() + ")";
    }

    public void next(Mascot mascot) {
        mascot.moveByPose(mascot.isLookRight() ? -dx : dx, dy);
        mascot.setImage(ImagePairs.getImage(this.getImageName(), mascot.isLookRight()));
    }

    public int getDuration() {
        return this.duration;
    }

    public String getImageName() {
        return image;
    }

    public ImagePair getImage() {
        return ImagePairs.getImagePair(this.getImageName());
    }

    public int getDx() {
        return this.dx;
    }

    public int getDy() {
        return this.dy;
    }
}
