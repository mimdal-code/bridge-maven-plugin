package com.github.mimdal.bridge.adapter.compiler;

import com.github.mimdal.bridge.api.BridgeTargetAdapter;
import com.github.mimdal.bridge.bridgefile.NativeYamlFile;

import java.util.LinkedHashMap;
import java.util.Map;

public final class CompilerBridgeAdapter implements BridgeTargetAdapter {

    @Override
    public String namespace() {
        return "compiler";
    }

    @Override
    public boolean supports(String goal) {
        return "compile".equals(goal);
    }

    @Override
    public Map<String, Object> adapt(Map<String, Object> nativeConfiguration) {
        Map<String, Object> configuration = new LinkedHashMap<>();

        if (nativeConfiguration.get("configuration") instanceof Map<?, ?> explicit) {
            explicit.forEach((name, value) ->
                    configuration.put(String.valueOf(name), value)
            );
        }

        if (!configuration.containsKey("release")
                && nativeConfiguration.get("release") != null) {
            configuration.put(
                    "release",
                    String.valueOf(nativeConfiguration.get("release"))
            );
        }

        Map<String, Object> target = new LinkedHashMap<>();

        target.put("configuration", configuration);

        Map<String, Object> plugin = new LinkedHashMap<>();

        plugin.put("groupId", "org.apache.maven.plugins");
        plugin.put("artifactId", "maven-compiler-plugin");
        plugin.put("goal", "compile");
        plugin.put("phase", "compile");

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("plugin", plugin);
        result.put("target", target);

        return result;
    }

    @Override
    public void validate(NativeYamlFile file) {
    }

    @Override
    public String describe(NativeYamlFile file) {
        return "Maven Compiler Plugin adapter";
    }
}