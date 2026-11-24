package com.github.mimdal.bridge.generation;

import com.github.mimdal.bridge.serialization.SerializationRules;
import org.codehaus.plexus.util.xml.Xpp3Dom;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

final class RoundTripValidatorTest {

    @Test
    void validatesDescriptorRefRoundTrip() {
        Xpp3Dom original = new Xpp3Dom("configuration");

        Xpp3Dom descriptorRefs = new Xpp3Dom("descriptorRefs");
        Xpp3Dom descriptorRef = new Xpp3Dom("descriptorRef");
        descriptorRef.setValue("jar-with-dependencies");

        descriptorRefs.addChild(descriptorRef);
        original.addChild(descriptorRefs);

        RoundTripValidator validator = new RoundTripValidator(
                new SerializationRules(Map.of())
        );

        RoundTripResult result = validator.validate(
                original,
                Map.of(
                        "descriptorRefs", List.of("jar-with-dependencies")
                )
        );

        assertThat(result.valid())
                .isTrue();
    }

    @Test
    void failsForDifferentConfiguration() {
        Xpp3Dom original = new Xpp3Dom("configuration");

        Xpp3Dom release = new Xpp3Dom("release");
        release.setValue("17");
        original.addChild(release);

        RoundTripValidator validator = new RoundTripValidator(
                new SerializationRules(Map.of())
        );

        RoundTripResult result = validator.validate(
                original,
                Map.of(
                        "release", "21"
                )
        );

        assertThat(result.valid())
                .isFalse();
    }
}