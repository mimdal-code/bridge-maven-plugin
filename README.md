# bridge-maven-plugin

`bridge-maven-plugin` lets you configure and run Maven plugin goals from YAML files.

The plugin has two YAML styles:

- **Generic bridge files**: explicitly declare a Maven plugin and goal.
- **Native bridge files**: use a short namespace, such as `compiler` or `assembly`, and are translated by an adapter.

The bridge converts YAML configuration into Maven plugin XML configuration and invokes the target plugin goal. The target plugin remains responsible for validating and interpreting its own settings.

## Modules

| Module | Purpose |
|---|---|
| `bridge-api` | Shared bridge-file model, loaders, serialization, and invocation APIs |
| `bridge-adapters` | Native YAML adapters, distributed separately |
| `bridge-maven-plugin` | Maven plugin goals, interactive UI, overlays, and lifecycle integration |

## Goals

| Goal | Purpose | POM configuration |
|---|---|---|
| `bridge:run` | Runs enabled generic and native bridge files | Yes |
| `bridge:validate` | Validates bridge files | No |
| `bridge:list` | Lists bridge files interactively or in plain output | No |
| `bridge:effective-xml` | Shows or writes effective Maven XML configuration | No |
| `bridge:generate` | Generates a bridge file from an existing POM plugin | No |
| `bridge:overlay` | Applies built-in plugin overlays to the current POM model | Yes |

`bridge:run` is the lifecycle integration goal. It has no assumed default phase; bind it explicitly when lifecycle integration is needed.

`bridge:list`, `bridge:effective-xml`, and `bridge:generate` are developer tools. They are not intended for POM configuration.

## Generic bridge file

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

target:
  configuration:
    descriptorRef:
      - jar-with-dependencies
```

Run it directly:

```bash
mvn bridge:run -Dbridge.tags=distribution
```

## Native bridge file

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

The native `assembly` namespace is translated by `AssemblyAdapter` into the equivalent generic bridge representation.

## Adapters

Adapters are loaded through Java `ServiceLoader`.

To add an adapter, implement:

```java
public interface NativeAdapter {
    String namespace();
    boolean supports(String goal);
    Map<String, Object> adapt(Map<String, Object> nativeConfiguration);
}
```

Then register its implementation:

```text
META-INF/services/com.github.mimdal.bridge.adapter.NativeAdapter
```

The built-in `bridge-adapters` module includes:

| Namespace | Goal | Target plugin |
|---|---|---|
| `compiler` | `compile` | `maven-compiler-plugin` |
| `assembly` | `single` | `maven-assembly-plugin` |

## Interactive developer tools

When Maven runs in an interactive terminal, `bridge:list`, `bridge:effective-xml`, and `bridge:generate` use a clean, colorful terminal interface.

Interactive mode is disabled automatically when Maven runs in batch mode, for example in CI:

```bash
mvn -B bridge:list
```

You can also force non-interactive behavior:

```bash
mvn bridge:list -Dbridge.interactive=false
```

## Effective XML

Show generated XML:

```bash
mvn bridge:effective-xml \
  -Dbridge.file=src/main/bridge/assembly.yaml
```

Write generated XML:

```bash
mvn bridge:effective-xml \
  -Dbridge.file=src/main/bridge/assembly.yaml \
  -Dbridge.output=target/effective-assembly.xml
```

## Generate bridge files

Generate a bridge file from an existing POM plugin:

```bash
mvn bridge:generate \
  -Dbridge.plugin=org.apache.maven.plugins:maven-compiler-plugin
```

Interactive mode lets you select a plugin, choose the output path, preview YAML, and confirm writing.

Generation performs a round-trip validation: the generated YAML is converted back to Maven XML and compared with the original POM configuration.

## Built-in overlays

`bridge:overlay` applies a YAML configuration to an existing Maven plugin execution.

Currently supported plugins:

| Plugin | Goal |
|---|---|
| `maven-compiler-plugin` | `compile` |
| `maven-surefire-plugin` | `test` |
| `maven-jar-plugin` | `jar` |
| `maven-resources-plugin` | `resources` |

Example:

```yaml
plugin:
  groupId: org.apache.maven.plugins
  artifactId: maven-compiler-plugin
  version: 3.13.0
  enabled: true
  goal: compile
  phase: compile

target:
  configuration:
    release: 21
```

Apply it:

```bash
mvn bridge:overlay
```

The overlay validates that the configured goal matches the supported built-in goal. It merges YAML configuration into the matching plugin execution, preserving unrelated existing configuration.

## Project layout

```text
bridge-parent/
├── bridge-api/
├── bridge-adapters/
└── bridge-maven-plugin/
    └── src/
        ├── main/
        │   ├── java/
        │   └── resources/
        └── test/
            ├── java/
            └── it/
                └── projects/
```

## Build

```bash
mvn clean verify
```

Run only unit tests:

```bash
mvn test
```

Run integration tests:

```bash
mvn verify
```