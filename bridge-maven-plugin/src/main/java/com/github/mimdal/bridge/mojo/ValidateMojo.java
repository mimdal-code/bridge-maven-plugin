package com.github.mimdal.bridge.mojo;

import com.github.mimdal.bridge.bridgefile.BridgeFile;
import com.github.mimdal.bridge.bridgefile.BridgeFileLoader;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

import java.io.File;
import java.util.List;

@Mojo(
        name = "validate",
        requiresProject = false,
        threadSafe = true
)
public final class ValidateMojo extends AbstractMojo {

    @Parameter(
            defaultValue = "${project.basedir}/src/main/bridge",
            property = "bridge.path",
            required = true
    )
    private File bridgePath;

    private final BridgeFileLoader loader = new BridgeFileLoader();

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        List<BridgeFile> files;

        try {
            files = loader.load(bridgePath.toPath());
        } catch (Exception e) {
            throw new MojoFailureException(e.getMessage(), e);
        }

        getLog().info("Bridge path: " + bridgePath);
        getLog().info("Validated bridge files: " + files.size());
    }
}