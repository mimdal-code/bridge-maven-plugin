package com.github.mimdal.bridge.generation;

import org.codehaus.plexus.util.xml.Xpp3Dom;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

final class XmlToYamlConverterTest {

    private final XmlToYamlConverter converter = new XmlToYamlConverter();

    @Test
    void convertsDescriptorRefList() {
        Xpp3Dom configuration = new Xpp3Dom("configuration");

        Xpp3Dom descriptorRefs = new Xpp3Dom("descriptorRefs");
        Xpp3Dom descriptorRef = new Xpp3Dom("descriptorRef");
        descriptorRef.setValue("jar-with-dependencies");

        descriptorRefs.addChild(descriptorRef);
        configuration.addChild(descriptorRefs);

        Map<String, Object> result = converter.convert(configuration);

        assertThat(result)
                .isEqualTo(Map.of(
                        "descriptorRefs", List.of("jar-with-dependencies")
                ));
    }

    @Test
    void convertsNestedConfiguration() {
        Xpp3Dom configuration = new Xpp3Dom("configuration");

        Xpp3Dom archive = new Xpp3Dom("archive");
        Xpp3Dom addMavenDescriptor = new Xpp3Dom("addMavenDescriptor");
        addMavenDescriptor.setValue("false");

        archive.addChild(addMavenDescriptor);
        configuration.addChild(archive);

        Map<String, Object> result = converter.convert(configuration);

        assertThat(result)
                .isEqualTo(Map.of(
                        "archive", Map.of(
                                "addMavenDescriptor", "false"
                        )
                ));
    }
}