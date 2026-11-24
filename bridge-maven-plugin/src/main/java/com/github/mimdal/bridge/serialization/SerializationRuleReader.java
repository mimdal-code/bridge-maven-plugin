package com.github.mimdal.bridge.serialization;

import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.stream.Collectors;

public final class SerializationRuleReader {

    public SerializationRules read(Path path) {
        if (path == null || !Files.exists(path)) {
            return SerializationRules.empty();
        }

        try {
            String content = Files.readString(path, StandardCharsets.UTF_8);

            Object loaded = new Yaml().load(content);

            if (!(loaded instanceof Map<?, ?> root)) {
                return SerializationRules.empty();
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) root;

            return new SerializationRules(
                    stringMap(map, "scalar"),
                    stringMap(map, "list"),
                    stringMap(map, "map")
            );
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Unable to read serialization rules: " + path,
                    e
            );
        }
    }

    private Map<String, String> stringMap(
            Map<String, Object> source,
            String key
    ) {
        Object value = source.get(key);

        if (!(value instanceof Map<?, ?> raw)) {
            return Map.of();
        }

        return raw.entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(
                        entry -> String.valueOf(entry.getKey()),
                        entry -> String.valueOf(entry.getValue())
                ));
    }
}