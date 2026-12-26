/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.config;

import com.group_finity.mascot.Main;
import com.group_finity.mascot.Mascot;
import com.group_finity.mascot.action.Action;
import com.group_finity.mascot.action.ScreenClimb;
import com.group_finity.mascot.action.Sequence;
import com.group_finity.mascot.animation.Pose;
import com.group_finity.mascot.behavior.Behavior;
import com.group_finity.mascot.config.ActionBuilder;
import com.group_finity.mascot.config.BehaviorBuilder;
import com.group_finity.mascot.config.Entry;
import com.group_finity.mascot.exception.ActionInstantiationException;
import com.group_finity.mascot.exception.BehaviorInstantiationException;
import com.group_finity.mascot.exception.ConfigurationException;
import com.group_finity.mascot.exception.VariableException;
import com.group_finity.mascot.script.VariableMap;
import java.awt.Point;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Configuration {
    private static final Logger log = Logger.getLogger(Configuration.class.getName());
    private final Map<String, String> constants = new LinkedHashMap<String, String>(2);
    private final Map<String, ActionBuilder> actionBuilders = new LinkedHashMap<String, ActionBuilder>();
    private final Map<String, BehaviorBuilder> behaviorBuilders = new LinkedHashMap<String, BehaviorBuilder>();
    private ResourceBundle schema;

    // Older packs predate the optional character animation tags.
    static String optionalTag(ResourceBundle schema, String key) {
        return schema.containsKey(key) ? schema.getString(key) : key;
    }

    public void load(Entry configurationNode, String imageSet) throws IOException, ConfigurationException {
        Locale locale;
        log.log(Level.INFO, "Start Reading Configuration File...");
        if (configurationNode.hasChild("\u52d5\u4f5c\u30ea\u30b9\u30c8") || configurationNode.hasChild("\u884c\u52d5\u30ea\u30b9\u30c8")) {
            log.log(Level.INFO, "Using ja-JP schema");
            locale = Locale.forLanguageTag("ja-JP");
        } else {
            log.log(Level.INFO, "Using en-US schema");
            locale = Locale.forLanguageTag("en-US");
        }
        File file = new File("./conf");
        URL[] urls = new URL[]{file.toURI().toURL()};
        try (URLClassLoader loader = new URLClassLoader(urls);){
            this.schema = ResourceBundle.getBundle("schema", locale, loader);
        }
        for (Entry constant : configurationNode.selectChildren(this.schema.getString("Constant"))) {
            this.getConstants().put(constant.getAttribute(this.schema.getString("Name")), constant.getAttribute(this.schema.getString("Value")));
        }
        for (Entry list : configurationNode.selectChildren(this.schema.getString("ActionList"))) {
            log.log(Level.INFO, "Action List...");
            for (Entry node : list.selectChildren(this.schema.getString("Action"))) {
                ActionBuilder action = new ActionBuilder(this, node, imageSet);
                if (this.getActionBuilders().containsKey(action.getName())) {
                    throw new ConfigurationException(Main.getInstance().getLanguageBundle().getString("DuplicateActionErrorMessage") + ": " + action.getName());
                }
                this.getActionBuilders().put(action.getName(), action);
            }
            // Character files may replace the poses of a shared action, keeping
            // its type, physics, border constraints and all behavior references.
            for (Entry node : list.selectChildren(optionalTag(schema, "AnimationOverride"))) {
                String name = node.getAttribute(schema.getString("Name"));
                var action = actionBuilders.get(name);
                if (action == null) throw new ConfigurationException("Unknown animation target: " + name);
                action.overrideAnimations(node, imageSet);
            }
        }
        for (Entry list : configurationNode.selectChildren(this.schema.getString("BehaviourList"))) {
            log.log(Level.INFO, "Behavior List...");
            this.loadBehaviors(list, new ArrayList<String>());
        }
        log.log(Level.INFO, "Configuration loaded successfully");
    }

    private void loadBehaviors(Entry list, List<String> conditions) {
        for (Entry node : list.getChildren()) {
            if (node.getName().equals(this.schema.getString("Condition"))) {
                ArrayList<String> newConditions = new ArrayList<String>(conditions);
                newConditions.add(node.getAttribute(this.schema.getString("Condition")));
                this.loadBehaviors(node, newConditions);
                continue;
            }
            if (!node.getName().equals(this.schema.getString("Behaviour"))) continue;
            BehaviorBuilder behavior = new BehaviorBuilder(this, node, conditions);
            this.getBehaviorBuilders().put(behavior.getName(), behavior);
        }
    }

    public Action buildAction(String name, Map<String, String> params) throws ActionInstantiationException {
        if ("ClimbAlongWall".equals(name)) return new ScreenClimb(this);
        ActionBuilder factory = this.actionBuilders.get(name);
        if (factory == null) {
            throw new ActionInstantiationException(Main.getInstance().getLanguageBundle().getString("NoCorrespondingActionFoundErrorMessage") + ": " + name);
        }
        Action action = factory.buildAction(params);
        // Wrap the wall motion itself so window sides, platforms and automatic walks
        // all use the same optional transition. The intro checks contact at init.
        if ("ClimbWall".equals(name) && actionBuilders.containsKey("ClimbIntro")) {
            return new Sequence(schema, new VariableMap(), buildAction("ClimbIntro", Map.of()), action);
        }
        return action;
    }

    /** Walking off a ledge carries horizontal momentum until the first contact. */
    public Action buildDrop(int velocityX) throws ActionInstantiationException {
        var fall = buildAction("Falling", Map.of("InitialVX", Integer.toString(velocityX)));
        if (!actionBuilders.containsKey("LedgeLanding")) return fall;
        return new Sequence(schema, new VariableMap(), fall, buildAction("LedgeLanding", Map.of()));
    }

    public void validate() throws ConfigurationException {
        for (ActionBuilder actionBuilder : this.getActionBuilders().values()) {
            actionBuilder.validate();
        }
        for (BehaviorBuilder behaviorBuilder : this.getBehaviorBuilders().values()) {
            behaviorBuilder.validate();
        }
    }

    public Behavior buildBehavior(String previousName, Mascot mascot) throws BehaviorInstantiationException {
        VariableMap context = new VariableMap();
        context.putAll(this.getConstants());
        context.put("mascot", (Object)mascot);
        ArrayList<BehaviorBuilder> candidates = new ArrayList<BehaviorBuilder>();
        long totalFrequency = 0L;
        for (BehaviorBuilder behaviorFactory : this.getBehaviorBuilders().values()) {
            try {
                String name = behaviorFactory.getName();
                // The menu controls pursuit. A random XML selection must not re-enable it.
                if ("ChaseMouse".equals(name)) continue;
                if ("SitAndFaceMouse".equals(name)
                        && !mascot.getEnvironment().getFloor().isOn(mascot.getAnchor())) continue;
                if (("SplitIntoTwo".equals(name) || "Gymbag".equals(name))
                        && mascot.getManager() != null && !mascot.getManager().canAdd()) continue;
                if ("JumpFromBottomOfIE".equals(name)
                        && (!mascot.getEnvironment().canHangBelowWindow(mascot.getAnchor().x)
                        || mascot.getAnchor().y <= mascot.getEnvironment().getActiveIE().getBottom())) continue;
                if (!behaviorFactory.isEffective(context)) continue;
                candidates.add(behaviorFactory);
                totalFrequency += (long)behaviorFactory.getFrequency();
            }
            catch (VariableException e) {
                log.log(Level.WARNING, "An error occurred calculating the frequency of the action", e);
            }
        }
        // Source-defined transitions have no XML NextBehaviorList.
        if (previousName != null && this.getBehaviorBuilders().containsKey(previousName)) {
            BehaviorBuilder previousBehaviorFactory = this.getBehaviorBuilders().get(previousName);
            if (!previousBehaviorFactory.isNextAdditive()) {
                totalFrequency = 0L;
                candidates.clear();
            }
            for (BehaviorBuilder behaviorFactory : previousBehaviorFactory.getNextBehaviorBuilders()) {
                try {
                    if (!behaviorFactory.isEffective(context)) continue;
                    candidates.add(behaviorFactory);
                    totalFrequency += (long)behaviorFactory.getFrequency();
                }
                catch (VariableException e) {
                    log.log(Level.WARNING, "An error occurred calculating the frequency of the behavior", e);
                }
            }
        }
        if (totalFrequency == 0L) {
            if (Boolean.parseBoolean(Main.getInstance().getProperties().getProperty("Multiscreen", "true"))) {
                mascot.setAnchor(new Point((int)(Math.random() * (double)(mascot.getEnvironment().getScreen().getRight() - mascot.getEnvironment().getScreen().getLeft())) + mascot.getEnvironment().getScreen().getLeft(), mascot.getEnvironment().getScreen().getTop() - 256));
            } else {
                mascot.setAnchor(new Point((int)(Math.random() * (double)(mascot.getEnvironment().getWorkArea().getRight() - mascot.getEnvironment().getWorkArea().getLeft())) + mascot.getEnvironment().getWorkArea().getLeft(), mascot.getEnvironment().getWorkArea().getTop() - 256));
            }
            return this.buildBehavior(this.schema.getString("Fall"));
        }
        double random = Math.random() * (double)totalFrequency;
        for (BehaviorBuilder behaviorFactory : candidates) {
            if (!((random -= (double)behaviorFactory.getFrequency()) < 0.0)) continue;
            return behaviorFactory.buildBehavior();
        }
        return null;
    }

    public Behavior buildBehavior(String name) throws BehaviorInstantiationException {
        if (this.behaviorBuilders.containsKey(name)) {
            return this.getBehaviorBuilders().get(name).buildBehavior();
        }
        throw new BehaviorInstantiationException(Main.getInstance().getLanguageBundle().getString("NoBehaviourFoundErrorMessage") + " (" + name + ")");
    }

    private Map<String, String> getConstants() {
        return this.constants;
    }

    Map<String, ActionBuilder> getActionBuilders() {
        return this.actionBuilders;
    }

    private Map<String, BehaviorBuilder> getBehaviorBuilders() {
        return this.behaviorBuilders;
    }

    public Set<String> getBehaviorNames() {
        return this.behaviorBuilders.keySet();
    }

    public boolean fitsAboveLedge(String animation, int space) {
        var builder = actionBuilders.get(animation);
        return builder != null && builder.fitsAboveLedge(space);
    }

    /** Custom packs without a jump animation can step over the lip in their walking pose. */
    public String platformJumpFrame() {
        return motionPose(actionBuilders.containsKey("Jumping") ? "Jumping" : "Walk", 0).getImageName();
    }

    /** Sample a single motion track without applying its velocity. */
    public Pose motionPose(String name, int tick) {
        return actionBuilders.get(name).motionPose(tick);
    }

    public ResourceBundle getSchema() {
        return this.schema;
    }
}
