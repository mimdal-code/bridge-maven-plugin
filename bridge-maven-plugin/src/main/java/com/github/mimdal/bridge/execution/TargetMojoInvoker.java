package com.github.mimdal.bridge.execution;

import com.github.mimdal.bridge.bridgefile.BridgeFile;
import com.github.mimdal.bridge.error.ExecutionPolicyException;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.model.Plugin;
import org.apache.maven.plugin.BuildPluginManager;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.project.MavenProject;
import org.codehaus.plexus.util.xml.Xpp3Dom;
import org.twdata.maven.mojoexecutor.MojoExecutor;

import static org.twdata.maven.mojoexecutor.MojoExecutor.*;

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
            MavenProject project,
            BridgeFile file,
            Plugin targetPlugin,
            Xpp3Dom configuration
    ) throws MojoExecutionException, MojoFailureException {
        try {
            MojoExecutor.executeMojo(
                    plugin(
                            targetPlugin.getGroupId(),
                            targetPlugin.getArtifactId(),
                            version(targetPlugin.getVersion())
                    ),
                    goal(file.plugin().goal()),
                    configuration,
                    executionEnvironment(
                            project,
                            session,
                            pluginManager
                    )
            );
        } catch (MojoExecutionException e) {
            throw e;
        } catch (Exception e) {
            throw new ExecutionPolicyException(
                    "Unable to execute target plugin: "
                            + targetPlugin.getGroupId() + ":"
                            + targetPlugin.getArtifactId() + ":"
                            + targetPlugin.getVersion() + ":"
                            + file.plugin().goal(),
                    e
            );
        }
    }
}