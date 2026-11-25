package com.github.mimdal.bridge.target;

import com.github.mimdal.bridge.api.BridgeTargetAdapter;
import com.github.mimdal.bridge.bridgefile.NativeYamlFile;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

final class NativeBridgeProcessorTest {

    @Test
    void processesSupportedNativeFile() {
        BridgeTargetAdapter adapter = new TestAssemblyAdapter();
        NativeBridgeProcessor processor = new NativeBridgeProcessor(
                new NativeAdapterRegistry(List.of(adapter))
        );

        NativeYamlFile file = new NativeYamlFile(
                Path.of("assembly.yaml"),
                "assembly",
                "release-package",
                "single",
                "package",
                true,
                List.of(),
                Map.of(
                        "descriptorRef",
                        "jar-with-dependencies"
                )
        );

        Map<String, Object> result = processor.process(file);

        assertThat(result)
                .containsEntry("namespace", "assembly")
                .containsEntry("goal", "single")
                .containsEntry("phase", "package")
                .containsEntry("enabled", true)
                .containsKey("plugin")
                .containsKey("target");
    }

    @Test
    void failsWhenNamespaceIsUnknown() {
        NativeBridgeProcessor processor = new NativeBridgeProcessor(
                new NativeAdapterRegistry(List.of())
        );

        NativeYamlFile file = new NativeYamlFile(
                Path.of("unknown.yaml"),
                "unknown",
                "unknown-target",
                "run",
                "package",
                true,
                List.of(),
                Map.of()
        );

        assertThatThrownBy(() -> processor.process(file))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("No native adapter found for namespace: unknown");
    }

    @Test
    void failsWhenGoalIsUnsupported() {
        BridgeTargetAdapter adapter = new TestAssemblyAdapter();
        NativeBridgeProcessor processor = new NativeBridgeProcessor(
                new NativeAdapterRegistry(List.of(adapter))
        );

        NativeYamlFile file = new NativeYamlFile(
                Path.of("assembly.yaml"),
                "assembly",
                "release-package",
                "unsupported-goal",
                "package",
                true,
                List.of(),
                Map.of()
        );

        assertThatThrownBy(() -> processor.process(file))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Native adapter does not support goal: unsupported-goal");
    }

    private static final class TestAssemblyAdapter implements BridgeTargetAdapter {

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
            return Map.of(
                    "plugin",
                    Map.of(
                            "groupId",
                            "org.apache.maven.plugins",
                            "artifactId",
                            "maven-assembly-plugin",
                            "goal",
                            "single",
                            "phase",
                            "package"
                    ),
                    "target",
                    Map.of(
                            "configuration",
                            Map.of(
                                    "descriptorRefs",
                                    List.of("jar-with-dependencies")
                            )
                    )
            );
        }

        @Override
        public void validate(NativeYamlFile file) {
        }

        @Override
        public String describe(NativeYamlFile file) {
            return "Apache Maven Assembly Plugin adapter";
        }
    }
}