package com.github.mimdal.bridge.invocation;

import com.github.mimdal.bridge.error.BridgeException;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.model.Plugin;
import org.apache.maven.plugin.BuildPluginManager;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.project.MavenProject;
import org.codehaus.plexus.util.xml.Xpp3Dom;

import static org.twdata.maven.mojoexecutor.MojoExecutor.*;

public final class BuildPluginManagerInvoker {

    private final MavenSession session;
    private final BuildPluginManager buildPluginManager;

    public BuildPluginManagerInvoker(
            MavenSession session,
            BuildPluginManager buildPluginManager
    ) {
        this.session = session;
        this.buildPluginManager = buildPluginManager;
    }

    public void invoke(
            MavenProject project,
            Plugin plugin,
            String goal,
            Xpp3Dom configuration
    ) {
        try {
            executeMojo(
                    plugin(
                            plugin.getGroupId(),
                            plugin.getArtifactId(),
                            plugin.getVersion()
                    ),
                    goal(goal),
                    configuration,
                    executionEnvironment(
                            project,
                            session,
                            buildPluginManager
                    )
            );
        } catch (MojoExecutionException e) {
            throw new BridgeException(
                    "Unable to execute plugin goal: "
                            + plugin.getGroupId()
                            + ":"
                            + plugin.getArtifactId()
                            + ":"
                            + goal,
                    e
            );
        }
    }
}