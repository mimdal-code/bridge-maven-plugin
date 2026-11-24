package com.github.mimdal.bridge.execution;

import com.github.mimdal.bridge.bridgefile.BridgeFile;
import com.github.mimdal.bridge.error.ExecutionPolicyException;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.model.Plugin;
import org.apache.maven.plugin.BuildPluginManager;
import org.apache.maven.plugin.MojoExecution;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.codehaus.plexus.util.xml.Xpp3Dom;

public final class TargetMojoInvoker {

    private final BuildPluginManager pluginManager;
    private final MavenSession session;

    public TargetMojoInvoker(
            BuildPluginManager pluginManager,
            MavenSession session
    ) {
        this.pluginManager = pluginManager;
        this.session = session;
    }

    public void invoke(
            BridgeFile file,
            Plugin plugin,
            Xpp3Dom configuration
    ) throws MojoExecutionException, MojoFailureException {
        MojoExecution execution = new MojoExecution(
                plugin,
                file.plugin().goal(),
                "bridge-" + file.path().getFileName()
        );

        execution.setConfiguration(configuration);

        try {
            pluginManager.executeMojo(session, execution);
        } catch (MojoExecutionException | MojoFailureException e) {
            throw e;
        } catch (Exception e) {
            throw new ExecutionPolicyException(
                    "Unable to execute target plugin: "
                            + plugin.getGroupId() + ":"
                            + plugin.getArtifactId() + ":"
                            + plugin.getVersion() + ":"
                            + file.plugin().goal(),
                    e
            );
        }
    }
}