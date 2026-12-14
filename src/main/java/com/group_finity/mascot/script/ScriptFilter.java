/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.script;

import org.openjdk.nashorn.api.scripting.ClassFilter;

public class ScriptFilter
implements ClassFilter {
    public boolean exposeToScripts(String className) {
        return className.startsWith("com.group_finity.mascot");
    }
}
