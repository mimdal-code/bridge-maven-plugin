package com.github.mimdal.bridge.bridgefile;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public record NativeYamlFile(
        Path path,
        String namespace,
        String title,
        String goal,
        String phase,
        boolean enabled,
        List<String> tags,
        Map<String, Object> target
) {
}