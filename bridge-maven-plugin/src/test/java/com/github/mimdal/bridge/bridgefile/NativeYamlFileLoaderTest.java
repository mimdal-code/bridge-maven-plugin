package com.github.mimdal.bridge.bridgefile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

final class NativeYamlFileLoaderTest {

    @TempDir
    Path tempDir;

    @Test
    void loadsNativeAssemblyFile() throws IOException {
        Path file = tempDir.resolve("assembly.yaml");

        Files.writeString(file, """
            assembly:
              title: release-package
              goal: single
              phase: package
              enabled: true
              debug: false
              tag:
                - distribution
              target:
                descriptorRef:
                  - jar-with-dependencies
            """);

        NativeYamlFileLoader loader = new NativeYamlFileLoader();
        List<NativeYamlFile> files = loader.load(tempDir);

        assertThat(files).hasSize(1);

        NativeYamlFile nativeFile = files.getFirst();

        assertThat(nativeFile.namespace())
                .isEqualTo("assembly");

        assertThat(nativeFile.title())
                .isEqualTo("release-package");

        assertThat(nativeFile.goal())
                .isEqualTo("single");

        assertThat(nativeFile.phase())
                .isEqualTo("package");

        assertThat(nativeFile.enabled())
                .isTrue();

        assertThat(nativeFile.tags())
                .containsExactly("distribution");

        assertThat(nativeFile.target())
                .containsEntry("descriptorRef", "jar-with-dependencies");
    }
}