package com.github.mimdal.bridge.mojo;

import com.github.mimdal.bridge.bridgefile.BridgeFile;
import com.github.mimdal.bridge.bridgefile.BridgeFileLoader;
import com.github.mimdal.bridge.bridgefile.ExecutionPolicyReader;
import com.github.mimdal.bridge.bridgefile.PhaseMatcher;
import com.github.mimdal.bridge.bridgefile.TagSelector;
import com.github.mimdal.bridge.execution.ExecutionPolicy;
import com.github.mimdal.bridge.execution.TargetMojoInvoker;
import com.github.mimdal.bridge.serialization.XmlConfigurationBuilder;
import com.github.mimdal.bridge.target.TargetPluginResolver;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.model.Plugin;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.BuildPluginManager;
import org.apache.maven.plugin.MojoExecution;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Component;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;

import java.io.File;
import java.util.List;
import java.util.Map;

@Mojo(
        name = "run",
        requiresProject = true,
        threadSafe = true
)
public final class RunMojo extends AbstractMojo {

    @Parameter(
            defaultValue = "${project.basedir}/src/main/bridge",
            property = "bridge.path",
            required = true
    )
    private File bridgePath;

    @Parameter(
            defaultValue = "${project}",
            readonly = true,
            required = true
    )
    private MavenProject project;

    @Parameter(
            defaultValue = "${session}",
            readonly = true,
            required = true
    )
    private MavenSession session;

    @Parameter(
            defaultValue = "${mojoExecution}",
            readonly = true,
            required = true
    )
    private MojoExecution mojoExecution;

    @Component
    private BuildPluginManager pluginManager;

    @Parameter(
            property = "bridge.tag"
    )
    private String tag;

    @Parameter(
            property = "bridge.debug",
            defaultValue = "false"
    )
    private boolean debug;

    private final BridgeFileLoader loader = new BridgeFileLoader();
    private final TargetPluginResolver pluginResolver = new TargetPluginResolver();
    private final XmlConfigurationBuilder configurationBuilder = new XmlConfigurationBuilder();
    private final PhaseMatcher phaseMatcher = new PhaseMatcher();
    private final TagSelector tagSelector = new TagSelector();
    private final ExecutionPolicyReader policyReader = new ExecutionPolicyReader();

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        List<BridgeFile> files = loader.load(bridgePath.toPath());
        TargetMojoInvoker invoker = new TargetMojoInvoker(pluginManager, session);

        String lifecyclePhase = mojoExecution.getLifecyclePhase();

        getLog().info("Bridge path: " + bridgePath);
        getLog().info("Phase: " + lifecyclePhase);
        getLog().info("Discovered bridge files: " + files.size());

        for (BridgeFile file : files) {
            if (!shouldProcess(file, lifecyclePhase)) {
                continue;
            }

            Plugin plugin = pluginResolver.resolve(project, file);
            ExecutionPolicy policy = policyReader.read(file);

            policy.validate(file, plugin, project);

            Map<String, Object> configuration = asConfiguration(file.target());

            getLog().info("Processing: " + file.path());
            getLog().info(
                    "Target: "
                            + plugin.getGroupId() + ":"
                            + plugin.getArtifactId() + ":"
                            + plugin.getVersion() + ":"
                            + file.plugin().goal()
            );

            invoker.invoke(
                    file,
                    plugin,
                    configurationBuilder.build(configuration)
            );
        }
    }

    private boolean shouldProcess(BridgeFile file, String lifecyclePhase) {
        if (!file.plugin().enabled()) {
            return false;
        }

        if (!phaseMatcher.matches(lifecyclePhase, file)) {
            return false;
        }

        return tagSelector.matches(file, tag);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> asConfiguration(Map<String, Object> target) {
        Object configuration = target.get("configuration");

        if (configuration == null) {
            return Map.of();
        }

        if (configuration instanceof Map<?, ?> map) {
            return (Map<String, Object>) map;
        }

        throw new MojoExecutionException(
                "'target.configuration' must be a YAML mapping"
        );
    }
}