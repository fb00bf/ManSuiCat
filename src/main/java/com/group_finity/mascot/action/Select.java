/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.action;

import com.group_finity.mascot.action.Action;
import com.group_finity.mascot.action.ComplexAction;
import com.group_finity.mascot.script.VariableMap;
import java.util.ResourceBundle;
import java.util.logging.Logger;

public class Select
extends ComplexAction {
    private static final Logger log = Logger.getLogger(Select.class.getName());

    public Select(ResourceBundle schema, VariableMap context, Action ... actions) {
        super(schema, context, actions);
    }
}
