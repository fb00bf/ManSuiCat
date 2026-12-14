/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.script;

import com.group_finity.mascot.exception.VariableException;

public abstract class Variable {
    public static Variable parse(String source) throws VariableException {
        if (source == null) return null;
        if ((source.startsWith("${") || source.startsWith("#{")) && source.endsWith("}")) {
            return new Script(source.substring(2, source.length() - 1), source.charAt(0) == '#');
        }
        return new Constant(parseConstant(source));
    }

    private static Object parseConstant(String source) {
        if (source.equals("true")) return Boolean.TRUE;
        if (source.equals("false")) return Boolean.FALSE;
        // Most XML values are names. Avoid throwing for each name every time
        // an action is instantiated, while preserving Java's numeric syntax.
        String text = source.trim();
        if (text.isEmpty()) return source;
        char first = text.charAt(0);
        if ((first < '0' || first > '9') && first != '-' && first != '+' && first != '.'
                && !text.equals("NaN") && !text.equals("Infinity")) return source;
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException ignored) {
            return source;
        }
    }

    public abstract void init();

    public abstract void initFrame();

    public abstract Object get(VariableMap var1) throws VariableException;
}
