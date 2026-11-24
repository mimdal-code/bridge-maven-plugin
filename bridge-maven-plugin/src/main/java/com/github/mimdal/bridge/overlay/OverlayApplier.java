package com.github.mimdal.bridge.overlay;

import com.github.mimdal.bridge.bridgefile.BridgeFile;
import org.apache.maven.model.Plugin;
import org.apache.maven.model.PluginExecution;
import org.apache.maven.project.MavenProject;
import org.codehaus.plexus.util.xml.Xpp3Dom;

import java.util.List;
import java.util.Objects;

public final class OverlayApplier {

    private final ConfigurationMerger merger = new ConfigurationMerger();

    public boolean apply(MavenProject project, BridgeFile file) {
        String groupId = file.plugin().groupId();
        String artifactId = file.plugin().artifactId();
        String goal = file.plugin().goal();
        String phase = file.plugin().phase();

        if (!BuiltInPluginRegistry.isSupported(groupId, artifactId)) {
            return false;
        }

        String supportedGoal = BuiltInPluginRegistry.goal(groupId, artifactId)
                .orElseThrow();

        if (!Objects.equals(goal, supportedGoal)) {
            return false;
        }

        Plugin plugin = findPlugin(project, groupId, artifactId);

        if (plugin == null) {
            plugin = createPlugin(groupId, artifactId, file.plugin().version());
            project.getBuild().addPlugin(plugin);
        }

        PluginExecution execution = findExecution(plugin, phase);

        if (execution == null) {
            execution = createExecution(plugin, phase, goal);
        }

        Xpp3Dom configuration = getConfiguration(execution);
        Xpp3Dom merged = merger.merge(
                configuration,
                asDom(file.target().get("configuration"))
        );

        execution.setConfiguration(merged);

        return true;
    }

    private Plugin findPlugin(
            MavenProject project,
            String groupId,
            String artifactId
    ) {
        return project.getBuildPlugins().stream()
                .filter(plugin -> groupId.equals(plugin.getGroupId()))
                .filter(plugin -> artifactId.equals(plugin.getArtifactId()))
                .findFirst()
                .orElse(null);
    }

    private Plugin createPlugin(
            String groupId,
            String artifactId,
            String version
    ) {
        Plugin plugin = new Plugin();

        plugin.setGroupId(groupId);
        plugin.setArtifactId(artifactId);

        if (version != null && !version.isBlank()) {
            plugin.setVersion(version);
        }

        return plugin;
    }

    private PluginExecution findExecution(Plugin plugin, String phase) {
        return plugin.getExecutions().stream()
                .filter(execution -> phase.equals(execution.getPhase()))
                .findFirst()
                .orElse(null);
    }

    private PluginExecution createExecution(
            Plugin plugin,
            String phase,
            String goal
    ) {
        PluginExecution execution = new PluginExecution();

        execution.setPhase(phase);
        execution.setGoals(List.of(goal));

        plugin.addExecution(execution);

        return execution;
    }

    private Xpp3Dom getConfiguration(PluginExecution execution) {
        Object configuration = execution.getConfiguration();

        if (configuration instanceof Xpp3Dom dom) {
            return dom;
        }

        return new Xpp3Dom("configuration");
    }

    private Xpp3Dom asDom(Object configuration) {
        if (configuration instanceof Xpp3Dom dom) {
            return dom;
        }

        return new Xpp3Dom("configuration");
    }
}