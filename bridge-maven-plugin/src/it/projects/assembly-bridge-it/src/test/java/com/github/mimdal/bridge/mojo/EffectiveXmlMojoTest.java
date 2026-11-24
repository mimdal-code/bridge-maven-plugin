package com.github.mimdal.bridge.mojo;

import org.apache.maven.plugin.testing.AbstractMojoTestCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

final class EffectiveXmlMojoTest extends AbstractMojoTestCase {

    @TempDir
    Path tempDir;

    @Test
    void writesEffectiveXml() throws Exception {
        Path bridgePath = tempDir.resolve("bridge");
        Files.createDirectories(bridgePath);

        Path bridgeFile = bridgePath.resolve("assembly.yaml");

        Files.writeString(bridgeFile, """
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

        Path output = tempDir.resolve("effective-assembly.xml");

        EffectiveXmlMojo mojo = new EffectiveXmlMojo();
        setVariableValueToObject(mojo, "bridgePath", bridgePath.toFile());
        setVariableValueToObject(mojo, "bridgeFile", bridgeFile.toFile());
        setVariableValueToObject(mojo, "output", output.toFile());

        mojo.execute();

        assertThat(output).exists();

        String xml = Files.readString(output);

        assertThat(xml)
                .contains("<descriptorRef>jar-with-dependencies</descriptorRef>");
    }
}