package com.github.mimdal.bridge.api;

import java.nio.file.Path;
import java.util.Map;

public record YamlDocument(
    Path path,
    String namespace,
    Map<String, Object> root
) {
}