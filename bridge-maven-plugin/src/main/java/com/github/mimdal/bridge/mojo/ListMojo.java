package com.github.mimdal.bridge.mojo;

import com.github.mimdal.bridge.bridgefile.BridgeFile;
import com.github.mimdal.bridge.bridgefile.BridgeFileLoader;
import com.github.mimdal.bridge.bridgefile.PluginSection;
import com.github.mimdal.bridge.log.BridgeLogger;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.Component;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;

import java.io.File;
import java.util.List;

@Mojo(
        name = "list",
        threadSafe = true
)
public class ListMojo extends AbstractMojo {

    private static final String DEFAULT_BRIDGE_DIRECTORY = "src/main/bridge";

    @Component
    private MavenProject project;

    @Parameter(property = "bridge.directory", defaultValue = DEFAULT_BRIDGE_DIRECTORY)
    private String bridgeDirectory;

    private final BridgeFileLoader bridgeFileLoader = new BridgeFileLoader();

    @Override
    public void execute() throws MojoExecutionException {
        BridgeLogger bridgeLogger = new BridgeLogger(getLog());

        File bridgeDir = new File(project.getBasedir(), bridgeDirectory);

        if (!bridgeDir.exists() || !bridgeDir.isDirectory()) {
            getLog().info("No Bridge directory found: " + bridgeDir.getPath());
            return;
        }

        List<BridgeFile> bridgeFiles = bridgeFileLoader.load(bridgeDir.toPath());

        long start = System.currentTimeMillis();

        bridgeLogger.reportStarted("list", bridgeFiles.size());

        String report = buildListReport(bridgeFiles);

        bridgeLogger.reportCompleted(
                "list",
                System.currentTimeMillis() - start,
                report
        );
    }

    private String buildListReport(List<BridgeFile> bridgeFiles) {
        if (bridgeFiles.isEmpty()) {
            return "No Bridge targets found";
        }

        StringBuilder report = new StringBuilder();
        report.append("Bridge targets:\n");

        for (int index = 0; index < bridgeFiles.size(); index++) {
            BridgeFile bridgeFile = bridgeFiles.get(index);

            report.append(index + 1)
                    .append(". ")
                    .append(describeTarget(bridgeFile));

            if (index < bridgeFiles.size() - 1) {
                report.append('\n');
            }
        }

        return report.toString();
    }

    private String describeTarget(BridgeFile bridgeFile) {
        PluginSection plugin = bridgeFile.plugin();

        return bridgeFile.title()
                + " | " + plugin.artifactId()
                + ":" + plugin.version()
                + ":" + plugin.goal()
                + " | phase=" + plugin.phase()
                + " | order=" + orderOf(bridgeFile)
                + " | " + (plugin.enabled() ? "enabled" : "disabled")
                + " | tags=" + String.join(",", bridgeFile.tags());
    }

    private String orderOf(BridgeFile bridgeFile) {
        String order = bridgeFile.order();

        if (order == null || order.isBlank()) {
            return "0";
        }

        return order;
    }
}