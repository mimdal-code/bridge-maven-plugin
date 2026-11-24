package com.github.mimdal.bridge.generation;

import org.apache.maven.model.Plugin;
import org.apache.maven.project.MavenProject;
import org.codehaus.plexus.util.xml.Xpp3Dom;

import java.util.Optional;

public final class PomConfigurationReader {

    public Xpp3Dom readConfiguration(
            MavenProject project,
            String groupId,
            String artifactId
    ) {
        Optional<Plugin> plugin = project.getBuildPlugins().stream()
                .filter(candidate -> groupId.equals(candidate.getGroupId()))
                .filter(candidate -> artifactId.equals(candidate.getArtifactId()))
                .findFirst();

        if (plugin.isEmpty()) {
            return new Xpp3Dom("configuration");
        }

        Xpp3Dom configuration = (Xpp3Dom) plugin.get().getConfiguration();

        if (configuration == null) {
            return new Xpp3Dom("configuration");
        }

        return configuration;
    }
}