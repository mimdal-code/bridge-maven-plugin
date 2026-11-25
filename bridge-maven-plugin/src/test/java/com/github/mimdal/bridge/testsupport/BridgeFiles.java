package com.github.mimdal.bridge.testsupport;

import com.github.mimdal.bridge.bridgefile.BridgeFile;
import com.github.mimdal.bridge.bridgefile.PluginSection;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public final class BridgeFiles {

    private BridgeFiles() {
    }

    public static BridgeFile create(
            Path path,
            boolean enabled,
            List<String> tags,
            Map<String, Object> targets,
            Map<String, Object> overlays,
            Map<String, Object> metadata
    ) {
        return create(
                path,
                new PluginSection(
                        "org.apache.maven.plugins",
                        "maven-assembly-plugin",
                        "3.7.1",
                        enabled,
                        "single",
                        "package"
                ),
                enabled,
                tags,
                targets,
                overlays,
                metadata
        );
    }

    public static BridgeFile create(
            Path path,
            PluginSection plugin,
            boolean enabled,
            List<String> tags,
            Map<String, Object> targets,
            Map<String, Object> overlays,
            Map<String, Object> metadata
    ) {
        return new BridgeFile(
                path,
                plugin,
                false,
                tags,
                targets,
                overlays,
                metadata,
                "release-package",
                "maven-assembly-plugin",
                "30"
        );
    }
}