package com.github.mimdal.bridge.api;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record BridgeContext(
        Path bridgePath,
        String goal,
        String phase,
        List<String> tags,
        Map<String, Object> configuration
) {

    public BridgeContext {
        Objects.requireNonNull(bridgePath, "bridgePath must not be null");
        Objects.requireNonNull(goal, "goal must not be null");
        Objects.requireNonNull(phase, "phase must not be null");
        Objects.requireNonNull(tags, "tags must not be null");
        Objects.requireNonNull(configuration, "configuration must not be null");

        if (goal.isBlank()) {
            throw new IllegalArgumentException("goal must not be blank");
        }

        if (phase.isBlank()) {
            throw new IllegalArgumentException("phase must not be blank");
        }

        tags = List.copyOf(tags);
        configuration = Map.copyOf(configuration);
    }

    public boolean hasTag(String tag) {
        return tags.contains(tag);
    }
}