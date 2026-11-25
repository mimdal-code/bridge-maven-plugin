package com.github.mimdal.bridge.bridgefile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

final class BridgeFileLoaderTest {

    @TempDir
    Path tempDir;

    @Test
    void loadsAssemblyBridgeFile() throws IOException {
        Path file = tempDir.resolve("assembly.yaml");

        Files.writeString(file, """
                maven-assembly-plugin:
                  groupId: org.apache.maven.plugins
                  version: 3.7.1
                  title: release-package
                  goal: single
                  phase: package
                  order: 30
                  enabled: true
                  tags:
                    - fast
                    - local
                  target:
                    descriptor:
                      descriptorRef: jar-with-dependencies
                """);

        BridgeFileLoader loader = new BridgeFileLoader();

        List<BridgeFile> files = loader.load(tempDir);

        assertThat(files).hasSize(1);

        BridgeFile bridgeFile = files.getFirst();

        assertThat(bridgeFile.title()).isEqualTo("release-package");
        assertThat(bridgeFile.namespace()).isEqualTo("maven-assembly-plugin");
        assertThat(bridgeFile.order()).isEqualTo("30");
        assertThat(bridgeFile.tags()).containsExactly("fast", "local");

        assertThat(bridgeFile.plugin().groupId())
                .isEqualTo("org.apache.maven.plugins");
        assertThat(bridgeFile.plugin().artifactId())
                .isEqualTo("maven-assembly-plugin");
        assertThat(bridgeFile.plugin().version())
                .isEqualTo("3.7.1");
        assertThat(bridgeFile.plugin().goal())
                .isEqualTo("single");
        assertThat(bridgeFile.plugin().phase())
                .isEqualTo("package");
        assertThat(bridgeFile.plugin().enabled()).isTrue();

        assertThat(bridgeFile.target())
                .containsKey("descriptor");
    }

    @Test
    void failsWhenPluginRootIsMissing() throws IOException {
        Path file = tempDir.resolve("invalid.yaml");

        Files.writeString(file, """
                debug: false
                
                target:
                  configuration: {}
                """);

        BridgeFileLoader loader = new BridgeFileLoader();

        assertThatThrownBy(() -> loader.load(tempDir))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(
                        "Bridge file must contain exactly one root namespace"
                );
    }
}