package com.github.mimdal.bridge.bridgefile;

import com.github.mimdal.bridge.error.BridgeException;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

public final class BridgeFileLoader {

    private final ReferenceResolver referenceResolver;

    public BridgeFileLoader() {
        this(new ReferenceResolver(Map.of()));
    }

    public BridgeFileLoader(ReferenceResolver referenceResolver) {
        this.referenceResolver = referenceResolver == null
                ? new ReferenceResolver(Map.of())
                : referenceResolver;
    }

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
                    "Unable to load bridge files from: " + bridgePath,
                    e
            );
        }

        return Collections.unmodifiableList(files);
    }

    public List<BridgeFile> loadFile(Path path) {
        Map<String, Object> root = readYaml(path);

        if (!root.containsKey("plugin")) {
            throw new BridgeException("Missing required root 'plugin'");
        }

        Map<String, Object> pluginSection = section(root, "plugin");
        Map<String, Object> target = section(root, "target");

        String groupId = text(pluginSection, "groupId");
        String artifactId = text(pluginSection, "artifactId");
        String version = text(pluginSection, "version");
        String goal = text(pluginSection, "goal");
        String phase = text(pluginSection, "phase");

        boolean enabled = bool(pluginSection, "enabled", true);
        boolean debug = bool(root, "debug", false);
        List<String> tags = strings(root, "tag");

        PluginSection plugin = new PluginSection(
                groupId,
                artifactId,
                version,
                enabled,
                goal,
                phase
        );

        return List.of(new BridgeFile(
                path,
                plugin,
                debug,
                tags,
                root,
                target,
                Map.of()
        ));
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
                    "Unable to read bridge file: " + path,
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