package com.github.mimdal.bridge.overlay;

import java.util.Map;
import java.util.Optional;

public final class BuiltInPluginRegistry {

    private static final Map<String, String> SUPPORTED = Map.of(
            "org.apache.maven.plugins:maven-compiler-plugin", "compile",
            "org.apache.maven.plugins:maven-surefire-plugin", "test",
            "org.apache.maven.plugins:maven-jar-plugin", "jar",
            "org.apache.maven.plugins:maven-resources-plugin", "resources",
            "org.apache.maven.plugins:maven-assembly-plugin", "single"
    );

    private BuiltInPluginRegistry() {
    }

    public static boolean isSupported(String groupId, String artifactId) {
        return SUPPORTED.containsKey(key(groupId, artifactId));
    }

    public static Optional<String> goal(
            String groupId,
            String artifactId
    ) {
        return Optional.ofNullable(SUPPORTED.get(key(groupId, artifactId)));
    }

    private static String key(String groupId, String artifactId) {
        return groupId + ":" + artifactId;
    }
}