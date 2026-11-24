package com.github.mimdal.bridge.overlay;

import org.codehaus.plexus.util.xml.Xpp3Dom;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

final class ConfigurationMergerTest {

    @Test
    void overridesExistingValue() {
        ConfigurationMerger merger = new ConfigurationMerger();

        Xpp3Dom base = new Xpp3Dom("configuration");
        Xpp3Dom release = new Xpp3Dom("release");
        release.setValue("17");
        base.addChild(release);

        Xpp3Dom overlay = new Xpp3Dom("configuration");
        Xpp3Dom overlayRelease = new Xpp3Dom("release");
        overlayRelease.setValue("21");
        overlay.addChild(overlayRelease);

        Xpp3Dom result = merger.merge(base, overlay);

        assertThat(result.getChild("release").getValue())
                .isEqualTo("21");
    }

    @Test
    void preservesUnrelatedConfiguration() {
        ConfigurationMerger merger = new ConfigurationMerger();

        Xpp3Dom base = new Xpp3Dom("configuration");
        Xpp3Dom source = new Xpp3Dom("source");
        source.setValue("17");
        base.addChild(source);

        Xpp3Dom overlay = new Xpp3Dom("configuration");
        Xpp3Dom release = new Xpp3Dom("release");
        release.setValue("21");
        overlay.addChild(release);

        Xpp3Dom result = merger.merge(base, overlay);

        assertThat(result.getChild("source").getValue())
                .isEqualTo("17");

        assertThat(result.getChild("release").getValue())
                .isEqualTo("21");
    }

    @Test
    void buildsListWithSingularChildName() {
        ConfigurationMerger merger = new ConfigurationMerger();

        Xpp3Dom list = merger.buildList(
                "descriptorRefs",
                List.of("jar-with-dependencies")
        );

        assertThat(list.getName())
                .isEqualTo("descriptorRefs");

        assertThat(list.getChildCount())
                .isEqualTo(1);

        assertThat(list.getChild(0).getName())
                .isEqualTo("descriptorRef");

        assertThat(list.getChild(0).getValue())
                .isEqualTo("jar-with-dependencies");
    }
}