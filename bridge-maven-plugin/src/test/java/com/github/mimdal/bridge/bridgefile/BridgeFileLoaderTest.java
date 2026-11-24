package com.github.mimdal.bridge.bridgefile;

import com.github.mimdal.bridge.error.BridgeException;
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
            plugin:
              groupId: org.apache.maven.plugins
              artifactId: maven-assembly-plugin
              version: 3.7.1
              enabled: true
              goal: single
              phase: package

            debug: false

            target:
              configuration:
                descriptorRef:
                  - jar-with-dependencies
            """);

        BridgeFileLoader loader = new BridgeFileLoader();
        List<BridgeFile> files = loader.load(tempDir);

        assertThat(files).hasSize(1);

        BridgeFile bridgeFile = files.getFirst();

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

        assertThat(bridgeFile.plugin().enabled())
                .isTrue();

        assertThat(bridgeFile.debug())
                .isFalse();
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
                .isInstanceOf(BridgeException.class)
                .hasMessageContaining("Missing required root 'plugin'");
    }
}