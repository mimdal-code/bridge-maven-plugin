package com.github.mimdal.bridge.bridgefile;

import java.util.Map;

public final class ReferenceResolver {

    private final Map<String, Object> references;

    public ReferenceResolver(Map<String, Object> references) {
        this.references = references == null ? Map.of() : Map.copyOf(references);
    }

    public Object resolve(String name) {
        return references.get(name);
    }

    public Map<String, Object> resolveSection(String name) {
        Object value = references.get(name);

        if (value instanceof Map<?, ?> map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> result = (Map<String, Object>) map;

            return result;
        }

        return Map.of();
    }

    public boolean has(String name) {
        return references.containsKey(name);
    }
}