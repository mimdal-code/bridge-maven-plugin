package com.github.mimdal.bridge.adapter.compiler;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

final class CompilerAdapterTest {

    @Test
    void adaptsCompilerConfiguration() {
        CompilerAdapter adapter = new CompilerAdapter();

        Map<String, Object> result = adapter.adapt(
                Map.of(
                        "release", "21",
                        "encoding", "UTF-8"
                )
        );

        assertThat(adapter.namespace())
                .isEqualTo("compiler");

        assertThat(adapter.supports("compile"))
                .isTrue();

        assertThat(result)
                .containsKey("plugin");

        assertThat(result)
                .containsKey("target");

        @SuppressWarnings("unchecked")
        Map<String, Object> target = (Map<String, Object>) result.get("target");

        @SuppressWarnings("unchecked")
        Map<String, Object> configuration =
                (Map<String, Object>) target.get("configuration");

        assertThat(configuration)
                .containsEntry("release", "21")
                .containsEntry("encoding", "UTF-8");
    }

    @Test
    void rejectsUnsupportedGoal() {
        CompilerAdapter adapter = new CompilerAdapter();

        assertThat(adapter.supports("testCompile"))
                .isFalse();
    }
}