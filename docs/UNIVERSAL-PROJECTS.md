# Universal AETHERIUM project manifest

All first-party AETHERIUM repositories should publish an `aetherium-project.yml` manifest at the repository root. This is descriptive metadata, not executable instructions.

## Identity
- `schemaVersion`: manifest schema version.
- `id`: globally unique lowercase ID using the `aetherium-` prefix.
- `name`: human-readable project name.
- `type`: `paper-plugin`, `fabric-mod`, `resource-pack`, or `tool`.
- `version`: this project's independent SemVer version.

## Compatibility and dependencies
- `minecraft`: supported Minecraft version.
- `java`: supported Java range when applicable.
- `platforms`: runtime identifiers supported by the artifact.
- `coreApi`: Core API version range; mark optional only if the project safely works without Core.
- `dependencies`: AETHERIUM project IDs and compatible version ranges. Avoid circular dependencies.

## Capabilities and resources
- `capabilities`: stable feature identifiers. Runtime consumers must still check whether a capability is currently active.
- `resources`: data-only resource pack IDs and version ranges. Resource packs are never executable modules.

## Example

```yaml
schemaVersion: 1
id: aetherium-worlds
name: AETHERIUM-WORLDS
type: paper-plugin
version: 0.9.0
minecraft: "1.21.4"
java: ">=21"
platforms: [paper]
coreApi:
  range: ">=0.2.0 <1.0.0"
  optional: false
dependencies: []
capabilities: [worlds, world-themes, world-spawns]
resources:
  - id: aetherium-worlds-resource-pack
    version: ">=0.4.2"
```

The JSON Schema at `schemas/aetherium-project.schema.json` is authoritative. CI must validate manifests before a future registry or updater consumes them. A manifest never authorizes arbitrary JAR loading or code execution.
