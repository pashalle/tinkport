# Upstream Baselines

## Tinkers' Construct 2 (source reference)

- Repository: https://github.com/SlimeKnights/TinkersConstruct
- Branch: `1.12`
- Branch head inspected: `c01173c0408352c50a2e8c5017552323ce42f5b4`
- Behavioural target: Tinkers' Construct 2 for Minecraft 1.12.2
- Source layout: `src/main/java/slimeknights/tconstruct` and `resources/`

The 1.12 branch README states that code, text, textures, and binaries are licensed under the MIT License. Preserve upstream copyright and license notices when porting or adapting source. The project must not imply that upstream authors endorse this addon.

## Tinkers' Construct 3 (integration target)

- Repository: https://github.com/SlimeKnights/TinkersConstruct
- Branch: `1.20.1`
- Branch head inspected: `3975c82d58b343fbc87e53919b211fb04ae42751`
- Minecraft: 1.20.1
- Upstream Gradle properties inspected: Forge 47.4.0, Mantle 1.11.132, Java 17
- Published Tinkers' Construct build selected for the initial compile/runtime baseline: 3.12.1.231
- CurseMaven coordinate: `curse.maven:tinkers-construct-74072:8944121`

The source branch may advance. Do not silently change the dependency pin or the inspected source commit: update this file and the compatibility audit deliberately when changing baselines.

## Initial integration API mapping

| TCon 2 (1.12) | TCon 3 (1.20.1) |
|---|---|
| `library.materials.Material` | `library.materials.definition.IMaterial`, `MaterialRegistry`, material data |
| `library.tinkering.PartMaterialType` | `MaterialStatsId`, `IToolPart`, tool definition data |
| `library.tools.IToolPart` | `library.tools.part.IToolPart` |
| `library.modifiers.IToolMod` / `ModifierNBT` | `Modifier`, `ModifierEntry`, `ModifierManager`, `ModifierNBT` |
| `library.utils.ToolBuilder` | `ToolStack`, recipe/interaction APIs, modifier hooks |
| trait list on a material | `MaterialRegistry.getTraits(MaterialId, MaterialStatsId)` |
| `ToolCore` / tool NBT | `IModifiable`, `ToolDefinition`, `ToolStack` |

The API mapping is conceptual. Each port must verify exact semantics, registration timing, stack mutation, modifier merging, and client/server behaviour before implementation.

## Licensing

The TCon 2 branch README expressly identifies MIT as the license for code, text, textures, and binaries. Ported upstream portions must retain applicable attribution and MIT license terms. New TinkPort code is distributed under the repository's MIT license; see [LICENSE](LICENSE) and [NOTICE](NOTICE).
