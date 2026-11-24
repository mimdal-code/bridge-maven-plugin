# Bridge Maven Plugin — Product and Development Contract

`bridge-maven-plugin` is a Maven plugin that lets developers configure supported Maven plugins through YAML files. It converts YAML into Maven plugin configuration and executes target plugin goals; it does not validate or interpret target-plugin business rules.

```xml
<groupId>com.github.mimdal</groupId>
<artifactId>bridge-maven-plugin</artifactId>
<version>1.0.0-SNAPSHOT</version>
```

Command prefix:

```bash
mvn bridge:<goal>
```

## Product model

The bridge supports two integration paths.

| Path | User POM | YAML owner | Target plugin | Best for |
|---|---|---|---|---|
| Generic bridge | Requires `bridge-maven-plugin` | Bridge | Ordinary Maven plugin | Existing plugins without code changes |
| Native bridge API | Requires only target plugin | Target plugin | YAML-enabled Maven plugin | Plugins with first-class YAML support |

Both paths can coexist in one project.

```text
                         ┌──────────────────────────┐
                         │       User YAML file      │
                         └────────────┬─────────────┘
                                      │
                 ┌────────────────────┴────────────────────┐
                 │                                          │
        Generic bridge path                        Native bridge path
                 │                                          │
       bridge-maven-plugin                     Target plugin + bridge API
                 │                                          │
   YAML -> Maven XML configuration          YAML -> plugin-native model
                 │                                          │
        Target plugin Mojo                         Target plugin Mojo
                 │                                          │
              Maven build                               Maven build
```

## Core responsibility

```text
YAML bridge file -> resolved references -> Maven plugin configuration -> target plugin goal
```

The bridge is a serialization and integration layer, not a replacement for the target plugin.

| Concern | Owner |
|---|---|
| Read and validate bridge YAML | Bridge |
| Resolve references and tags | Bridge |
| Convert YAML to Maven configuration | Bridge |
| Select and resolve target plugin/goal | Bridge |
| Execute target plugin goal | Bridge |
| Interpret target-plugin settings | Target plugin |
| Validate target-plugin business rules | Target plugin |
| Build assemblies, compile code, create images | Target plugin |
| Report target-plugin failures | Target plugin |

If a target plugin rejects a configuration, the bridge preserves the original failure and directs the user to rerun with `-X` for target-plugin diagnostics.

## Core concepts

| Term | Meaning |
|---|---|
| **Bridge** | This Maven plugin |
| **Bridge file** | One YAML file consumed by the bridge |
| **Bridge path** | Root folder containing bridge files |
| **Target plugin** | The Maven plugin ultimately configured or executed |
| **Target goal** | A Mojo/goal of the target plugin |
| **Target configuration** | Maven configuration generated from YAML |
| **Target reference** | A reusable YAML fragment for target configuration |
| **Serialization** | Conversion from YAML structure to Maven XML/configuration structure |
| **Serialization hint** | A rule that resolves an ambiguous YAML-to-XML conversion |
| **Tag** | A bridge-file selector used to run a subset of files |
| **Effective XML** | The final Maven XML configuration sent to the target plugin |
| **Round trip** | POM XML → YAML → equivalent POM XML |
| **Native YAML plugin** | A target plugin that embeds the bridge API and owns its YAML semantics |
| **Namespace** | The YAML root key owned by a target plugin |

## Naming rules

Use singular nouns for bridge YAML keys, even when the value is a list:

```yaml
tag
phase
goal
descriptorRef
format
fileSet
dependencySet
```

The bridge may generate plural Maven XML containers when the target plugin requires them:

```yaml
descriptorRef:
  - jar-with-dependencies
```

```xml
<descriptorRefs>
  <descriptorRef>jar-with-dependencies</descriptorRef>
</descriptorRefs>
```

## Generic bridge YAML

Every generic bridge file has this structure:

```yaml
plugin:
  groupId: org.apache.maven.plugins
  artifactId: maven-assembly-plugin
  version: 3.7.1
  enabled: true
  goal: single
  phase: package

debug: false

tag:
  - distribution
  - docker

target:
  configuration:
    descriptorRef:
      - jar-with-dependencies

target-ref:
  runtimeDependency: &runtime-dependency
    outputDirectory: lib
    scope: runtime

bridge:
  reference:
    - _assembly-ref.yaml

  serialization:
    descriptorRef:
      itemElement: descriptorRef

  execution:
    policy: fail
```

| Root | Owner | Purpose |
|---|---|---|
| `plugin` | Bridge | Identifies, enables, and schedules the target plugin |
| `debug` | Bridge | Enables bridge diagnostics for the file |
| `tag` | Bridge | Selects the file for a bridge run |
| `target` | Target plugin | Configuration destined for the target plugin |
| `target-ref` | Target plugin | Reusable fragments for target configuration |
| `bridge` | Bridge | Bridge policies, imported references, and serialization hints |

`plugin` identifies the target plugin but remains bridge metadata because the bridge uses it for resolution and execution.

## Plugin section

```yaml
plugin:
  groupId: org.apache.maven.plugins
  artifactId: maven-assembly-plugin
  version: 3.7.1
  enabled: true
  goal: single
  phase: package
```

| Field | Required | Meaning |
|---|---:|---|
| `groupId` | Yes | Target plugin group ID |
| `artifactId` | Yes | Target plugin artifact ID |
| `version` | Recommended | Target plugin version |
| `enabled` | Yes | Enables or disables the bridge file |
| `goal` | Yes | Target plugin goal |
| `phase` | Yes | Maven phase in which the bridge processes the file |

The bridge does not assume a target plugin’s lifecycle phase. The YAML `phase` must match the Maven phase in which `bridge:run` executes.

## Debug

`debug` is mandatory and visible in every bridge file:

```yaml
debug: false
```

It enables bridge diagnostics for that file only:

```yaml
debug: true
```

Debug output includes:

- Bridge file path.
- Target plugin and goal.
- Current Maven phase.
- Resolved references and anchors.
- Serialization decisions.
- Effective XML.
- Invocation policy.
- Target-plugin invocation result.

Command line overrides YAML:

```bash
mvn -Dbridge.debug=true package
```

Precedence:

```text
1. -Dbridge.debug
2. YAML debug value
```

Bridge debug does not enable another plugin’s internal debug logging. For target-plugin internals, use:

```bash
mvn -X package
```

## Tag

`tag` selects a subset of bridge files:

```yaml
tag:
  - distribution
  - docker
```

Run files with either tag:

```bash
mvn -Dbridge.tag=docker,distribution package
```

Selection rules:

```text
1. File must be valid YAML.
2. plugin.enabled must be true.
3. plugin.phase must match the current Maven phase.
4. If a tag filter is supplied, at least one file tag must match.
5. Convert and execute the file.
```

If no tag filter is supplied, every enabled file matching the current phase runs.

`tag` is bridge metadata and is never serialized into target-plugin configuration.

## Target

Everything under `target` is intended for the target plugin:

```yaml
target:
  configuration:
    descriptorRef:
      - jar-with-dependencies
```

The bridge converts `target.configuration` into Maven’s configuration structure:

```xml
<configuration>
  <descriptorRefs>
    <descriptorRef>jar-with-dependencies</descriptorRef>
  </descriptorRefs>
</configuration>
```

The bridge does not interpret whether the configuration is semantically valid. The target plugin does.

## Target references

`target-ref` defines reusable fragments for deeply nested target configuration:

```yaml
target-ref:
  runtimeDependency: &runtime-dependency
    outputDirectory: lib
    scope: runtime

  classFileSet: &class-file-set
    directory: ${project.build.outputDirectory}
    outputDirectory: /
    include:
      - "**/*.class"
```

Use a fragment inside `target`:

```yaml
target:
  configuration:
    inlineDescriptor:
      - id: application
        format:
          - zip
        dependencySet:
          - *runtime-dependency
        fileSet:
          - *class-file-set
```

`&name` and `*name` are standard YAML anchor and alias syntax, not bridge-specific syntax.

| Syntax | YAML meaning | Bridge meaning |
|---|---|---|
| `&name` | Defines an anchor | Defines a reusable target fragment |
| `*name` | Refers to an anchor | Uses the fragment in target configuration |
| `<<: *name` | Merge-key convention | Inherits fragment fields with local overrides |

Reference rules:

- References are resolved before serialization.
- References must be acyclic.
- Reference depth is limited.
- Each alias usage receives a resolved copy.
- Lists are replaced, not merged, unless a future explicit merge strategy is defined.
- `target-ref` cannot contain `plugin`, `debug`, `tag`, or `bridge`.
- Unknown aliases fail with the file, YAML path, and available alias names.

## Shared reference files

For larger projects, place shared fragments in a fragment file:

```text
src/main/bridge/
  _assembly-ref.yaml
  assembly.yaml
```

`_assembly-ref.yaml`:

```yaml
target-ref:
  runtimeDependency: &runtime-dependency
    outputDirectory: lib
    scope: runtime
```

`assembly.yaml`:

```yaml
bridge:
  reference:
    - _assembly-ref.yaml

target:
  configuration:
    inlineDescriptor:
      - dependencySet:
          - *runtime-dependency
```

Rules:

- Files beginning with `_` are fragments, not executable bridge files.
- A fragment file cannot contain `plugin` or `target.configuration` at its root.
- A bridge file explicitly declares its references.
- References are loaded in declared order.
- Anchor names should be namespaced when multiple files are imported.

## Serialization rules

The bridge uses deterministic YAML-to-Maven-XML rules.

| YAML construct | Maven XML result |
|---|---|
| Scalar | `<key>value</key>` |
| Mapping | Nested XML element |
| Sequence | Repeated child elements |
| `null` | Omit element |
| Empty string | Empty element |
| Boolean | `true` or `false` |
| Number | Canonical decimal text |
| `${...}` | Preserved unchanged |
| Unknown key | Error by default |

Examples:

```yaml
release: 17
```

```xml
<release>17</release>
```

```yaml
archive:
  addMavenDescriptor: false
```

```xml
<archive>
  <addMavenDescriptor>false</addMavenDescriptor>
</archive>
```

```yaml
include:
  - a
  - b
```

```xml
<include>a</include>
<include>b</include>
```

For a list, the bridge must know the repeated child-element name. Use a serialization hint when it cannot be safely derived:

```yaml
bridge:
  serialization:
    descriptorRef:
      itemElement: descriptorRef
```

The Compiler Plugin is a key example:

```yaml
target:
  configuration:
    compilerArg:
      - -Xlint:all
```

```yaml
bridge:
  serialization:
    compilerArg:
      itemElement: arg
```

Produces:

```xml
<compilerArgs>
  <arg>-Xlint:all</arg>
</compilerArgs>
```

Serialization hints belong under `bridge`, never under `target` or `target-ref`.

## Assembly support

Assembly is the first supported target plugin.

Supported goal:

```text
org.apache.maven.plugins:maven-assembly-plugin:single
```

Supported configuration forms:

| Priority | Form | Bridge behavior |
|---:|---|---|
| 1 | `descriptorRef` | Direct pass-through |
| 2 | `descriptor` | Direct pass-through of descriptor paths |
| 3 | `inlineDescriptor` | Convert YAML assembly structure to inline descriptor configuration |

### Descriptor reference

```yaml
target:
  configuration:
    descriptorRef:
      - jar-with-dependencies
```

```xml
<configuration>
  <descriptorRefs>
    <descriptorRef>jar-with-dependencies</descriptorRef>
  </descriptorRefs>
</configuration>
```

No Assembly XML file is required.

### External descriptor

```yaml
target:
  configuration:
    descriptor:
      - src/main/assembly/application.xml
```

```xml
<configuration>
  <descriptors>
    <descriptor>src/main/assembly/application.xml</descriptor>
  </descriptors>
</configuration>
```

The bridge preserves the descriptor path; Assembly reads and validates it.

### Inline descriptor

```yaml
target:
  configuration:
    inlineDescriptor:
      - id: application
        format:
          - zip
        includeBaseDirectory: false
        fileSet:
          - directory: ${project.build.outputDirectory}
            outputDirectory: /
            include:
              - "**/*.class"
        dependencySet:
          - outputDirectory: lib
            scope: runtime
```

The bridge converts this into Assembly’s inline-descriptor configuration. It supports the complete Assembly descriptor structure in principle: files, file sets, dependency sets, module sets, filters, components, container descriptor handlers, and archive settings.

The bridge serializes structure; Assembly validates semantics and builds the archive.

## Built-in plugins

Some Maven plugins already have default lifecycle bindings. For these plugins, the bridge treats YAML as an optional configuration overlay for the plugin’s existing execution; it must not blindly invoke the plugin again.

| Type | Example | Default behavior | Bridge strategy |
|---|---|---|---|
| Default-bound plugin | Compiler Plugin | Maven already runs it during the lifecycle | Merge YAML into its existing execution |
| Explicit plugin | Assembly Plugin | User adds it to the POM | Bridge may invoke it directly or merge into an existing execution |

For Compiler, this POM is enough to compile:

```xml
<packaging>jar</packaging>
```

Maven automatically runs `maven-compiler-plugin:compile` during `compile`.

A YAML-only configuration is valid:

```yaml
plugin:
  groupId: org.apache.maven.plugins
  artifactId: maven-compiler-plugin
  enabled: true
  goal: compile
  phase: compile

debug: false

target:
  configuration:
    release: 17
    encoding: UTF-8
```

No `<plugin>` entry for the Compiler Plugin is required in the POM. The bridge merges this YAML into the implied execution.

Effective configuration:

```xml
<configuration>
  <release>17</release>
  <encoding>UTF-8</encoding>
</configuration>
```

Direct invocation of a default-bound plugin can duplicate work. For default-bound plugins, use inject/merge:

```text
Find the existing implied or POM-declared execution.
Merge YAML configuration into it.
Let Maven execute it once.
```

Configuration precedence:

```text
1. Target plugin default value
2. Maven default lifecycle configuration
3. POM plugin configuration
4. YAML target configuration
```

YAML overrides POM values only when the user explicitly provides them.

For version 1, support only well-known default-bound plugins:

```text
maven-compiler-plugin:compile
maven-compiler-plugin:testCompile
maven-surefire-plugin:test
maven-jar-plugin:jar
maven-resources-plugin:resources
```

For unknown plugins, require an explicit POM plugin declaration or use `direct` with a clear duplicate-execution warning.

## Maven integration

Only `bridge:run` participates in the Maven build.

```xml
<plugin>
  <groupId>com.github.mimdal</groupId>
  <artifactId>bridge-maven-plugin</artifactId>
  <version>1.0.0-SNAPSHOT</version>

  <configuration>
    <bridgePath>${project.basedir}/src/main/bridge</bridgePath>
  </configuration>

  <executions>
    <execution>
      <id>bridge-package</id>
      <phase>package</phase>
      <goals>
        <goal>run</goal>
      </goals>
    </execution>
  </executions>
</plugin>
```

The Mojo has no `defaultPhase` because the bridge cannot know a target plugin’s business phase. The POM execution declares the phase; the YAML `plugin.phase` selects which files the bridge processes.

Multiple phases require multiple executions:

```xml
<executions>
  <execution>
    <id>bridge-compile</id>
    <phase>compile</phase>
    <goals>
      <goal>run</goal>
    </goals>
  </execution>

  <execution>
    <id>bridge-package</id>
    <phase>package</phase>
    <goals>
      <goal>run</goal>
    </goals>
  </execution>
</executions>
```

## Execution policy

```yaml
bridge:
  execution:
    policy: fail
```

| Policy | Behavior |
|---|---|
| `direct` | Bridge invokes the target goal itself |
| `fail` | Bridge refuses when the target goal is already bound to the same phase |
| `inject` | Merge YAML into the existing target-plugin execution |
| `replace` | Future: disable the existing execution and use YAML instead |

`fail` is the recommended default for safety.

For built-in plugins, `inject` is the default. For Assembly, `direct` is appropriate when no Assembly execution already exists.

## Duplicate execution

If the target plugin goal is already bound to the same Maven phase, direct invocation can duplicate work.

```text
Maven default binding: compiler:compile
Bridge direct invocation: compiler:compile
```

That is incorrect.

The bridge resolves the effective project model and asks:

```text
Is the target plugin goal already bound to this phase
through default packaging bindings, pluginManagement, or POM plugin configuration?
```

| Situation | Bridge behavior |
|---|---|
| Native plugin already executes in the same phase | Skip direct invocation; native plugin owns execution |
| Native plugin is not bound to the phase | Bridge may invoke it directly, if policy allows |
| Ordinary plugin already executes in the same phase | Fail, inject, or replace according to policy |
| Ordinary plugin has no existing execution | Bridge invokes it directly |

## Native bridge API

The bridge API is a library embedded by target-plugin developers. A YAML-enabled target plugin declares its own YAML namespace, reads its own YAML files, validates them, and executes normally in Maven.

```text
Target plugin + bridge API -> native YAML support
User YAML -> target plugin namespace -> target plugin execution
```

The user does not add `bridge-maven-plugin` to the POM for native YAML support.

### API artifact

```xml
<dependency>
  <groupId>com.github.mimdal</groupId>
  <artifactId>bridge-api</artifactId>
  <version>1.0.0</version>
  <scope>provided</scope>
</dependency>
```

### API contract

```java
public interface BridgeTargetAdapter {
    boolean supports(TargetPlugin target);

    YamlSchema schema();

    ValidationResult validate(BridgeContext context, YamlDocument yaml);

    Object adapt(BridgeContext context, YamlDocument yaml) throws BridgeException;
}
```

The bridge calls the adapter after resolving references, tags, and plugin identity, but before invoking the target Mojo.

### Adapter implementation

```java
@Named("assembly")
@Singleton
public class AssemblyBridgeAdapter implements BridgeTargetAdapter {

    @Override
    public boolean supports(TargetPlugin target) {
        return target.matches(
            "org.apache.maven.plugins",
            "maven-assembly-plugin"
        );
    }

    @Override
    public YamlSchema schema() {
        return AssemblyYamlSchema.INSTANCE;
    }

    @Override
    public ValidationResult validate(BridgeContext context, YamlDocument yaml) {
        return AssemblyYamlValidator.validate(yaml);
    }

    @Override
    public Object adapt(BridgeContext context, YamlDocument yaml) {
        return AssemblyYamlMapper.toConfiguration(yaml);
    }
}
```

The adapter is packaged inside the target plugin JAR:

```text
my-plugin.jar
├── org/example/myplugin/...
└── META-INF/services/
    └── com.github.mimdal.bridge.api.BridgeTargetAdapter
```

The bridge discovers adapters through Java’s standard `ServiceLoader` mechanism.

### Native YAML ownership

Each target plugin chooses its own YAML root namespace:

| Plugin | YAML root |
|---|---|
| Assembly Plugin | `assembly` |
| Docker plugin | `docker` |
| Shadow plugin | `shadow` |
| Custom deploy plugin | `deploy` |
| Compiler Plugin | `compiler` |

Example:

```yaml
assembly:
  goal: single
  phase: package
  enabled: true

  debug: false

  tag:
    - distribution

  target:
    descriptorRef:
      - jar-with-dependencies
```

The target plugin owns:

- Root namespace.
- YAML schema.
- Required and optional fields.
- Defaults.
- Validation.
- Conversion to its internal configuration.
- Business rules.
- Error messages.

The bridge API provides reusable infrastructure, but does not impose a universal target schema.

### Runtime flow

```text
1. bridge:run starts
2. Bridge discovers YAML files
3. Bridge resolves plugin coordinates, goal, phase, tag, references
4. Bridge finds a native adapter for the target plugin
5. Bridge asks adapter for YAML schema
6. Bridge validates bridge-level rules
7. Adapter validates plugin-level YAML semantics
8. Adapter converts YAML to its native configuration model
9. Bridge injects the model into the target Mojo
10. Target plugin executes normally
```

If no native adapter exists, the bridge uses generic YAML-to-Maven-XML serialization.

### Mojo integration

The target Mojo can accept either normal Maven configuration or a bridge-provided YAML model:

```java
@Mojo(name = "single")
public class AssemblySingleMojo extends AbstractMojo {

    @Parameter
    private DescriptorRefs descriptorRefs;

    @Parameter
    private Descriptors descriptors;

    @Parameter(required = false, readonly = true)
    private BridgeYamlConfiguration bridgeConfiguration;
}
```

The bridge injects `bridgeConfiguration` only when a native adapter is available.

Alternatively, the adapter can produce the exact object type the Mojo expects:

```java
@Override
public Object adapt(BridgeContext context, YamlDocument yaml) {
    return AssemblyYamlMapper.toAssemblyConfiguration(yaml);
}
```

### Bridge runtime API

```java
public interface BridgeRuntime {
    BridgeFileLoader files();
    ReferenceResolver references();
    TagSelector tags();
    PhaseMatcher phases();
    DebugControl debug();
    BridgeContext context();
}
```

A target plugin uses it inside its Mojo:

```java
@Mojo(name = "single")
public class AssemblySingleMojo extends AbstractMojo {

    @Parameter(defaultValue = "${assembly.bridge.path}")
    private File bridgePath;

    @Parameter(defaultValue = "package")
    private String bridgePhase;

    @Parameter
    private String bridgeTag;

    @Parameter(defaultValue = "false")
    private boolean bridgeDebug;

    @Component
    private BridgeRuntime bridge;

    @Override
    public void execute() throws MojoExecutionException {
        BridgeContext context = bridge.context()
            .plugin("org.apache.maven.plugins:maven-assembly-plugin")
            .goal("single")
            .namespace("assembly")
            .path(bridgePath)
            .phase(bridgePhase)
            .tag(bridgeTag)
            .debug(bridgeDebug)
            .build();

        List<YamlDocument> documents =
            bridge.files().load(context);

        List<YamlDocument> selected =
            bridge.tags().select(context, documents);

        for (YamlDocument document : selected) {
            AssemblyConfiguration configuration =
                AssemblyYamlMapper.toConfiguration(document);

            executeAssembly(configuration);
        }
    }
}
```

### Native POM configuration

```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-assembly-plugin</artifactId>
  <version>3.7.1</version>

  <configuration>
    <bridge>
      <path>${project.basedir}/src/main/assembly</bridge>
      <phase>package</phase>
    </bridge>
  </configuration>

  <executions>
    <execution>
      <id>assembly-bridge</id>
      <phase>package</phase>
      <goals>
        <goal>single</goal>
      </goals>
    </execution>
  </executions>
</plugin>
```

The user does not add `bridge-maven-plugin` to the POM.

### Native YAML location

The target plugin defines the default YAML location:

```text
src/main/assembly
```

The user can override it:

```xml
<configuration>
  <bridge>
    <path>${project.basedir}/src/main/assembly</bridge>
  </bridge>
</configuration>
```

Or use a Maven property:

```xml
<properties>
  <assembly.bridge.path>src/main/assembly</assembly.bridge.path>
</properties>
```

```xml
<configuration>
  <bridge>
    <path>${assembly.bridge.path}</bridge>
  </bridge>
</configuration>
```

The plugin can support:

- One YAML file.
- Multiple YAML files.
- A directory scan.
- Explicit file paths.
- Tag-based selection.
- Profile-based selection.

### Native phase validation

The POM is the source of truth for Maven lifecycle binding. YAML may declare a phase:

```yaml
assembly:
  phase: package
```

The plugin validates that the YAML phase matches the Maven execution phase:

```text
POM execution phase: package
YAML phase: package
```

If they differ:

```text
[ERROR] assembly: YAML phase 'test' does not match Maven execution phase 'package'.
[ERROR] assembly: Bridge file: src/main/assembly/assembly.yaml
```

For built-in plugins, the plugin can use its existing default lifecycle binding. YAML only supplies optional configuration; it does not create a second compilation.

### API versioning

Use semantic versioning:

```text
bridge-api 1.0.0
```

The adapter declares the API version it supports:

```java
public interface BridgeTargetAdapter {
    String bridgeApiVersion();
}
```

| Bridge API | Adapter API | Result |
|---|---|---|
| Same major version | Same major version | Supported |
| New minor version | Older minor version | Usually compatible |
| New major version | Older major version | Not supported |
| No adapter | Any plugin | Generic serialization only |

The bridge never forces a target plugin to upgrade immediately.

### Native manifest

For a native plugin, the adapter can provide manifest data:

```java
@Override
public TargetManifest manifest() {
    return TargetManifest.builder()
        .plugin("org.apache.maven.plugins:maven-assembly-plugin")
        .supportedVersions("3.7.0", "3.7.1")
        .goals("single")
        .schema(AssemblyYamlSchema.INSTANCE)
        .build();
}
```

For non-native plugins, the bridge still needs a manifest or built-in serialization rules.

## Namespace resolution

When the bridge plugin encounters a YAML file, use this order:

```text
1. Determine YAML root namespace.
2. Find native adapter for that namespace/plugin.
3. If native adapter exists:
     - Validate bridge-level metadata.
     - Let native plugin own YAML semantics.
     - Do not invoke target plugin directly.
4. If no native adapter exists:
     - Use generic bridge serialization.
     - Resolve target plugin and goal.
     - Convert YAML to Maven XML.
     - Invoke target plugin according to execution policy.
```

## Goals

### Developer goals

These goals are interactive developer tools. They are not lifecycle-bound, do not belong in a project POM, and do not execute a target plugin.

```bash
mvn bridge:list
mvn bridge:effective-xml
mvn bridge:generate
```

| Goal | Purpose |
|---|---|
| `bridge:list` | Discover and inspect bridge files |
| `bridge:effective-xml` | Preview the Maven XML that would be sent to the target plugin |
| `bridge:generate` | Convert an existing POM plugin configuration into YAML |

### Build goal

```bash
mvn bridge:run
```

`bridge:run` discovers bridge files, selects those matching the current phase and tag filter, converts them, and invokes the target plugin goal.

It is bound to Maven phases through the project POM.

### Validation goal

```bash
mvn bridge:validate
```

Validates bridge files without executing a target plugin. It checks YAML syntax, plugin resolution, references, tags, and serialization rules.

## Interactive UX

`bridge:list`, `bridge:effective-xml`, and `bridge:generate` use a clean, colorful, full-screen terminal UI.

They do not print Maven timestamps, `[INFO]`, or unrelated Maven log output.

```text
┌──────────────────────────────────────────────────────────────┐
│  bridge                                                      │
└──────────────────────────────────────────────────────────────┘

  Bridge file
  1) assembly.yaml
     target  maven-assembly-plugin:3.7.1:single
     phase   package
     tag     distribution, docker
     state   enabled

  2) docker.yaml
     target  docker-maven-plugin:0.45.0:build
     phase   package
     tag     docker
     state   enabled

  Select bridge file
  > 1
```

Color semantics:

| Color | Meaning |
|---|---|
| Cyan / blue | Titles, selection, prompt |
| Green | Valid, enabled, success |
| Yellow | Warning, skipped, ambiguous |
| Red | Error, disabled, dangerous action |
| Gray | Metadata, paths, hints |

Interactive mode is enabled only when a terminal is available. Maven batch mode, redirected output, and CI environments use plain non-interactive output.

```bash
mvn -B bridge:list
```

`-B` disables interactive prompting.

## Non-interactive commands

Every interactive prompt has a property-based equivalent.

```bash
mvn -B bridge:effective-xml \
  -Dbridge.file=src/main/bridge/assembly.yaml
```

```bash
mvn -B bridge:generate \
  -Dbridge.plugin=org.apache.maven.plugins:maven-assembly-plugin \
  -Dbridge.output=src/main/bridge/assembly.yaml
```

```bash
mvn -B bridge:run \
  -Dbridge.tag=docker \
  -Dbridge.confirm=false
```

## User journey

```text
1. Discover bridge files
2. Understand target plugin, goal, phase, and tags
3. Validate before building
4. Preview effective XML
5. Select a subset with tag
6. Run during Maven lifecycle
7. Diagnose failure
8. Migrate existing POM configuration
```

### Discover

```bash
mvn bridge:list
```

Shows bridge files, target plugins, goals, phases, tags, and enabled state.

### Validate

```bash
mvn bridge:validate
```

Reports all bridge-level errors without executing target plugins.

### Preview

```bash
mvn bridge:effective-xml
```

Shows the exact Maven XML configuration that `bridge:run` would send.

### Select and run

```bash
mvn -Dbridge.tag=docker package
```

Runs only bridge files tagged `docker` in the current phase.

### Diagnose

When a target plugin fails:

```text
[ERROR] bridge: Target plugin failed.
[ERROR] bridge: Bridge file: src/main/bridge/assembly.yaml
[ERROR] bridge: Target: maven-assembly-plugin:3.7.1:single
[ERROR] bridge: Original message: ...
[ERROR] bridge:
[ERROR] bridge: This failure was reported by the target plugin.
[ERROR] bridge: Run again with -X for detailed diagnostics:
[ERROR] bridge:   mvn -X package
```

The bridge preserves the original exception as the cause. It does not claim a target-plugin business failure is a bridge serialization error.

### Migrate

```bash
mvn bridge:generate \
  -Dbridge.plugin=org.apache.maven.plugins:maven-assembly-plugin \
  -Dbridge.output=src/main/bridge/assembly.yaml
```

Reads existing POM plugin configuration and creates a YAML counterpart. The original POM is not modified unless the user explicitly requests migration.

## Error UX

Error messages must answer:

```text
What failed?
Where did it fail?
Why did it fail?
How do I fix it?
```

Example:

```text
[ERROR] bridge: Invalid configuration in src/main/bridge/assembly.yaml
[ERROR] bridge:
[ERROR] bridge: Target plugin: maven-assembly-plugin:3.7.1
[ERROR] bridge: Target goal: single
[ERROR] bridge: Configuration path: target.configuration.inlineDescriptor[0].fileSet[0]
[ERROR] bridge:
[ERROR] bridge: Problem:
[ERROR] bridge:   Cannot determine item element for list 'include'.
[ERROR] bridge:
[ERROR] bridge: Add:
[ERROR] bridge:
[ERROR] bridge: bridge:
[ERROR] bridge:   serialization:
[ERROR] bridge:     include:
[ERROR] bridge:       itemElement: include
```

Error categories:

| Category | Owner | Example |
|---|---|---|
| Bridge file error | Bridge | Invalid YAML or missing required root |
| Resolution error | Bridge | Unknown plugin, version, or goal |
| Serialization error | Bridge | Ambiguous list item element |
| Execution policy error | Bridge | Duplicate target-goal execution |
| Target-plugin error | Target plugin | Invalid Assembly file set |

Use `MojoFailureException` for expected bridge/configuration failures and `MojoExecutionException` for resolution or execution failures. Preserve the target plugin’s original exception as the cause.

## Logging

| Level | Use |
|---|---|
| `debug` | YAML resolution, serialization decisions, effective XML, invocation details |
| `info` | Normal bridge progress |
| `warn` | Non-fatal ambiguity or deprecation |
| `error` | Failure that stops the build |

Normal `bridge:run` output is concise:

```text
[INFO] bridge: Bridge path: src/main/bridge
[INFO] bridge: Phase: package
[INFO] bridge: Selected 2 bridge files.
[INFO] bridge: Processing src/main/bridge/assembly.yaml
[INFO] bridge:   Target: maven-assembly-plugin:3.7.1:single
[INFO] bridge: Bridge completed successfully.
```

Detailed output requires:

```bash
mvn -Dbridge.debug=true package
```

or:

```bash
mvn -X package
```

## Package structure

```text
com.github.mimdal.bridge
├── mojo
├── bridgefile
├── serialization
├── target
├── execution
├── generation
└── error
```

| Package | Responsibility |
|---|---|
| `mojo` | Maven entry points: `RunMojo`, `GenerateMojo`, and later inspection goals |
| `bridgefile` | YAML file discovery, parsing, model, tags, references |
| `serialization` | YAML-to-Maven configuration conversion |
| `target` | Target plugin and goal resolution |
| `execution` | Mojo execution and execution policy |
| `generation` | POM XML-to-YAML conversion |
| `error` | Bridge exceptions and diagnostics |

## Initial classes

About 20–25 production classes for version 1:

```text
mojo.RunMojo
mojo.GenerateMojo

bridgefile.BridgeFile
bridgefile.BridgeFileLoader
bridgefile.BridgeFileLocator
bridgefile.PluginSelector
bridgefile.TargetPlugin
bridgefile.ExecutionRequest

serialization.ConfigurationBuilder
serialization.YamlNodeConverter
serialization.XmlConfigurationBuilder
serialization.SerializationRuleResolver
serialization.SerializationHint
serialization.ListSerializationStrategy
serialization.ValueSerializer

target.TargetPluginResolver
target.TargetGoalResolver

execution.MojoExecutionFactory
execution.TargetMojoInvoker
execution.ExecutionPolicy

generation.PomConfigurationReader
generation.XmlToYamlConverter
generation.BridgeFileWriter

error.BridgeException
error.SerializationException
error.TargetPluginResolutionException
error.ExecutionPolicyException
```

## Development roadmap

### Phase 1 — Core bridge

Deliver the generic bridge for Assembly.

```text
YAML file model
Bridge file discovery
YAML parsing
Plugin selector
Target plugin resolution
Target goal resolution
Assembly descriptorRef
Assembly descriptor
Assembly inlineDescriptor
YAML-to-Maven-XML serializer
Serialization hints
RunMojo
Execution policy
Error reporting
```

Acceptance:

```bash
mvn bridge:run
```

Runs an Assembly bridge file during `package`.

### Phase 2 — Validation and preview

Deliver inspection without target-plugin execution.

```text
ValidateMojo
EffectiveXmlMojo
Reference resolution
Tag selection
Phase matching
Serialization diagnostics
Effective XML generation
```

Acceptance:

```bash
mvn bridge:validate
mvn bridge:effective-xml
```

Reports bridge errors and shows effective XML without running Assembly.

### Phase 3 — Developer experience

Deliver interactive developer tools.

```text
ListMojo
Interactive terminal UI
Color scheme
Non-interactive fallback
Bridge file discovery UI
Effective XML UI
Generate UI
```

Acceptance:

```bash
mvn bridge:list
mvn bridge:effective-xml
mvn bridge:generate
```

Provides a clean interactive experience and non-interactive fallback.

### Phase 4 — POM migration

Deliver POM-to-YAML conversion.

```text
PomConfigurationReader
XmlToYamlConverter
BridgeFileWriter
Plugin selection
Configuration extraction
Round-trip validation
```

Acceptance:

```bash
mvn bridge:generate
```

Creates YAML from an existing POM plugin configuration.

### Phase 5 — Built-in plugin support

Deliver optional overlays for default-bound plugins.

```text
Default binding detection
Inject policy
Compiler Plugin support
Surefire Plugin support
Jar Plugin support
Resources Plugin support
Configuration merge rules
```

Acceptance:

```bash
mvn package
```

Uses YAML configuration without duplicate compilation or testing.

### Phase 6 — Bridge API

Deliver the native YAML extension API.

```text
bridge-api artifact
BridgeTargetAdapter
BridgeContext
YamlDocument
YamlSchema
ValidationResult
TargetManifest
BridgeRuntime
ServiceLoader discovery
Adapter versioning
```

Acceptance:

A target plugin can embed the API, declare a namespace, and consume its own YAML without `bridge-maven-plugin`.

### Phase 7 — Native Assembly adapter

Deliver the first native adapter.

```text
AssemblyBridgeAdapter
Assembly YAML schema
Assembly YAML validator
Assembly YAML mapper
Assembly namespace
Assembly manifest
Native execution path
```

Acceptance:

```yaml
assembly:
  goal: single
  phase: package
  target:
    descriptorRef:
      - jar-with-dependencies
```

Runs through the Assembly Plugin without `bridge-maven-plugin`.

### Phase 8 — Ecosystem readiness

Prepare the bridge for broader adoption.

```text
Adapter documentation
Plugin developer guide
Schema documentation
Compatibility policy
Error catalog
Integration tests
Maven version matrix
Plugin version matrix
```

Acceptance:

A third-party plugin developer can implement and publish a native YAML adapter.

## Version 1 scope

Support:

```text
Assembly Plugin
assembly:single
descriptorRef
descriptor
inlineDescriptor
YAML references
tag selection
debug
effective XML
generate
validate
```

Do not support in version 1:

- Compiler Plugin
- Docker plugins
- Full Assembly semantic validation
- Automatic conversion of external Assembly XML to inline YAML
- Complex list-merge strategies
- Plugin marketplace or registry
- Full manifest-driven plugin support
- Native bridge API

## Product promise

```text
Write target-plugin configuration in YAML.
Preview exactly what Maven will receive.
Select only what you need.
Run it through the normal Maven lifecycle.
Understand immediately whether a failure belongs to the bridge or the target plugin.
Use bridge-maven-plugin to bring YAML configuration to any Maven plugin.
Use bridge-api when a plugin wants native YAML support.
Both can coexist in the same Maven project.
```