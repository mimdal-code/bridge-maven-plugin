package com.github.mimdal.bridge.mojo;

import com.github.mimdal.bridge.bridgefile.BridgeFile;
import com.github.mimdal.bridge.bridgefile.BridgeFileLoader;
import com.github.mimdal.bridge.overlay.OverlayApplier;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;

import java.io.File;
import java.util.List;

@Mojo(
        name = "overlay",
        requiresProject = true,
        threadSafe = true
)
public final class OverlayMojo extends AbstractMojo {

    @Parameter(
            defaultValue = "${project.basedir}/src/main/bridge",
            property = "bridge.path",
            required = true
    )
    private File bridgePath;

    @Parameter(
            property = "bridge.tags"
    )
    private List<String> tags;

    @Parameter(
            defaultValue = "${project}",
            readonly = true,
            required = true
    )
    private MavenProject project;

    private final BridgeFileLoader loader = new BridgeFileLoader();
    private final OverlayApplier applier = new OverlayApplier();

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        List<BridgeFile> files = loader.load(bridgePath.toPath());

        int applied = 0;

        for (BridgeFile file : files) {
            if (!file.plugin().enabled()) {
                continue;
            }

            if (!matchesTags(file)) {
                continue;
            }

            if (applier.apply(project, file)) {
                applied++;
            }
        }

        getLog().info("Applied " + applied + " plugin overlay(s)");
    }

    private boolean matchesTags(BridgeFile file) {
        if (tags == null || tags.isEmpty()) {
            return true;
        }

        return file.tags().stream().anyMatch(tags::contains);
    }
}