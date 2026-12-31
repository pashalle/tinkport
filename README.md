# TinkPort

A standalone Forge addon for Minecraft 1.20.1 that ports Tinkers' Construct 2 (1.12.2) features into Tinkers' Construct 3, then adapts and tests them against the 1.20.1 API.

> Imma port 1.12 features into 1.20 for tinkers.

**Tinkers' Construct remains a required dependency.** This project is not a fork or replacement for Tinkers' Construct.



> **Full source coverage:** the exhaustive 1.12 file-level inventory is maintained in [PORT_INVENTORY_1_12.md](PORT_INVENTORY_1_12.md). It covers all 643 Java files and 2,270 resource/asset files from the pinned legacy source tree. This document is the coverage checklist; similarly named TCon 3 features are not considered parity until their behavior is compared with the 1.12 implementation.

## ## Development baseline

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

See [PORTING_MAP.md](PORTING_MAP.md) for the initial source-to-target map and [LEGACY_FEATURE_AUDIT.md](LEGACY_FEATURE_AUDIT.md) for the feature audit and known parity gaps.

## Implemented features

**Legacy Freezing:** restores the TCon 2 Ice trait's 30-tick Slowness progression on player melee, monster melee, and projectile hits. Each application advances an existing Slowness amplifier up to Slowness V. The ranged path uses the TCon 3 projectile-hit hook; runtime parity remains pending.

**Legacy fletching stats:** restores Feather and Leaves durability multipliers and the TCon 2 speed-dependent projectile spread. The spread is applied in the projectile-shot hook rather than mapped onto TCon 3's differently defined accuracy stat. Blue/orange/purple slime-leaf fletching stats are restored through TCon 3's Sky Slime, Ichor, and Ender Slime materials, respectively (legacy accuracy 0.8 and durability multiplier 1.25). Their native material traits are retained. TinkPort now restores three separate legacy-colour leaf and sapling blocks, decay-only slime-ball drops, leaf-to-sapling drops, and 1:1 material recipes. The 1.20.1 registry uses three block IDs instead of the old metadata block; the saplings can be crafted from the corresponding TCon slimeballs and grown on TCon slime soil; natural legacy-island tree placement remains to be restored.

**Legacy Arrow material stats:** restores all 27 legacy head attack values plus the Arrow's fixed 2 damage, and restores the ten-durability-per-shot quiver calculation for Wood, Bone, Blaze, Reed (Bamboo), Ice, and End Rod shafts. Head durability, Feather/Leaves/slime-leaf durability, shaft multiplier, and bonus ammo are combined in the original order. Both the four-part legacy Longbow and restored three-part Shortbow keep a per-stack shot counter and consume an arrow item only when its capacity is exhausted; recovered projectiles are reset to fresh arrows. Runtime verification is pending.

**Legacy Longbow material stats:** restores TCon 2's two-limb average for draw speed, range, and bonus damage, plus the four-part durability formula using two limbs, a large plate, and a bowstring. The adapter maps 27 legacy materials to TCon 3's Longbow parts, translates the old draw time, launch speed, accuracy, damage, and durability calculations, and restores the integer-quantized draw-progress velocity and charge-scaled base damage. Runtime verification is pending.

**Webbed:** restores the TCon 2 cobweb modifier. It applies Slowness II for 20 ticks per level on melee and projectile hits, supports three levels, and consumes one upgrade slot per level. Each application uses one cobweb. Its hook implementation avoids TCon 3's fully-charged restriction on the generic weapon-effect module.

**Shulking (Legacy):** restores the old offensive Shulker effect under a separate modifier ID, because TCon 3's existing `shulking` is a defensive armor modifier. Each popped chorus fruit advances the legacy modifier; 50 fruit complete its single level and consume one upgrade slot. Hits apply Levitation I for `progress / 2 + 10` ticks, reaching 35 ticks at full progress.

**Mending Moss:** ports the legacy Moss item, its enchanting-power conversion into Mending Moss (10 experience levels), XP storage on tools, and gradual repair while held. Capacity scales from 100 to 900 stored XP over three levels; each consumed XP repairs 3–5 durability. Each level consumes one upgrade slot and one Mending Moss item. The current 1.20.1 XP-pickup workaround replaces partially consumed orbs, so that behavior still needs in-game verification.

**Beheading compatibility:** TCon 3 already supplies ordinary beheading through its `severing` modifier and player-head recipe. TinkPort restores the TCon 2 `keepInventory` exception, which adds the killer's player-head drop even when vanilla suppresses normal death loot.

**Fortify:** restores the material-specific harvest-tier modifier. TCon 3 no longer has the old Sharpening Kit, so the recipe accepts a material-bearing Repair Kit whose material has head stats, plus flint. The selected material is stored on the tool and contributes its harvest tier through TCon 3's stat hook. TCon 3 merges harvest tiers by maximum, so Fortify raises tier but does not downgrade a higher existing tier.

**Embossment / extra material traits:** an initial port is available through the Tinker Station. It uses a loose Tinkers' tool part, earth/sky/ichor slime crystals (the closest TCon 3 equivalents to the old green/blue/magma crystals), and a gold block. The selected part material and stat type are stored on the tool, and the wrapper modifier rebuilds that material's traits.

GitHub Actions compiled and packaged embossment (run [51306860326](https://github.com/pashalle/tinkport/actions/runs/51306860326)), Webbed (run [51308500465](https://github.com/pashalle/tinkport/actions/runs/51308500465)), Mending Moss (latest feature-complete bootstrap run [51310697904](https://github.com/pashalle/tinkport/actions/runs/51310697904)), Fortify (run [51312673244](https://github.com/pashalle/tinkport/actions/runs/51312673244)), the Beheading `keepInventory` compatibility adapter (run [51313801355](https://github.com/pashalle/tinkport/actions/runs/51313801355)), and Legacy Shulking (run [51315473405](https://github.com/pashalle/tinkport/actions/runs/51315473405)). These are compile/package checks only: in-game runtime behaviour, JEI display, multi-stat legacy components, XP-orb edge cases, repair timing, Fortify tier parity, and full old-style modifier/enchantment compatibility have not yet been verified. The source audit corrected Webbed and Mending Moss to consume one upgrade slot per level, matching their original `ModifierTrait` aspects. Compatibility tag conventions are documented in [COMPATIBILITY.md](COMPATIBILITY.md).

## Project status

This is an incremental port. The remaining legacy feature areas are tracked in [LEGACY_FEATURE_AUDIT.md](LEGACY_FEATURE_AUDIT.md); no feature is considered complete merely because it compiles.

**Legacy Shortbow:** restores the 1.12 three-part bow as a separate TinkPort tool using two bow limbs and one bowstring. It maps the old two-limb draw/range/bonus averages, 12-tick draw, 3.0 launch speed, 1.0 inaccuracy, 0.8 damage multiplier, and average-head durability. Its half-speed draw movement and legacy quiver capacity are included. TCon 3's Crossbow remains a separate native tool. Source mapping is committed; build and runtime verification remain pending.

**Natural slime-island trees:** the old Blue/Green island families receive Purple trees, and the old Purple island family receives Blue trees. TinkPort restores the corresponding Sky/Earth/Ender-island placements with soil-filtered placed features; Orange/Magma island placement uses a downward Nether scan for the first TCon slime-soil surface, avoiding the Nether roof.
