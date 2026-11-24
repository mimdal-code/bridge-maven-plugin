package com.github.mimdal.bridge.adapter.compiler;

import com.github.mimdal.bridge.adapter.NativeAdapter;

import java.util.LinkedHashMap;
import java.util.Map;

public final class CompilerAdapter implements NativeAdapter {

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

        copyValue(nativeConfiguration, configuration, "source");
        copyValue(nativeConfiguration, configuration, "target");
        copyValue(nativeConfiguration, configuration, "release");
        copyValue(nativeConfiguration, configuration, "encoding");

        if (nativeConfiguration.containsKey("parameters")) {
            configuration.put(
                    "parameters",
                    nativeConfiguration.get("parameters")
            );
        }

        if (nativeConfiguration.containsKey("compilerArgs")) {
            configuration.put(
                    "compilerArgs",
                    nativeConfiguration.get("compilerArgs")
            );
        }

        Map<String, Object> plugin = new LinkedHashMap<>();
        plugin.put("groupId", "org.apache.maven.plugins");
        plugin.put("artifactId", "maven-compiler-plugin");
        plugin.put("version", "3.13.0");
        plugin.put("enabled", true);
        plugin.put("goal", "compile");
        plugin.put("phase", "compile");

        Map<String, Object> target = new LinkedHashMap<>();
        target.put("configuration", configuration);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("plugin", plugin);
        result.put("target", target);

        return result;
    }

    private void copyValue(
            Map<String, Object> source,
            Map<String, Object> target,
            String key
    ) {
        if (source.containsKey(key)) {
            target.put(key, source.get(key));
        }
    }
}