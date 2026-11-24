package com.github.mimdal.bridge.serialization;

import java.util.Map;

public record SerializationRules(
        Map<String, String> scalarHints,
        Map<String, String> listHints,
        Map<String, String> mapHints
) {

    public SerializationRules(Map<String, Object> rawRules) {
        this(
                stringValues(rawRules, "scalar"),
                stringValues(rawRules, "list"),
                stringValues(rawRules, "map")
        );
    }

    private static Map<String, String> stringValues(
            Map<String, Object> source,
            String key
    ) {
        if (source == null) {
            return Map.of();
        }

        Object value = source.get(key);

        if (!(value instanceof Map<?, ?> raw)) {
            return Map.of();
        }

        return raw.entrySet().stream()
                .collect(java.util.stream.Collectors.toUnmodifiableMap(
                        entry -> String.valueOf(entry.getKey()),
                        entry -> String.valueOf(entry.getValue())
                ));
    }

    public SerializationRules {
        scalarHints = scalarHints == null ? Map.of() : Map.copyOf(scalarHints);
        listHints = listHints == null ? Map.of() : Map.copyOf(listHints);
        mapHints = mapHints == null ? Map.of() : Map.copyOf(mapHints);
    }

    public static SerializationRules empty() {
        return new SerializationRules(Map.of(), Map.of(), Map.of());
    }
}