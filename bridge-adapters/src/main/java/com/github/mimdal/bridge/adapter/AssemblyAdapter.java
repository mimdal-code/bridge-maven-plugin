package com.github.mimdal.bridge.adapter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AssemblyAdapter implements NativeAdapter {

    @Override
    public String namespace() {
        return "assembly";
    }

    @Override
    public boolean supports(String goal) {
        return "single".equals(goal);
    }

    @Override
    public Map<String, Object> adapt(Map<String, Object> nativeConfiguration) {
        Map<String, Object> configuration = new LinkedHashMap<>();

        if (nativeConfiguration.containsKey("descriptorRef")) {
            configuration.put(
                    "descriptorRefs",
                    List.of(nativeConfiguration.get("descriptorRef"))
            );
        }

        if (nativeConfiguration.containsKey("descriptor")) {
            configuration.put(
                    "descriptors",
                    List.of(nativeConfiguration.get("descriptor"))
            );
        }

        if (nativeConfiguration.containsKey("appendAssemblyId")) {
            configuration.put(
                    "appendAssemblyId",
                    nativeConfiguration.get("appendAssemblyId")
            );
        }

        Map<String, Object> plugin = new LinkedHashMap<>();
        plugin.put("groupId", "org.apache.maven.plugins");
        plugin.put("artifactId", "maven-assembly-plugin");
        plugin.put("version", "3.7.1");
        plugin.put("enabled", true);
        plugin.put("goal", "single");
        plugin.put("phase", "package");

        Map<String, Object> target = new LinkedHashMap<>();
        target.put("configuration", configuration);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("plugin", plugin);
        result.put("target", target);

        return result;
    }
}