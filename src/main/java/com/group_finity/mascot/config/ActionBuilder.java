/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.config;

import com.group_finity.mascot.Main;
import com.group_finity.mascot.action.Action;
import com.group_finity.mascot.action.Animate;
import com.group_finity.mascot.action.Look;
import com.group_finity.mascot.action.Offset;
import com.group_finity.mascot.action.FallWithIE;
import com.group_finity.mascot.action.WalkWithIE;
import com.group_finity.mascot.action.ThrowIE;
import com.group_finity.mascot.action.Jump;
import com.group_finity.mascot.action.Fall;
import com.group_finity.mascot.action.Dragged;
import com.group_finity.mascot.action.Regist;
import com.group_finity.mascot.action.Breed;
import com.group_finity.mascot.action.Move;
import com.group_finity.mascot.action.Select;
import com.group_finity.mascot.action.Sequence;
import com.group_finity.mascot.action.Stay;
import com.group_finity.mascot.animation.Animation;
import com.group_finity.mascot.animation.Pose;
import com.group_finity.mascot.config.ActionRef;
import com.group_finity.mascot.config.AnimationBuilder;
import com.group_finity.mascot.config.Configuration;
import com.group_finity.mascot.config.Entry;
import com.group_finity.mascot.config.IActionBuilder;
import com.group_finity.mascot.exception.ActionInstantiationException;
import com.group_finity.mascot.exception.AnimationInstantiationException;
import com.group_finity.mascot.exception.ConfigurationException;
import com.group_finity.mascot.exception.VariableException;
import com.group_finity.mascot.script.Variable;
import com.group_finity.mascot.script.VariableMap;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ActionBuilder
implements IActionBuilder {
    private static final Logger log = Logger.getLogger(ActionBuilder.class.getName());
    private final String type;
    private final String name;
    private final String className;
    private final Map<String, String> params = new LinkedHashMap<String, String>();
    private List<AnimationBuilder> animationBuilders;
    private boolean overridden;
    private final List<IActionBuilder> actionRefs = new ArrayList<IActionBuilder>();
    private final ResourceBundle schema;

    public ActionBuilder(Configuration configuration, Entry actionNode, String imageSet) throws IOException {
        this.schema = configuration.getSchema();
        this.name = actionNode.getAttribute(this.schema.getString("Name"));
        this.type = actionNode.getAttribute(this.schema.getString("Type"));
        this.className = actionNode.getAttribute(this.schema.getString("Class"));
        log.log(Level.INFO, "Read Start Operation({0})", this);
        this.getParams().putAll(actionNode.getAttributes());
        animationBuilders = readAnimations(actionNode, imageSet);
        for (Entry node : actionNode.getChildren()) {
            if (node.getName().equals(this.schema.getString("ActionReference"))) {
                this.getActionRefs().add(new ActionRef(configuration, node));
                continue;
            }
            if (!node.getName().equals(this.schema.getString("Action"))) continue;
            this.getActionRefs().add(new ActionBuilder(configuration, node, imageSet));
        }
        log.log(Level.INFO, "Actions Finished Loading");
    }

    private List<AnimationBuilder> readAnimations(Entry action, String imageSet) throws IOException {
        var animations = new ArrayList<AnimationBuilder>();
        for (Entry node : action.selectChildren(schema.getString("Animation"))) {
            animations.add(new AnimationBuilder(schema, node, imageSet));
        }
        return animations;
    }

    void overrideAnimations(Entry node, String imageSet) throws IOException, ConfigurationException {
        if (overridden || animationBuilders.isEmpty() || !node.hasChild(schema.getString("Animation"))) {
            throw new ConfigurationException("Duplicate or invalid animation override: " + name);
        }
        animationBuilders = readAnimations(node, imageSet);
        overridden = true;
    }

    Pose motionPose(int tick) {
        if (animationBuilders.size() != 1) throw new IllegalStateException("Expected one motion track: " + name);
        return animationBuilders.get(0).frames().poseAt(tick);
    }

    public String toString() {
        return "Action(" + this.getName() + "," + this.getType() + "," + this.getClassName() + ")";
    }

    @Override
    public Action buildAction(Map<String, String> params) throws ActionInstantiationException {
        try {
            VariableMap variables = this.createVariables(params);
            List<Animation> animations = this.createAnimations();
            List<Action> actions = this.createActions();
            if (this.type.equals(this.schema.getString("Embedded"))) {
                // Resolve the pack's fixed action types without reflection on every transition.
                return switch (className) {
                    case "com.group_finity.mascot.action.Look" -> new Look(schema, variables);
                    case "com.group_finity.mascot.action.Offset" -> new Offset(schema, variables);
                    case "com.group_finity.mascot.action.FallWithIE" -> new FallWithIE(schema, animations, variables);
                    case "com.group_finity.mascot.action.WalkWithIE" -> new WalkWithIE(schema, animations, variables);
                    case "com.group_finity.mascot.action.ThrowIE" -> new ThrowIE(schema, animations, variables);
                    case "com.group_finity.mascot.action.Jump" -> new Jump(schema, animations, variables);
                    case "com.group_finity.mascot.action.Fall" -> new Fall(schema, animations, variables);
                    case "com.group_finity.mascot.action.Dragged" -> new Dragged(schema, animations, variables);
                    case "com.group_finity.mascot.action.Regist" -> new Regist(schema, animations, variables);
                    case "com.group_finity.mascot.action.Breed" -> new Breed(schema, animations, variables);
                    default -> throw new ActionInstantiationException("Unknown embedded action " + className);
                };
            }
            if (this.type.equals(this.schema.getString("Move"))) {
                return new Move(this.schema, animations, variables);
            }
            if (this.type.equals(this.schema.getString("Stay"))) {
                return new Stay(this.schema, animations, variables);
            }
            if (this.type.equals(this.schema.getString("Animate"))) {
                return new Animate(this.schema, animations, variables, overridden && "Bouncing".equals(name));
            }
            if (this.type.equals(this.schema.getString("Sequence"))) {
                return new Sequence(this.schema, variables, actions.toArray(new Action[0]));
            }
            if (this.type.equals(this.schema.getString("Select"))) {
                return new Select(this.schema, variables, actions.toArray(new Action[0]));
            }
            throw new ActionInstantiationException(Main.getInstance().getLanguageBundle().getString("UnknownActionTypeErrorMessage") + "(" + this + ")");
        }
        catch (AnimationInstantiationException e) {
            throw new ActionInstantiationException(Main.getInstance().getLanguageBundle().getString("FailedCreateAnimationErrorMessage") + "(" + this + ")", e);
        }
        catch (VariableException e) {
            throw new ActionInstantiationException(Main.getInstance().getLanguageBundle().getString("FailedParameterEvaluationErrorMessage") + "(" + this + ")", e);
        }
    }

    @Override
    public void validate() throws ConfigurationException {
        for (IActionBuilder ref : this.getActionRefs()) {
            ref.validate();
        }
    }

    private List<Action> createActions() throws ActionInstantiationException {
        ArrayList<Action> actions = new ArrayList<Action>();
        for (IActionBuilder ref : this.getActionRefs()) {
            actions.add(ref.buildAction(new HashMap<String, String>()));
        }
        return actions;
    }

    private List<Animation> createAnimations() throws AnimationInstantiationException {
        ArrayList<Animation> animations = new ArrayList<Animation>();
        for (AnimationBuilder animationFactory : this.getAnimationBuilders()) {
            animations.add(animationFactory.buildAnimation());
        }
        return animations;
    }

    private VariableMap createVariables(Map<String, String> params) throws VariableException {
        VariableMap variables = new VariableMap();
        for (Map.Entry<String, String> param : this.getParams().entrySet()) {
            variables.put(param.getKey(), (Object)Variable.parse(param.getValue()));
        }
        for (Map.Entry<String, String> param : params.entrySet()) {
            variables.put(param.getKey(), (Object)Variable.parse(param.getValue()));
        }
        return variables;
    }

    public String getName() {
        return this.name;
    }

    public String getType() {
        return this.type;
    }

    private String getClassName() {
        return this.className;
    }

    private Map<String, String> getParams() {
        return this.params;
    }

    private List<AnimationBuilder> getAnimationBuilders() {
        return this.animationBuilders;
    }

    boolean fitsAboveLedge(int space) {
        return !animationBuilders.isEmpty() && animationBuilders.stream().allMatch(a -> a.fitsAboveLedge(space));
    }

    private List<IActionBuilder> getActionRefs() {
        return this.actionRefs;
    }
}
