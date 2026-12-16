/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.config;

import com.group_finity.mascot.Main;
import com.group_finity.mascot.Manager;
import com.group_finity.mascot.animation.Animation;
import com.group_finity.mascot.animation.Pose;
import com.group_finity.mascot.config.Entry;
import com.group_finity.mascot.exception.AnimationInstantiationException;
import com.group_finity.mascot.exception.VariableException;
import com.group_finity.mascot.hotspot.Hotspot;
import com.group_finity.mascot.image.ImagePairLoader;
import com.group_finity.mascot.script.Variable;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RectangularShape;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AnimationBuilder {
    private static final Logger log = Logger.getLogger(AnimationBuilder.class.getName());
    private final String condition;
    private String imageSet = "";
    private final Animation.Frames frames;
    private final List<Hotspot> hotspots = new ArrayList<Hotspot>();
    private final ResourceBundle schema;

    public AnimationBuilder(ResourceBundle schema, Entry animationNode, String imageSet) throws IOException {
        if (!imageSet.isEmpty()) {
            this.imageSet = "/" + imageSet;
        }
        this.schema = schema;
        this.condition = animationNode.getAttribute(schema.getString("Condition")) == null ? "true" : animationNode.getAttribute(schema.getString("Condition"));
        log.log(Level.INFO, "Start Reading Animations");
        var poses = new ArrayList<Pose>();
        for (Entry frameNode : animationNode.selectChildren(schema.getString("Pose"))) {
            poses.add(this.loadPose(frameNode));
        }
        String loopFrom = animationNode.getAttribute(Configuration.optionalTag(schema, "LoopFrom"));
        try {
            this.frames = new Animation.Frames(poses, loopFrom == null ? 1 : Integer.parseInt(loopFrom));
        } catch (IllegalArgumentException | ArithmeticException e) {
            throw new IOException("Invalid animation timing in " + imageSet + ": " + e.getMessage(), e);
        }
        for (Entry frameNode : animationNode.selectChildren(schema.getString("Hotspot"))) {
            this.hotspots.add(this.loadHotspot(frameNode));
        }
        log.log(Level.INFO, "Animations Finished Loading");
    }

    private Pose loadPose(Entry frameNode) throws IOException {
        String imageText = frameNode.getAttribute(this.schema.getString("Image")) != null ? this.imageSet + frameNode.getAttribute(this.schema.getString("Image")) : null;
        String imageRightText = frameNode.getAttribute(this.schema.getString("ImageRight")) != null ? this.imageSet + frameNode.getAttribute(this.schema.getString("ImageRight")) : null;
        String anchorText = frameNode.getAttribute(this.schema.getString("ImageAnchor")) != null ? frameNode.getAttribute(this.schema.getString("ImageAnchor")) : null;
        String moveText = frameNode.getAttribute(this.schema.getString("Velocity"));
        String durationText = frameNode.getAttribute(this.schema.getString("Duration"));
        double scaling = Manager.scale();
        String filterText = Main.getInstance().getProperties().getProperty("Filter", "false");
        ImagePairLoader.Filter filter = ImagePairLoader.Filter.NEAREST_NEIGHBOUR;
        if (filterText.equalsIgnoreCase("bicubic")) {
            filter = ImagePairLoader.Filter.BICUBIC;
        }
        if (imageText != null) {
            try {
                String[] anchorCoordinates = anchorText.split(",");
                Point anchor = new Point(Integer.parseInt(anchorCoordinates[0]), Integer.parseInt(anchorCoordinates[1]));
                ImagePairLoader.load(imageText, imageRightText, anchor, scaling, filter);
            }
            catch (Exception e) {
                String error = imageText;
                if (imageRightText != null) {
                    error = error + ", " + imageRightText;
                }
                log.log(Level.SEVERE, "Failed to load image: {0}", error);
                throw new IOException(Main.getInstance().getLanguageBundle().getString("FailedLoadImageErrorMessage") + " " + error, e);
            }
        }
        String[] moveCoordinates = moveText.split(",");
        Point move = new Point(Integer.parseInt(moveCoordinates[0]), Integer.parseInt(moveCoordinates[1]));
        int duration = Integer.parseInt(durationText);
        Pose pose = new Pose(imageText, imageRightText, move.x, move.y, duration);
        log.log(Level.INFO, "ReadPosition({0})", pose);
        return pose;
    }

    private Hotspot loadHotspot(Entry frameNode) throws IOException {
        RectangularShape shape;
        String shapeText = frameNode.getAttribute(this.schema.getString("Shape"));
        String originText = frameNode.getAttribute(this.schema.getString("Origin"));
        String sizeText = frameNode.getAttribute(this.schema.getString("Size"));
        String behaviourText = frameNode.getAttribute(this.schema.getString("Behaviour"));
        String[] originCoordinates = originText.split(",");
        String[] sizeCoordinates = sizeText.split(",");
        Point origin = new Point(Integer.parseInt(originCoordinates[0]), Integer.parseInt(originCoordinates[1]));
        Dimension size = new Dimension(Integer.parseInt(sizeCoordinates[0]), Integer.parseInt(sizeCoordinates[1]));
        if (shapeText.equalsIgnoreCase("Rectangle")) {
            shape = new Rectangle(origin, size);
        } else if (shapeText.equalsIgnoreCase("Ellipse")) {
            shape = new Ellipse2D.Float(origin.x, origin.y, size.width, size.height);
        } else {
            log.log(Level.SEVERE, "Failed to load hotspot shape: {0}", shapeText);
            throw new IOException(Main.getInstance().getLanguageBundle().getString("HotspotShapeNotSupportedErrorMessage") + " " + shapeText);
        }
        Hotspot hotspot = new Hotspot(behaviourText, shape);
        log.log(Level.INFO, "ReadHotSpot({0})", hotspot);
        return hotspot;
    }

    Animation.Frames frames() { return frames; }

    boolean fitsAboveLedge(int space) {
        for (Pose pose : frames.poses()) {
            var pair = pose.getImage();
            if (pair == null) return false;
            var image = pair.getImage(false);
            if (image.heightAboveLedge() > space) return false;
        }
        return true;
    }

    public Animation buildAnimation() throws AnimationInstantiationException {
        try {
            return new Animation(Variable.parse(this.condition), frames, this.hotspots.toArray(new Hotspot[0]));
        }
        catch (VariableException e) {
            throw new AnimationInstantiationException(Main.getInstance().getLanguageBundle().getString("FailedConditionEvaluationErrorMessage"), e);
        }
    }
}
