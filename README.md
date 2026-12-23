# TinkPort

A standalone Forge addon for Minecraft 1.20.1 that ports Tinkers' Construct 2 (1.12.2) features into Tinkers' Construct 3, then adapts and tests them against the 1.20.1 API.

> Imma port 1.12 features into 1.20 for tinkers.

**Tinkers' Construct remains a required dependency.** This project is not a fork or replacement for Tinkers' Construct.

## Development baseline

- Minecraft: 1.20.1
- Forge: 47.4.0
- Java: 17
- Mantle: 1.20.1-1.11.132
- Tinkers' Construct: 1.20.1-3.12.1.231
- Build: Gradle 8.1.1 / ForgeGradle 6

Upstream source baselines and licensing notes are recorded in [UPSTREAM_BASELINES.md](UPSTREAM_BASELINES.md).

## Build

Install a Java 17 JDK and Gradle 8.1.1, then run:

```bash
gradle --no-daemon build
```

The built addon jar is written to `build/libs/`. GitHub Actions runs the same build on pushes and pull requests.

## Porting method

The 1.12.2 source is the behavioural and implementation reference. Porting is performed feature-by-feature:

1. Trace each feature through its original implementation, registrations, recipes, resources, and configuration.
2. Identify the equivalent 1.20.1 Tinkers' Construct systems and extension points.
3. Port the feature into this addon, retaining the original mechanic unless the new platform makes that impossible.
4. Resolve differences with Tinkers' Construct 3, Forge, Mantle, and other modifiers/materials.
5. Add regression coverage and verify the result in a Forge dev runtime.

We do not copy the old mod wholesale into the addon or ship a second Tinkers' Construct implementation. Existing Tinkers' Construct 3 registries, tool definitions, material stats, modifier entries, recipes, and workstations are the integration surface.

See [PORTING_MAP.md](PORTING_MAP.md) for the initial source-to-target map. It is a working audit, not a claim that the port is complete.

## Status

The repository is at the project/bootstrap and source-audit stage. No legacy feature should be considered ported until its implementation, compatibility behaviour, and build/runtime checks are committed and recorded.
