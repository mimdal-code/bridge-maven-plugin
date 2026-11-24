package com.github.mimdal.bridge.mojo;

import com.github.mimdal.bridge.generation.PomConfigurationReader;
import com.github.mimdal.bridge.generation.RoundTripResult;
import com.github.mimdal.bridge.generation.RoundTripValidator;
import com.github.mimdal.bridge.generation.XmlToYamlConverter;
import com.github.mimdal.bridge.serialization.SerializationRules;
import com.github.mimdal.bridge.ui.TerminalUi;
import org.apache.maven.model.Plugin;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;
import org.codehaus.plexus.util.xml.Xpp3Dom;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Mojo(
        name = "generate",
        requiresProject = true,
        threadSafe = true
)
public final class GenerateMojo extends AbstractMojo {

    @Parameter(
            property = "bridge.plugin"
    )
    private String plugin;

    @Parameter(
            defaultValue = "${project.basedir}/src/main/bridge",
            property = "bridge.path",
            required = true
    )
    private File bridgePath;

    @Parameter(
            property = "bridge.output"
    )
    private File output;

    @Parameter(
            defaultValue = "${project}",
            readonly = true,
            required = true
    )
    private MavenProject project;

    @Parameter(
            property = "bridge.interactive",
            defaultValue = "true"
    )
    private boolean interactive;

    private final PomConfigurationReader configurationReader = new PomConfigurationReader();
    private final XmlToYamlConverter yamlConverter = new XmlToYamlConverter();

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        try (TerminalUi ui = new TerminalUi(isBatchMode())) {
            if (ui.interactive() && plugin == null) {
                generateInteractive(ui);
                return;
            }

            generateNonInteractive();
        }
    }

    private void generateInteractive(TerminalUi ui)
            throws MojoExecutionException, MojoFailureException {
        List<Plugin> plugins = project.getBuildPlugins();

        if (plugins.isEmpty()) {
            ui.warning("No plugins are declared in the project.");
            return;
        }

        ui.clear();
        ui.title("Generate bridge file");

        List<String> options = plugins.stream()
                .map(plugin -> plugin.getGroupId() + ":" + plugin.getArtifactId())
                .toList();

        int selection = ui.select("Select target plugin", options);

        if (selection < 0) {
            return;
        }

        Plugin selected = plugins.get(selection);

        String defaultOutput = "src/main/bridge/"
                + selected.getArtifactId() + ".yaml";

        ui.println("");
        ui.muted("Output bridge file");
        String outputValue = ui.prompt(defaultOutput);

        Path outputFile = bridgePath.toPath()
                .resolve(outputValue == null || outputValue.isBlank()
                        ? defaultOutput
                        : outputValue);

        Map<String, Object> root = createRoot(selected);

        ui.clear();
        ui.title("Preview");

        ui.println(toYaml(root));
        ui.println("");

        int action = ui.select(
                "Write bridge file?",
                List.of(
                        "Write",
                        "Cancel"
                )
        );

        if (action != 0) {
            ui.warning("Generation cancelled.");
            return;
        }

        write(outputFile, root);

        ui.success("Bridge file written to: " + outputFile);
        ui.waitForEnter();
    }

    private void generateNonInteractive()
            throws MojoExecutionException, MojoFailureException {
        if (plugin == null) {
            throw new MojoFailureException(
                    "'bridge.plugin' is required in non-interactive mode"
            );
        }

        String[] coordinates = plugin.split(":");

        if (coordinates.length != 2) {
            throw new MojoFailureException(
                    "'bridge.plugin' must use groupId:artifactId format: " + plugin
            );
        }

        String groupId = coordinates[0];
        String artifactId = coordinates[1];

        Plugin targetPlugin = findPlugin(groupId, artifactId)
                .orElseThrow(() -> new MojoFailureException(
                        "Target plugin is not declared in the project: " + plugin
                ));

        Path bridgeFile = output == null
                ? bridgePath.toPath().resolve(artifactId + ".yaml")
                : output.toPath();

        Map<String, Object> root = createRoot(targetPlugin);

        write(bridgeFile, root);

        getLog().info("Bridge file written to: " + bridgeFile);
    }

    private Map<String, Object> createRoot(Plugin targetPlugin)
            throws MojoExecutionException, MojoFailureException {
        Xpp3Dom configuration = configurationReader.readConfiguration(
                project,
                targetPlugin.getGroupId(),
                targetPlugin.getArtifactId()
        );

        Map<String, Object> targetConfiguration = yamlConverter.convert(configuration);

        SerializationRules rules = new SerializationRules(Map.of());
        RoundTripValidator validator = new RoundTripValidator(rules);

        RoundTripResult result = validator.validate(
                configuration,
                targetConfiguration
        );

        if (!result.valid()) {
            throw new MojoFailureException(result.message());
        }

        Map<String, Object> pluginSection = new LinkedHashMap<>();
        pluginSection.put("groupId", targetPlugin.getGroupId());
        pluginSection.put("artifactId", targetPlugin.getArtifactId());
        pluginSection.put("version", targetPlugin.getVersion());
        pluginSection.put("enabled", true);
        pluginSection.put("goal", "");
        pluginSection.put("phase", "");

        Map<String, Object> root = new LinkedHashMap<>();
        root.put("plugin", pluginSection);
        root.put("debug", false);
        root.put("target", Map.of("configuration", targetConfiguration));

        return root;
    }

    private java.util.Optional<Plugin> findPlugin(String groupId, String artifactId) {
        return project.getBuildPlugins().stream()
                .filter(candidate -> groupId.equals(candidate.getGroupId()))
                .filter(candidate -> artifactId.equals(candidate.getArtifactId()))
                .findFirst();
    }

    private String toYaml(Map<String, Object> root) {
        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setIndent(2);

        return new Yaml(options).dump(root);
    }

    private void write(Path output, Map<String, Object> root)
            throws MojoExecutionException {
        try {
            Files.createDirectories(output.getParent());

            DumperOptions options = new DumperOptions();
            options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
            options.setIndent(2);

            Yaml yaml = new Yaml(options);

            Files.writeString(
                    output,
                    yaml.dump(root),
                    StandardCharsets.UTF_8
            );
        } catch (Exception e) {
            throw new MojoExecutionException(
                    "Unable to write bridge file: " + output,
                    e
            );
        }
    }

    private boolean isBatchMode() {
        return System.getProperty("maven.batch.mode", "false").equals("true");
    }
}