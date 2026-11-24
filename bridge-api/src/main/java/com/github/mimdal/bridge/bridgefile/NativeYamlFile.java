package com.github.mimdal.bridge.bridgefile;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record NativeYamlFile(
        Path path,
        String namespace,
        String goal,
        String phase,
        boolean enabled,
        List<String> tags,
        Map<String, Object> target
) {

    public NativeYamlFile {
        Objects.requireNonNull(path, "path must not be null");
        Objects.requireNonNull(namespace, "namespace must not be null");
        Objects.requireNonNull(goal, "goal must not be null");
        Objects.requireNonNull(phase, "phase must not be null");
        Objects.requireNonNull(tags, "tags must not be null");
        Objects.requireNonNull(target, "target must not be null");

        if (namespace.isBlank()) {
            throw new IllegalArgumentException("namespace must not be blank");
        }

        if (goal.isBlank()) {
            throw new IllegalArgumentException("goal must not be blank");
        }

        if (phase.isBlank()) {
            throw new IllegalArgumentException("phase must not be blank");
        }

        tags = List.copyOf(tags);
        target = Map.copyOf(target);
    }

    public boolean isEnabled() {
        return enabled;
    }
}