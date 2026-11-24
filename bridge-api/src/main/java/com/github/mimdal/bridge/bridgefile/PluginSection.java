package com.github.mimdal.bridge.bridgefile;
public record PluginSection(
        String groupId,
        String artifactId,
        String version,
        boolean enabled,
        String goal,
        String phase
) {
}