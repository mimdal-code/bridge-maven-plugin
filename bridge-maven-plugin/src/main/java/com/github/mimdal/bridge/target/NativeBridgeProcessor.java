package com.github.mimdal.bridge.target;

import com.github.mimdal.bridge.api.BridgeTargetAdapter;
import com.github.mimdal.bridge.bridgefile.NativeYamlFile;

import java.util.LinkedHashMap;
import java.util.Map;

public final class NativeBridgeProcessor {

    private final NativeAdapterRegistry registry;

    public NativeBridgeProcessor(NativeAdapterRegistry registry) {
        this.registry = registry;
    }

    public Map<String, Object> process(NativeYamlFile file) {
        BridgeTargetAdapter adapter = registry.find(file.namespace())
                .orElseThrow(() -> new IllegalArgumentException(
                        "No native adapter found for namespace: " + file.namespace()
                ));

        if (!adapter.supports(file.goal())) {
            throw new IllegalArgumentException(
                    "Native adapter does not support goal: " + file.goal()
            );
        }

        Map<String, Object> adapted = adapter.adapt(file.target());

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("path", file.path().toString());
        result.put("namespace", file.namespace());
        result.put("goal", file.goal());
        result.put("phase", file.phase());
        result.put("enabled", file.enabled());
        result.put("tags", file.tags());
        result.put("plugin", adapted.get("plugin"));
        result.put("target", adapted.get("target"));

        return result;
    }
}