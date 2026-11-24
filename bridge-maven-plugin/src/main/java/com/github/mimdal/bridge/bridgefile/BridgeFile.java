package com.github.mimdal.bridge.bridgefile;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public record BridgeFile(
        Path path,
        PluginSection plugin,
        boolean debug,
        List<String> tags,
        Map<String, Object> target,
        Map<String, Object> targetRef,
        Map<String, Object> bridge
) {
}