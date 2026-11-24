package com.github.mimdal.bridge.adapter.assembly;

import com.github.mimdal.bridge.api.BridgeTargetAdapter;
import com.github.mimdal.bridge.bridgefile.NativeYamlFile;

import java.util.List;
import java.util.Map;

public final class AssemblyBridgeAdapter implements BridgeTargetAdapter {

    private static final String SUPPORTED_GOAL = "single";

    @Override
    public String namespace() {
        return "assembly";
    }

    @Override
    public boolean supports(String goal) {
        return SUPPORTED_GOAL.equals(goal);
    }

    @Override
    public Map<String, Object> adapt(Map<String, Object> nativeConfiguration) {
        Map<String, Object> configuration = new java.util.LinkedHashMap<>();

        Object descriptorRef = nativeConfiguration.get("descriptorRef");

        if (descriptorRef != null) {
            configuration.put(
                    "descriptorRefs",
                    List.of(String.valueOf(descriptorRef))
            );
        }

        Object descriptor = nativeConfiguration.get("descriptor");

        if (descriptor instanceof List<?> descriptors) {
            configuration.put(
                    "descriptors",
                    descriptors.stream()
                            .map(String::valueOf)
                            .toList()
            );
        } else if (descriptor != null) {
            configuration.put(
                    "descriptors",
                    List.of(String.valueOf(descriptor))
            );
        }

        Map<String, Object> target = Map.of(
                "configuration",
                configuration
        );

        Map<String, Object> plugin = Map.of(
                "groupId",
                "org.apache.maven.plugins",
                "artifactId",
                "maven-assembly-plugin",
                "goal",
                SUPPORTED_GOAL,
                "phase",
                "package"
        );

        return Map.of(
                "plugin",
                plugin,
                "target",
                target
        );
    }

    @Override
    public void validate(NativeYamlFile file) {
        // Assembly-specific validation can be added here.
    }

    @Override
    public String describe(NativeYamlFile file) {
        return "Apache Maven Assembly Plugin adapter";
    }
}
