package com.github.mimdal.bridge.serialization;

import org.codehaus.plexus.util.xml.Xpp3Dom;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

final class XmlConfigurationBuilderTest {

    private final XmlConfigurationBuilder builder = new XmlConfigurationBuilder();

    @Test
    void buildsDescriptorRefConfiguration() {
        Xpp3Dom result = builder.build(Map.of(
                "descriptorRef", List.of("jar-with-dependencies")
        ));

        assertThat(result.getChild("descriptorRef").getValue())
                .isEqualTo("jar-with-dependencies");
    }

    @Test
    void buildsNestedConfiguration() {
        Xpp3Dom result = builder.build(Map.of(
                "archive", Map.of(
                        "addMavenDescriptor", false
                )
        ));

        assertThat(result.getChild("archive").getChild("addMavenDescriptor").getValue())
                .isEqualTo("false");
    }

    @Test
    void buildsEmptyConfiguration() {
        Xpp3Dom result = builder.build(Map.of());

        assertThat(result.getChildCount())
                .isZero();
    }
}