package com.github.mimdal.bridge.adapter.surefire;

import com.github.mimdal.bridge.api.BridgeTargetAdapter;
import com.github.mimdal.bridge.bridgefile.NativeYamlFile;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SurefireBridgeAdapter implements BridgeTargetAdapter {

    @Override
    public String namespace() {
        return "surefire";
    }

    @Override
    public boolean supports(String goal) {
        return "test".equals(goal);
    }

    @Override
    public Map<String, Object> adapt(Map<String, Object> nativeConfiguration) {
        Map<String, Object> configuration = new LinkedHashMap<>();

        if (nativeConfiguration.get("configuration") instanceof Map<?, ?> explicit) {
            explicit.forEach((name, value) ->
                    configuration.put(String.valueOf(name), value)
            );
        }

        if (!configuration.containsKey("includes")
                && nativeConfiguration.get("includes") != null) {
            configuration.put(
                    "includes",
                    normalizeList(nativeConfiguration.get("includes"))
            );
        }

        if (!configuration.containsKey("excludes")
                && nativeConfiguration.get("excludes") != null) {
            configuration.put(
                    "excludes",
                    normalizeList(nativeConfiguration.get("excludes"))
            );
        }

        Map<String, Object> target = new LinkedHashMap<>();

        target.put("configuration", configuration);

        Map<String, Object> plugin = new LinkedHashMap<>();

        plugin.put("groupId", "org.apache.maven.plugins");
        plugin.put("artifactId", "maven-surefire-plugin");
        plugin.put("goal", "test");
        plugin.put("phase", "test");

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("plugin", plugin);
        result.put("target", target);

        return result;
    }

    private List<String> normalizeList(Object value) {
        if (value instanceof List<?> list) {
            return list.stream()
                    .map(String::valueOf)
                    .toList();
        }

        return List.of(String.valueOf(value));
    }

    @Override
    public void validate(NativeYamlFile file) {
    }

    @Override
    public String describe(NativeYamlFile file) {
        return "Maven Surefire Plugin adapter";
    }
}