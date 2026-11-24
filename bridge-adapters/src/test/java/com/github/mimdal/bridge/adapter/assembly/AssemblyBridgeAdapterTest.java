package com.github.mimdal.bridge.adapter.assembly;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

final class AssemblyBridgeAdapterTest {

    @Test
    void adaptsDescriptorRef() {
        AssemblyBridgeAdapter adapter = new AssemblyBridgeAdapter();

        Map<String, Object> result = adapter.adapt(
                Map.of(
                        "descriptorRef", "jar-with-dependencies"
                )
        );

        assertThat(adapter.namespace())
                .isEqualTo("assembly");

        assertThat(adapter.supports("single"))
                .isTrue();

        assertThat(result)
                .containsKeys("plugin", "target");

        @SuppressWarnings("unchecked")
        Map<String, Object> plugin = (Map<String, Object>) result.get("plugin");

        assertThat(plugin)
                .containsEntry("groupId", "org.apache.maven.plugins")
                .containsEntry("artifactId", "maven-assembly-plugin")
                .containsEntry("goal", "single")
                .containsEntry("phase", "package");

        @SuppressWarnings("unchecked")
        Map<String, Object> target = (Map<String, Object>) result.get("target");

        @SuppressWarnings("unchecked")
        Map<String, Object> configuration =
                (Map<String, Object>) target.get("configuration");

        assertThat(configuration)
                .containsEntry(
                        "descriptorRefs",
                        List.of("jar-with-dependencies")
                );
    }

    @Test
    void adaptsDescriptorList() {
        AssemblyBridgeAdapter adapter = new AssemblyBridgeAdapter();

        Map<String, Object> result = adapter.adapt(
                Map.of(
                        "descriptor", List.of("src/main/assembly/assembly.xml")
                )
        );

        @SuppressWarnings("unchecked")
        Map<String, Object> target = (Map<String, Object>) result.get("target");

        @SuppressWarnings("unchecked")
        Map<String, Object> configuration =
                (Map<String, Object>) target.get("configuration");

        assertThat(configuration)
                .containsEntry(
                        "descriptors",
                        List.of("src/main/assembly/assembly.xml")
                );
    }

    @Test
    void rejectsUnsupportedGoal() {
        AssemblyBridgeAdapter adapter = new AssemblyBridgeAdapter();

        assertThat(adapter.supports("assembly"))
                .isFalse();
    }
}