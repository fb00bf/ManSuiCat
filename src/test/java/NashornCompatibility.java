import com.group_finity.mascot.script.ScriptFilter;
import com.group_finity.mascot.script.Variable;
import com.group_finity.mascot.script.VariableMap;
import org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory;
import javax.script.ScriptException;

public class NashornCompatibility {
    private static void expectNumber(Object result, double expected) {
        if (!(result instanceof Number number) || number.doubleValue() != expected) {
            throw new AssertionError("Expected " + expected + ", got " + result);
        }
    }

    private static void checkBindings() throws Exception {
        VariableMap first = new VariableMap();
        VariableMap second = new VariableMap();
        first.put("offset", 40);
        second.put("offset", 5);
        first.put("distance", Variable.parse("#{offset + 2}"));
        second.put("distance", Variable.parse("#{offset + 2}"));
        first.put("initial", Variable.parse("${offset + 2}"));
        first.put("target", Variable.parse("#{distance * 2}"));

        expectNumber(first.get("target"), 84);
        expectNumber(first.get("initial"), 42);
        expectNumber(second.get("distance"), 7);
        first.put("offset", 9);
        expectNumber(first.get("distance"), 42);
        first.initFrame();
        expectNumber(first.get("target"), 22);
        expectNumber(first.get("initial"), 42);
        first.init();
        expectNumber(first.get("initial"), 11);
        second.initFrame();
        expectNumber(second.get("distance"), 7);

        if (!first.containsKey("target") || first.containsKey("absent") || first.get("absent") != null) {
            throw new AssertionError("Incorrect binding lookup");
        }
        expectNumber(Variable.parse(" -1.5e2 ").get(first), -150);
        if (!"Run".equals(Variable.parse("Run").get(first)) || !Boolean.TRUE.equals(Variable.parse("true").get(first))) {
            throw new AssertionError("Incorrect XML constant type");
        }
    }

    public static void main(String[] args) throws Exception {
        checkBindings();
        var engine = new NashornScriptEngineFactory().getScriptEngine(new ScriptFilter());
        engine.put("offset", 40);
        expectNumber(engine.eval("offset + 2"), 42);
        try {
            engine.eval("Java.type('java.lang.System')");
        } catch (ScriptException e) {
            if (e.getCause() instanceof ClassNotFoundException) {
                return;
            }
            throw e;
        } catch (RuntimeException e) {
            if (e.getCause() instanceof ClassNotFoundException) {
                return;
            }
            throw e;
        }
        throw new AssertionError("The legacy class filter must reach modern Nashorn");
    }
}
