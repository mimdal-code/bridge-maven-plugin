package com.github.mimdal.bridge.bridgefile;

import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

public final class BridgeFileLoader {

    public List<BridgeFile> load(Path bridgePath) {
        if (bridgePath == null || !Files.exists(bridgePath)) {
            return List.of();
        }

        List<BridgeFile> files = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(bridgePath)) {
            paths.filter(Files::isRegularFile)
                    .filter(this::isYamlFile)
                    .sorted()
                    .forEach(path -> files.addAll(loadFile(path)));
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Unable to load Bridge files from: " + bridgePath,
                    e
            );
        }

        return Collections.unmodifiableList(files);
    }

    public List<BridgeFile> loadFile(Path path) {
        Map<String, Object> root = readYaml(path);

        if (root.isEmpty()) {
            throw new IllegalArgumentException(
                    "Bridge file must contain exactly one root namespace: " + path
            );
        }

        if (root.size() != 1) {
            throw new IllegalArgumentException(
                    "Bridge file must contain exactly one root namespace: " + path
            );
        }

        Map.Entry<String, Object> rootEntry = root.entrySet().iterator().next();

        String artifactId = rootEntry.getKey();

        if (!(rootEntry.getValue() instanceof Map<?, ?> rawSection)) {
            throw new IllegalArgumentException(
                    "Bridge namespace '" + artifactId
                            + "' must be a YAML mapping: " + path
            );
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> section = (Map<String, Object>) rawSection;

        String groupId = text(section, "groupId");

        if (groupId.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing required field 'groupId' for plugin '"
                            + artifactId + "' in Bridge file: " + path
            );
        }

        String version = text(section, "version");

        if (version.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing required field 'version' for plugin '"
                            + artifactId + "' in Bridge file: " + path
            );
        }

        String title = text(section, "title");

        if (title.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing required field 'title' in Bridge file: " + path
            );
        }

        String goal = text(section, "goal");

        if (goal.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing required field 'goal' in Bridge file: " + path
            );
        }

        String phase = text(section, "phase");

        if (phase.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing required field 'phase' in Bridge file: " + path
            );
        }

        String order = text(section, "order");
        boolean enabled = bool(section, "enabled", true);
        List<String> tags = strings(section, "tags");

        Map<String, Object> target = normalize(
                section(section, "target")
        );

        PluginSection pluginSection = new PluginSection(
                groupId,
                artifactId,
                version,
                enabled,
                goal,
                phase
        );

        BridgeFile bridgeFile = new BridgeFile(
                path,
                pluginSection,
                false,
                tags,
                target,
                Map.of(),
                Map.of(),
                title,
                artifactId,
                order
        );

        return List.of(bridgeFile);
    }

    private Map<String, Object> normalize(Map<String, Object> target) {
        Map<String, Object> result = new LinkedHashMap<>();

        target.forEach((name, value) -> result.put(
                name,
                normalizeValue(value)
        ));

        return result;
    }

    private Object normalizeValue(Object value) {
        if (value instanceof Map<?, ?> map) {
            Map<String, Object> result = new LinkedHashMap<>();

            map.forEach((name, child) -> result.put(
                    String.valueOf(name),
                    normalizeValue(child)
            ));

            return result;
        }

        if (value instanceof List<?> list && list.size() == 1) {
            return normalizeValue(list.getFirst());
        }

        return value;
    }

    private Map<String, Object> readYaml(Path path) {
        try {
            String content = Files.readString(path, StandardCharsets.UTF_8);

            Object loaded = new Yaml().load(content);

            if (loaded == null) {
                return new LinkedHashMap<>();
            }

            if (!(loaded instanceof Map<?, ?> map)) {
                throw new IllegalArgumentException(
                        "Bridge file must contain a YAML mapping: " + path
                );
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> result = (Map<String, Object>) map;

            return result;
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Unable to read Bridge file: " + path,
                    e
            );
        }
    }

    private Map<String, Object> section(
            Map<String, Object> source,
            String name
    ) {
        Object value = source.get(name);

        if (value == null) {
            return new LinkedHashMap<>();
        }

        if (!(value instanceof Map<?, ?> map)) {
            throw new IllegalArgumentException(
                    "'" + name + "' must be a YAML mapping"
            );
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) map;

        return result;
    }

    private String text(Map<String, Object> source, String key) {
        Object value = source.get(key);

        return value == null ? "" : String.valueOf(value);
    }

    private boolean bool(
            Map<String, Object> source,
            String key,
            boolean defaultValue
    ) {
        Object value = source.get(key);

        if (value == null) {
            return defaultValue;
        }

        if (value instanceof Boolean bool) {
            return bool;
        }

        return Boolean.parseBoolean(String.valueOf(value));
    }

    private List<String> strings(Map<String, Object> source, String key) {
        Object value = source.get(key);

        if (value == null) {
            return List.of();
        }

        if (value instanceof List<?> list) {
            return list.stream()
                    .map(String::valueOf)
                    .toList();
        }

        return List.of(String.valueOf(value));
    }

    private boolean isYamlFile(Path path) {
        String name = path.getFileName().toString().toLowerCase();

        return name.endsWith(".yaml") || name.endsWith(".yml");
    }
}