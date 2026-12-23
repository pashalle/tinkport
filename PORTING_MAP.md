# Porting Map

This document records the first source audit and is expanded as source files and behaviour are traced. A row is not complete merely because a similarly named TCon 3 class exists.

## First concrete feature trace: embossment / extra material traits

The original 1.12 implementation is not a generic direct "add a trait to NBT" operation. Its central pieces include:

- `tools/modifiers/ModExtraTrait.java`: wraps the traits contributed by a material into a generated extra-trait modifier, defines compatibility checks, recipe matching, and the one-extra-trait restriction.
- `tools/modifiers/ModExtraTraitDisplay.java`: client display support for embossment recipes.
- `library/tinkering/PartMaterialType.java`: decides whether a tool part/material pair is valid and determines which material stat traits apply.
- `library/utils/ToolBuilder.java`: routes modifier application through each modifier's matching and validation logic.
- `tools/common/inventory/ContainerToolStation.java`: invokes the tool modification path in the Tinkers' Station / Forge.
- `tools/TinkerModifiers.java`, `tools/TinkerMaterials.java`, and the tool/part registries: create the per-material extra-trait modifiers and connect them to tools and parts.

The initial TCon 3 integration candidates are:

- `IToolPart#getMaterial` and `IToolPart#getStatType`
- `MaterialRegistry.getInstance().getTraits(materialId, statsId)`
- `ModifierEntry` and the dynamic modifier registration/data systems
- `ToolStack`, `ModifierNBT`, and TCon's modifier compatibility/slot rules
- TCon's modifier recipes and existing workstations

**Important semantic constraint:** simply calling `ToolStack.addModifier` for each material trait is not automatically equivalent to the old implementation. In 1.12, the traits are grouped into a generated extra-trait modifier with explicit compatibility and duplicate-embossment checks. The 1.20.1 port must preserve or intentionally replace those semantics, rather than accidentally turning embossment into unrestricted modifier-level stacking.

## Source areas to audit

| TCon 2 source area | Porting work |
|---|---|
| `library/materials`, `library/tinkering` | Material definitions, stats, material traits, part/stat compatibility |
| `library/modifiers`, `library/traits` | Modifier model, trait hooks, limits, compatibility, modifier NBT |
| `library/tools` | Tool definitions, tool parts, tool construction, durability, repair, replacement |
| `tools/modifiers`, `tools/traits` | Built-in modifiers and material traits; distinguish removed, changed, and retained features |
| `tools/common/inventory`, `tools/common/tileentity` | Tool Station/Forge operations and workstation behaviour |
| `tools`, `harvest`, ranged tool packages | Tool types, part requirements, attacks, harvest behaviour |
| `smeltery`, `world`, `gadgets`, `shared` | Blocks, fluids, world generation, gadgets, supporting content |
| `resources/assets`, `resources/data` | Models, textures, language, recipes, loot, tags, book data, configs |

## Port status rules

- **Not audited:** behaviour and dependencies have not yet been traced.
- **Audited:** original behaviour and target integration points are documented.
- **Ported:** implementation exists in TinkPort.
- **Build-verified:** compiles against the pinned baseline.
- **Runtime-verified:** tested in a Forge client/server runtime.
- **Compatibility-verified:** tested against relevant TCon features and addons.

The project should not mark a feature complete until its applicable status and test evidence are recorded.
