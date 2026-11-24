package com.github.mimdal.bridge.mojo;

import com.github.mimdal.bridge.bridgefile.BridgeFile;
import com.github.mimdal.bridge.bridgefile.BridgeFileLoader;
import com.github.mimdal.bridge.invocation.BuildPluginManagerInvoker;
import com.github.mimdal.bridge.serialization.SerializationRuleReader;
import com.github.mimdal.bridge.serialization.SerializationRules;
import com.github.mimdal.bridge.serialization.XmlConfigurationBuilder;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.model.Plugin;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.BuildPluginManager;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Component;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

@Mojo(
        name = "run",
        requiresProject = true,
        aggregator = true
)
public final class RunMojo extends AbstractMojo {

    @Parameter(
            defaultValue = "${project}",
            required = true,
            readonly = true
    )
    private MavenProject project;

    @Parameter(
            defaultValue = "${session}",
            required = true,
            readonly = true
    )
    private MavenSession session;

    @Component
    private BuildPluginManager buildPluginManager;

    @Parameter(
            property = "bridge.path",
            defaultValue = "src/main/bridge"
    )
    private String bridgePath;

    @Parameter(
            property = "bridge.tags"
    )
    private List<String> tags;

    @Parameter(
            property = "bridge.phase"
    )
    private String phase;

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        Path bridgeDirectory = Path.of(bridgePath);

        BridgeFileLoader loader = new BridgeFileLoader();
        List<BridgeFile> files = loader.load(bridgeDirectory);

        if (files.isEmpty()) {
            getLog().info("No bridge files found in: " + bridgeDirectory);

            return;
        }

        SerializationRuleReader ruleReader = new SerializationRuleReader();
        SerializationRules rules = ruleReader.read(
                bridgeDirectory.resolve("serialization-rules.yaml")
        );

        BuildPluginManagerInvoker invoker = new BuildPluginManagerInvoker(
                session,
                buildPluginManager
        );

        for (BridgeFile file : files) {
            if (!file.plugin().enabled()) {
                continue;
            }

            if (tags != null && !tags.isEmpty() && !file.tags().isEmpty()) {
                boolean selected = file.tags().stream()
                        .anyMatch(tags::contains);

                if (!selected) {
                    continue;
                }
            }

            if (phase != null && !phase.isBlank()) {
                String configuredPhase = file.plugin().phase();

                if (!phase.equals(configuredPhase)) {
                    continue;
                }
            }

            Plugin plugin = resolvePlugin(file, project);

            XmlConfigurationBuilder builder = new XmlConfigurationBuilder(rules);

            invoker.invoke(
                    project,
                    plugin,
                    file.plugin().goal(),
                    builder.build(file.target())
            );

            getLog().info(
                    "Executed "
                            + plugin.getGroupId()
                            + ":"
                            + plugin.getArtifactId()
                            + ":"
                            + file.plugin().goal()
            );
        }
    }

    private Plugin resolvePlugin(BridgeFile file, MavenProject project) {
        String groupId = file.plugin().groupId();
        String artifactId = file.plugin().artifactId();

        Optional<Plugin> existing = project.getBuildPlugins().stream()
                .filter(candidate -> groupId.equals(candidate.getGroupId()))
                .filter(candidate -> artifactId.equals(candidate.getArtifactId()))
                .findFirst();

        if (existing.isPresent()) {
            return existing.get();
        }

        Plugin plugin = new Plugin();

        plugin.setGroupId(groupId);
        plugin.setArtifactId(artifactId);

        String version = file.plugin().version();

        if (version != null && !version.isBlank()) {
            plugin.setVersion(version);
        }

        return plugin;
    }
}