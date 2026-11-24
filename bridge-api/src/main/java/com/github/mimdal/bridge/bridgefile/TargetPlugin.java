package com.github.mimdal.bridge.bridgefile;

import java.util.Objects;

public record TargetPlugin(
        String groupId,
        String artifactId,
        String version,
        String goal,
        String phase,
        boolean enabled
) {

    public TargetPlugin {
        Objects.requireNonNull(groupId, "groupId must not be null");
        Objects.requireNonNull(artifactId, "artifactId must not be null");
        Objects.requireNonNull(goal, "goal must not be null");
        Objects.requireNonNull(phase, "phase must not be null");

        if (groupId.isBlank()) {
            throw new IllegalArgumentException("groupId must not be blank");
        }

        if (artifactId.isBlank()) {
            throw new IllegalArgumentException("artifactId must not be blank");
        }

        if (goal.isBlank()) {
            throw new IllegalArgumentException("goal must not be blank");
        }

        if (phase.isBlank()) {
            throw new IllegalArgumentException("phase must not be blank");
        }
    }

    public String coordinates() {
        return groupId + ":" + artifactId;
    }

    public String fullCoordinates() {
        if (version == null || version.isBlank()) {
            return coordinates();
        }

        return coordinates() + ":" + version;
    }

    public boolean isEnabled() {
        return enabled;
    }
}