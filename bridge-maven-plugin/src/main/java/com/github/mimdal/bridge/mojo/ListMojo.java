package com.github.mimdal.bridge.mojo;

import com.github.mimdal.bridge.bridgefile.BridgeFile;
import com.github.mimdal.bridge.bridgefile.BridgeFileLoader;
import com.github.mimdal.bridge.bridgefile.NativeYamlFile;
import com.github.mimdal.bridge.bridgefile.NativeYamlFileLoader;
import com.github.mimdal.bridge.ui.TerminalUi;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Mojo(
        name = "list",
        requiresProject = false,
        threadSafe = true
)
public final class ListMojo extends AbstractMojo {

    @Parameter(
            defaultValue = "${project.basedir}/src/main/bridge",
            property = "bridge.path",
            required = true
    )
    private File bridgePath;

    @Parameter(
            property = "bridge.interactive",
            defaultValue = "true"
    )
    private boolean interactive;

    private final BridgeFileLoader loader = new BridgeFileLoader();
    private final NativeYamlFileLoader nativeLoader = new NativeYamlFileLoader();

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        List<BridgeFile> files;
        List<NativeYamlFile> nativeFiles;

        try {
            files = loader.load(bridgePath.toPath());
            nativeFiles = nativeLoader.load(bridgePath.toPath());
        } catch (Exception e) {
            throw new MojoFailureException(e.getMessage(), e);
        }

        try (TerminalUi ui = new TerminalUi(isBatchMode())) {
            if (ui.interactive()) {
                showInteractive(ui, files, nativeFiles);
                return;
            }

            showPlain(files, nativeFiles);
        }
    }

    private void showInteractive(
            TerminalUi ui,
            List<BridgeFile> files,
            List<NativeYamlFile> nativeFiles
    ) {
        ui.clear();
        ui.title("bridge");

        ui.muted("Bridge path: " + bridgePath);
        ui.muted("Generic bridge files: " + files.size());
        ui.muted("Native bridge files: " + nativeFiles.size());
        ui.println("");

        List<String> options = new ArrayList<>();

        files.forEach(file -> options.add(
                "generic  "
                        + file.path().getFileName()
                        + "  "
                        + file.plugin().groupId() + ":"
                        + file.plugin().artifactId()
        ));

        nativeFiles.forEach(file -> options.add(
                "native   "
                        + file.path().getFileName()
                        + "  "
                        + file.namespace()
        ));

        if (options.isEmpty()) {
            ui.warning("No bridge files found.");
            return;
        }

        int selection = ui.select("Select bridge file", options);

        if (selection < 0) {
            return;
        }

        ui.println("");

        if (selection < files.size()) {
            showGeneric(ui, files.get(selection));
            return;
        }

        showNative(ui, nativeFiles.get(selection - files.size()));
    }

    private void showGeneric(TerminalUi ui, BridgeFile file) {
        ui.title("Generic bridge file");

        ui.println("File: " + file.path());
        ui.println(
                "Target: "
                        + file.plugin().groupId() + ":"
                        + file.plugin().artifactId() + ":"
                        + file.plugin().version() + ":"
                        + file.plugin().goal()
        );
        ui.println("Phase: " + file.plugin().phase());
        ui.println("Tags: " + String.join(", ", file.tags()));

        if (file.plugin().enabled()) {
            ui.success("Enabled");
        } else {
            ui.warning("Disabled");
        }

        ui.waitForEnter();
    }

    private void showNative(TerminalUi ui, NativeYamlFile file) {
        ui.title("Native bridge file");

        ui.println("File: " + file.path());
        ui.println("Namespace: " + file.namespace());
        ui.println("Goal: " + file.goal());
        ui.println("Phase: " + file.phase());
        ui.println("Tags: " + String.join(", ", file.tags()));

        if (file.enabled()) {
            ui.success("Enabled");
        } else {
            ui.warning("Disabled");
        }

        ui.waitForEnter();
    }

    private void showPlain(
            List<BridgeFile> files,
            List<NativeYamlFile> nativeFiles
    ) {
        getLog().info("Bridge path: " + bridgePath);
        getLog().info("Generic bridge files: " + files.size());
        getLog().info("Native bridge files: " + nativeFiles.size());

        for (BridgeFile file : files) {
            getLog().info("");
            getLog().info("File: " + file.path());
            getLog().info("Type: generic");
            getLog().info(
                    "Target: "
                            + file.plugin().groupId() + ":"
                            + file.plugin().artifactId() + ":"
                            + file.plugin().version() + ":"
                            + file.plugin().goal()
            );
            getLog().info("Phase: " + file.plugin().phase());
            getLog().info("Enabled: " + file.plugin().enabled());
            getLog().info("Tags: " + String.join(", ", file.tags()));
        }

        for (NativeYamlFile file : nativeFiles) {
            getLog().info("");
            getLog().info("File: " + file.path());
            getLog().info("Type: native");
            getLog().info("Namespace: " + file.namespace());
            getLog().info("Goal: " + file.goal());
            getLog().info("Phase: " + file.phase());
            getLog().info("Enabled: " + file.enabled());
            getLog().info("Tags: " + String.join(", ", file.tags()));
        }
    }

    private boolean isBatchMode() {
        return System.getProperty("maven.batch.mode", "false").equals("true");
    }
}