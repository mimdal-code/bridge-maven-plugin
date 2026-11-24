# Changelog

## 1.0.0-SNAPSHOT

### Added

- Generic YAML bridge files with plugin, goal, phase, enabled, tags, and target configuration.
- Native YAML bridge files with adapter-based translation.
- Reusable YAML references and imported fragments.
- YAML-to-Maven XML serialization with bridge serialization hints.
- Direct target Mojo invocation through `BuildPluginManager`.
- Phase and tag filtering.
- Execution policies.
- `bridge:run` lifecycle integration goal.
- `bridge:validate` bridge-file validation goal.
- `bridge:list` interactive and plain listing goal.
- `bridge:effective-xml` interactive and non-interactive XML generation goal.
- `bridge:generate` POM-to-YAML bridge-file generation goal.
- POM-to-YAML round-trip validation.
- Built-in plugin overlays for Compiler, Surefire, Jar, and Resources.
- `bridge:overlay` goal with goal validation and configuration merging.
- Interactive terminal UI with non-interactive fallback.
- Separate `bridge-adapters` distribution module.
- Compiler and Assembly native adapters.
- ServiceLoader-based adapter discovery.
- Integration tests for Assembly, native Compiler, and missing native adapter.
- GitHub Actions CI and release workflows.