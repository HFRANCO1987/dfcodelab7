package br.com.dfcodelab.lang.interpreter;

import br.com.dfcodelab.lang.types.PortugolType;
import br.com.dfcodelab.lang.types.PortugolValue;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class Environment {

    private final Map<String, PortugolValue> variables = new LinkedHashMap<>();
    private final Environment parent;

    public Environment() {
        this.parent = null;
    }

    public Environment(Environment parent) {
        this.parent = parent;
    }

    public void define(String name, PortugolValue value) {
        variables.put(name.toLowerCase(), value);
    }

    public void define(String name, PortugolType type) {
        variables.put(name.toLowerCase(), PortugolValue.defaultValue(type));
    }

    public PortugolValue get(String name) {
        String key = name.toLowerCase();
        if (variables.containsKey(key)) {
            return variables.get(key);
        }
        if (parent != null) {
            return parent.get(key);
        }
        throw new RuntimeException("Variavel nao declarada: " + name);
    }

    public void set(String name, PortugolValue value) {
        String key = name.toLowerCase();
        if (variables.containsKey(key)) {
            variables.put(key, value);
            return;
        }
        if (parent != null) {
            parent.set(key, value);
            return;
        }
        throw new RuntimeException("Variavel nao declarada: " + name);
    }

    public boolean has(String name) {
        String key = name.toLowerCase();
        if (variables.containsKey(key)) return true;
        if (parent != null) return parent.has(key);
        return false;
    }

    public Map<String, PortugolValue> allVariables() {
        Map<String, PortugolValue> all = new LinkedHashMap<>();
        if (parent != null) {
            all.putAll(parent.allVariables());
        }
        all.putAll(variables);
        return all;
    }

    public Map<String, PortugolValue> localVariables() {
        return new LinkedHashMap<>(variables);
    }

    public Environment snapshot() {
        Environment copy = new Environment(parent != null ? parent.snapshot() : null);
        for (var entry : variables.entrySet()) {
            copy.variables.put(entry.getKey(), entry.getValue().deepCopy());
        }
        return copy;
    }
}
