/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.script;

import com.group_finity.mascot.Main;
import com.group_finity.mascot.exception.VariableException;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import javax.script.Bindings;

public class VariableMap extends AbstractMap<String, Object> implements Bindings {
    private final Map<String, Variable> rawMap = new LinkedHashMap<>();

    // Nashorn looks up variables by name every frame. Avoid AbstractMap's scan
    // and evaluate only the requested variable, including nested expressions.
    @Override public Object get(Object key) {
        Variable variable = rawMap.get(key);
        return variable == null ? null : resolve(variable);
    }

    @Override public boolean containsKey(Object key) {
        return rawMap.containsKey(key);
    }

    @Override public int size() {
        return rawMap.size();
    }

    private Object resolve(Variable variable) {
        try {
            return variable.get(this);
        } catch (VariableException e) {
            throw new RuntimeException(e);
        }
    }

    private final class Entries extends AbstractSet<Map.Entry<String, Object>> {

        @Override
        public Iterator<Map.Entry<String, Object>> iterator() {
            return new Iterator<>() {
                private final Iterator<Map.Entry<String, Variable>> rawIterator = rawMap.entrySet().iterator();

                @Override
                public boolean hasNext() {
                    return this.rawIterator.hasNext();
                }

                @Override
                public Map.Entry<String, Object> next() {
                    final Map.Entry<String, Variable> rawKeyValue = this.rawIterator.next();
                    return new Map.Entry<>() {

                        @Override
                        public String getKey() {
                            return rawKeyValue.getKey();
                        }

                        @Override
                        public Object getValue() {
                            return resolve(rawKeyValue.getValue());
                        }

                        @Override
                        public Object setValue(Object value2) {
                            throw new UnsupportedOperationException(Main.getInstance().getLanguageBundle().getString("SetValueNotSupportedErrorMessage"));
                        }
                    };
                }

                @Override
                public void remove() {
                    this.rawIterator.remove();
                }
            };
        }

        @Override
        public int size() {
            return rawMap.size();
        }
    }

    public Map<String, Variable> getRawMap() {
        return this.rawMap;
    }

    public void init() {
        for (Variable o : this.getRawMap().values()) {
            o.init();
        }
    }

    public void initFrame() {
        for (Variable o : this.getRawMap().values()) {
            o.initFrame();
        }
    }

    @Override
    public Set<Map.Entry<String, Object>> entrySet() {
        return new Entries();
    }

    @Override
    public Object put(String key, Object value) {
        return rawMap.put(key, value instanceof Variable variable ? variable : new Constant(value));
    }
}
