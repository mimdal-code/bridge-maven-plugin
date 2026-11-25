package com.github.mimdal.bridge.mojo;

import com.github.mimdal.bridge.bridgefile.BridgeFile;
import com.github.mimdal.bridge.bridgefile.BridgeFileLoader;
import com.github.mimdal.bridge.bridgefile.PluginSection;
import org.apache.maven.execution.MavenSession;
import org.apache.maven.model.Plugin;
import org.apache.maven.model.PluginExecution;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.BuildPluginManager;
import org.apache.maven.plugin.MojoExecution;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.Component;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;
import org.codehaus.plexus.util.StringUtils;

import java.io.File;
import java.util.*;

import static org.twdata.maven.mojoexecutor.MojoExecutor.*;

@Mojo(
        name = "run",
        threadSafe = true
)
public class RunMojo extends AbstractMojo {

    private static final String DEFAULT_BRIDGE_DIRECTORY = "src/main/bridge";

    @Component
    private MavenProject project;

    @Component
    private MavenSession session;

    @Component
    private BuildPluginManager pluginManager;

    @Parameter(defaultValue = "${mojoExecution}", readonly = true)
    private MojoExecution mojoExecution;

    @Parameter(property = "bridge.directory", defaultValue = DEFAULT_BRIDGE_DIRECTORY)
    private String bridgeDirectory;

    private final BridgeFileLoader bridgeFileLoader = new BridgeFileLoader();

    @Override
    public void execute() throws MojoExecutionException {
        String executionPhase = currentPhase();

        if (StringUtils.isBlank(executionPhase)) {
            getLog().warn("Unable to determine the Maven lifecycle phase for Bridge execution '"
                    + mojoExecution.getExecutionId() + "'");
            return;
        }

        File bridgeDir = new File(project.getBasedir(), bridgeDirectory);

        if (!bridgeDir.exists() || !bridgeDir.isDirectory()) {
            getLog().info("No Bridge directory found: " + bridgeDir.getPath());
            return;
        }

        List<BridgeFile> bridgeFiles = bridgeFileLoader.load(bridgeDir.toPath());

        List<BridgeFile> phaseTargets = bridgeFiles.stream()
                .filter(bridgeFile -> executionPhase.equals(phaseOf(bridgeFile)))
                .sorted(Comparator.comparing(RunMojo::orderOf))
                .toList();

        if (phaseTargets.isEmpty()) {
            getLog().info("No Bridge targets for phase '" + executionPhase + "'");
            return;
        }

        logTargets(executionPhase, phaseTargets);

        for (BridgeFile bridgeFile : phaseTargets) {
            runBridgeFile(bridgeFile, executionPhase);
        }
    }

    private void runBridgeFile(BridgeFile bridgeFile, String executionPhase)
            throws MojoExecutionException {

        PluginSection plugin = bridgeFile.plugin();
        String targetId = goalOf(bridgeFile) + ": " + bridgeFile.title();

        if (!enabledOf(bridgeFile)) {
            getLog().info("Skipped bridge-" + executionPhase + " [" + targetId + "]: disabled");
            return;
        }

        getLog().info("Starting bridge-" + executionPhase + " [" + targetId + "]");

        try {
            executeMojo(
                    plugin(
                            groupId(plugin.groupId()),
                            artifactId(plugin.artifactId()),
                            version(plugin.version())
                    ),
                    goal(goalOf(bridgeFile)),
                    configuration(toElements(bridgeFile.target())),
                    executionEnvironment(
                            project,
                            session,
                            pluginManager
                    )
            );
        } catch (MojoExecutionException exception) {
            throw new MojoExecutionException(
                    "Unable to execute mojo: " + exception.getMessage(),
                    exception
            );
        }

        getLog().info("Completed bridge-" + executionPhase + " [" + targetId + "]");
    }

    private void logTargets(String executionPhase, List<BridgeFile> targets) {
        getLog().info("Bridge targets for phase '" + executionPhase + "':");

        int index = 1;

        for (BridgeFile bridgeFile : targets) {
            getLog().info(index++ + ". " + describeTarget(bridgeFile));
        }
    }

    private String describeTarget(BridgeFile bridgeFile) {
        PluginSection plugin = bridgeFile.plugin();

        return bridgeFile.title()
                + " | plugin=" + plugin.groupId()
                + ":" + plugin.artifactId()
                + ":" + plugin.version()
                + " | goal=" + goalOf(bridgeFile)
                + " | phase=" + phaseOf(bridgeFile)
                + " | order=" + orderOf(bridgeFile)
                + " | enabled=" + enabledOf(bridgeFile)
                + " | tags=" + bridgeFile.tags();
    }

    private String currentPhase() {
        String executionId = mojoExecution.getExecutionId();

        return findBridgePlugin()
                .flatMap(bridgePlugin -> findExecution(bridgePlugin, executionId))
                .map(PluginExecution::getPhase)
                .orElse(null);
    }

    private Optional<Plugin> findBridgePlugin() {
        String groupId = mojoExecution.getGroupId();
        String artifactId = mojoExecution.getArtifactId();

        return project.getBuild().getPlugins().stream()
                .filter(plugin -> groupId.equals(plugin.getGroupId()))
                .filter(plugin -> artifactId.equals(plugin.getArtifactId()))
                .findFirst();
    }

    private Optional<PluginExecution> findExecution(Plugin bridgePlugin, String executionId) {
        return bridgePlugin.getExecutions().stream()
                .filter(execution -> executionId.equals(execution.getId()))
                .findFirst();
    }

    private static String phaseOf(BridgeFile bridgeFile) {
        return bridgeFile.plugin().phase();
    }

    private static String goalOf(BridgeFile bridgeFile) {
        return bridgeFile.plugin().goal();
    }

    private static boolean enabledOf(BridgeFile bridgeFile) {
        return bridgeFile.plugin().enabled();
    }

    private static String orderOf(BridgeFile bridgeFile) {
        String order = bridgeFile.order();

        if (order == null || order.isBlank()) {
            return "0";
        }

        return order;
    }

    private Element[] toElements(Map<String, Object> target) {
        if (target == null || target.isEmpty()) {
            return new Element[0];
        }

        List<Element> elements = new ArrayList<>();

        for (Map.Entry<String, Object> entry : target.entrySet()) {
            elements.add(toElement(entry.getKey(), entry.getValue()));
        }

        return elements.toArray(new Element[0]);
    }

    private Element toElement(String name, Object value) {
        if (value instanceof Map<?, ?> nestedMap) {
            List<Element> children = new ArrayList<>();

            for (Map.Entry<?, ?> entry : nestedMap.entrySet()) {
                children.add(toElement(String.valueOf(entry.getKey()), entry.getValue()));
            }

            return new Element(name, children.toArray(new Element[0]));
        }

        if (value instanceof List<?> values) {
            List<Element> children = new ArrayList<>();

            for (Object item : values) {
                children.add(toElement(singularName(name), item));
            }

            return new Element(name, children.toArray(new Element[0]));
        }

        return new Element(name, String.valueOf(value));
    }

    private String singularName(String name) {
        if (name.endsWith("ies")) {
            return name.substring(0, name.length() - 3) + "y";
        }

        if (name.endsWith("ses")
                || name.endsWith("xes")
                || name.endsWith("zes")
                || name.endsWith("ches")
                || name.endsWith("shes")) {
            return name.substring(0, name.length() - 2);
        }

        if (name.endsWith("s")) {
            return name.substring(0, name.length() - 1);
        }

        return name;
    }
}