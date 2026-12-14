/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.script;

import com.group_finity.mascot.Main;
import com.group_finity.mascot.exception.VariableException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.script.Compilable;
import javax.script.CompiledScript;
import javax.script.ScriptException;
import org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory;

public final class Script extends Variable {
    private static final Compilable COMPILER =
            (Compilable) new NashornScriptEngineFactory().getScriptEngine(new ScriptFilter());
    // The action pack has about 100 distinct expressions. Share executable code
    // across pets, keeping bindings and each action's cached result local.
    private static final Map<String, CompiledScript> PROGRAMS = new LinkedHashMap<>(128, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, CompiledScript> eldest) {
            return size() > 128;
        }
    };

    private static synchronized CompiledScript compile(String source) throws ScriptException {
        CompiledScript program = PROGRAMS.get(source);
        if (program == null) {
            program = COMPILER.compile(source);
            PROGRAMS.put(source, program);
        }
        return program;
    }

    private final String source;
    private final boolean clearAtInitFrame;
    private final CompiledScript compiled;
    private Object value;

    public Script(String source, boolean clearAtInitFrame) throws VariableException {
        this.source = source;
        this.clearAtInitFrame = clearAtInitFrame;
        try {
            this.compiled = compile(source);
        }
        catch (ScriptException e) {
            throw new VariableException(Main.getInstance().getLanguageBundle().getString("ScriptCompilationErrorMessage") + ": " + this.source, e);
        }
    }

    @Override
    public String toString() {
        return (clearAtInitFrame ? "#{" : "${") + source + "}";
    }

    @Override
    public void init() {
        value = null;
    }

    @Override
    public void initFrame() {
        if (clearAtInitFrame) value = null;
    }

    @Override
    public synchronized Object get(VariableMap variables) throws VariableException {
        if (value != null) return value;
        try {
            value = compiled.eval(variables);
        }
        catch (ScriptException e) {
            throw new VariableException(Main.getInstance().getLanguageBundle().getString("ScriptEvaluationErrorMessage") + ": " + this.source, e);
        }
        return value;
    }
}
