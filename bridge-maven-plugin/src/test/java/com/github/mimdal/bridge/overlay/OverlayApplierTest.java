package com.github.mimdal.bridge.overlay;

import com.github.mimdal.bridge.bridgefile.BridgeFile;
import com.github.mimdal.bridge.bridgefile.PluginSection;
import com.github.mimdal.bridge.testsupport.BridgeFiles;
import org.apache.maven.model.Plugin;
import org.apache.maven.model.PluginExecution;
import org.apache.maven.project.MavenProject;
import org.codehaus.plexus.util.xml.Xpp3Dom;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

final class OverlayApplierTest {

    private final OverlayApplier applier = new OverlayApplier();

    @Test
    void appliesOverlayToExistingPlugin() {
        MavenProject project = new MavenProject();
        Plugin plugin = createAssemblyPlugin();
        project.getBuild().addPlugin(plugin);

        BridgeFile file = createAssemblyFile(
                Map.of(
                        "configuration",
                        Map.of(
                                "descriptorRef",
                                "jar-with-dependencies"
                        )
                )
        );

        boolean applied = applier.apply(project, file);

        assertThat(applied).isTrue();

        PluginExecution execution = plugin.getExecutions().get(0);

        assertThat(execution.getPhase()).isEqualTo("package");
        assertThat(execution.getGoals()).containsExactly("single");
        assertThat(execution.getConfiguration()).isNotNull();
    }

    @Test
    void createsPluginWhenAbsent() {
        MavenProject project = new MavenProject();

        BridgeFile file = createAssemblyFile(
                Map.of(
                        "configuration",
                        Map.of(
                                "descriptorRef",
                                "jar-with-dependencies"
                        )
                )
        );

        boolean applied = applier.apply(project, file);

        assertThat(applied).isTrue();

        Plugin plugin = project.getBuildPlugins().stream()
                .filter(candidate -> "org.apache.maven.plugins".equals(candidate.getGroupId()))
                .filter(candidate -> "maven-assembly-plugin".equals(candidate.getArtifactId()))
                .findFirst()
                .orElseThrow();

        assertThat(plugin.getVersion()).isEqualTo("3.7.1");
        assertThat(plugin.getExecutions()).hasSize(1);
    }

    @Test
    void returnsFalseForUnsupportedPlugin() {
        MavenProject project = new MavenProject();

        BridgeFile file = BridgeFiles.create(
                Path.of("unsupported.yaml"),
                new PluginSection(
                        "com.example",
                        "unsupported-plugin",
                        "1.0.0",
                        true,
                        "run",
                        "package"
                ),
                true,
                List.of(),
                Map.of(),
                Map.of(),
                Map.of()
        );

        boolean applied = applier.apply(project, file);

        assertThat(applied).isFalse();
    }

    private Plugin createAssemblyPlugin() {
        Plugin plugin = new Plugin();
        plugin.setGroupId("org.apache.maven.plugins");
        plugin.setArtifactId("maven-assembly-plugin");
        plugin.setVersion("3.7.1");

        PluginExecution execution = new PluginExecution();
        execution.setId("assembly");
        execution.setPhase("package");
        execution.setGoals(List.of("single"));

        Xpp3Dom configuration = new Xpp3Dom("configuration");
        execution.setConfiguration(configuration);

        plugin.addExecution(execution);

        return plugin;
    }

    private BridgeFile createAssemblyFile(Map<String, Object> target) {
        return BridgeFiles.create(
                Path.of("assembly.yaml"),
                true,
                List.of(),
                target,
                Map.of(),
                Map.of()
        );
    }
}