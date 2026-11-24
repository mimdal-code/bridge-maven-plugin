package com.github.mimdal.bridge.bridgefile;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

final class ReferenceResolverTest {

    private final ReferenceResolver resolver = new ReferenceResolver();

    @Test
    void resolvesReference() {
        Map<String, Object> target = Map.of(
                "dependencySet", List.of("ref:runtimeDependency")
        );

        Map<String, Object> references = Map.of(
                "runtimeDependency", Map.of(
                        "outputDirectory", "lib",
                        "scope", "runtime"
                )
        );

        Map<String, Object> result = resolver.resolve(target, references);

        assertThat(result.get("dependencySet"))
                .isEqualTo(List.of(Map.of(
                        "outputDirectory", "lib",
                        "scope", "runtime"
                )));
    }

    @Test
    void resolvesNestedReference() {
        Map<String, Object> target = Map.of(
                "inlineDescriptor", List.of(
                        Map.of(
                                "dependencySet", List.of("ref:runtimeDependency")
                        )
                )
        );

        Map<String, Object> references = Map.of(
                "runtimeDependency", Map.of(
                        "outputDirectory", "lib",
                        "scope", "runtime"
                )
        );

        Map<String, Object> result = resolver.resolve(target, references);

        assertThat(result)
                .isEqualTo(Map.of(
                        "inlineDescriptor", List.of(
                                Map.of(
                                        "dependencySet", List.of(
                                                Map.of(
                                                        "outputDirectory", "lib",
                                                        "scope", "runtime"
                                                )
                                        )
                                )
                        )
                ));
    }

    @Test
    void failsForUnknownReference() {
        Map<String, Object> target = Map.of(
                "dependencySet", List.of("ref:unknown")
        );

        assertThatThrownBy(() -> resolver.resolve(target, Map.of()))
                .isInstanceOf(BridgeException.class)
                .hasMessageContaining("Unknown target reference: unknown");
    }
}