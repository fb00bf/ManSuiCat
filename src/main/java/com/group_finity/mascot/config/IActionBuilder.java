/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.config;

import com.group_finity.mascot.action.Action;
import com.group_finity.mascot.exception.ActionInstantiationException;
import com.group_finity.mascot.exception.ConfigurationException;
import java.util.Map;

public interface IActionBuilder {
    public void validate() throws ConfigurationException;

    public Action buildAction(Map<String, String> var1) throws ActionInstantiationException;
}
