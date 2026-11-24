package com.github.mimdal.bridge.bridgefile;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

final class TagSelectorTest {

    private final TagSelector selector = new TagSelector();

    @Test
    void matchesRequestedTag() {
        BridgeFile file = createFile(List.of("docker", "distribution"));

        assertThat(selector.matches(file, "docker"))
                .isTrue();
    }

    @Test
    void matchesAnyRequestedTag() {
        BridgeFile file = createFile(List.of("docker", "distribution"));

        assertThat(selector.matches(file, "docker,distribution"))
                .isTrue();
    }

    @Test
    void doesNotMatchUnknownTag() {
        BridgeFile file = createFile(List.of("docker"));

        assertThat(selector.matches(file, "release"))
                .isFalse();
    }

    @Test
    void matchesAllFilesWhenTagFilterIsAbsent() {
        BridgeFile file = createFile(List.of("docker"));

        assertThat(selector.matches(file, null))
                .isTrue();
    }

    private BridgeFile createFile(List<String> tags) {
        return new BridgeFile(
                Path.of("assembly.yaml"),
                new PluginSection(
                        "org.apache.maven.plugins",
                        "maven-assembly-plugin",
                        "3.7.1",
                        true,
                        "single",
                        "package"
                ),
                false,
                tags,
                Map.of(),
                Map.of(),
                Map.of()
        );
    }
}