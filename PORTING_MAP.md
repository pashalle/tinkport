# Porting Map

This document records the source-to-target mappings established so far. The broader package and feature audit is maintained in [LEGACY_FEATURE_AUDIT.md](LEGACY_FEATURE_AUDIT.md). A row is not complete merely because a similarly named TCon 3 class exists.

## First concrete feature: embossment / extra material traits

The original 1.12 implementation is not a generic direct "add a trait to NBT" operation. Its central pieces include:

- `tools/modifiers/ModExtraTrait.java`: wraps the traits contributed by a material into a generated extra-trait modifier, defines compatibility checks, recipe matching, and the one-extra-trait restriction.
- `tools/modifiers/ModExtraTraitDisplay.java`: client display support for embossment recipes.
- `library/tinkering/PartMaterialType.java`: decides whether a tool part/material pair is valid and determines which material stat traits apply.
- `library/utils/ToolBuilder.java`: routes modifier application through each modifier's matching and validation logic.
- `tools/common/inventory/ContainerToolStation.java`: invokes the tool modification path in the Tinkers' Station / Forge.
- `tools/TinkerModifiers.java`, `tools/TinkerMaterials.java`, and the tool/part registries: create the per-material extra-trait modifiers and connect them to tools and parts.

The TCon 3 implementation now uses:

- `IToolPart#getMaterial` and `IToolPart#getStatType` to identify the selected part's material/stat pairing.
- `MaterialRegistry.getInstance().getTraits(materialId, statsId)` to retrieve the material traits.
- `ModifierTraitHook` to rebuild the extra traits from persistent data.
- `ValidateModifierHook` to enforce the one-embossment limit and compatibility data.
- `ToolStack` and `ToolDataNBT` to store the selected material/stat data and copy the modified tool.
- A custom `ITinkerStationRecipe` and Mantle simple recipe serializer to preserve the old workstation interaction.

**Important semantic constraint:** TCon 2's `ToolBuilder.addTrait` did not raise the level of an existing trait. TinkPort checks the rebuilt modifier list before adding a trait, rather than relying on TCon 3's default level-merging behaviour.

### Embossment status

<badge>Build-verified</badge> Code is committed and GitHub Actions compiled and packaged it successfully at commit `49243a94b7693dad091f4b89d09bed7abe66467d` (workflow run [51306860326](https://github.com/pashalle/tinkport/actions/runs/51306860326)). Runtime, JEI display, multi-stat legacy part cases, and complete old-style compatibility parity are still pending. See [COMPATIBILITY.md](COMPATIBILITY.md) and [LEGACY_FEATURE_AUDIT.md](LEGACY_FEATURE_AUDIT.md).

## Second concrete feature: Webbed

The original source is `tools/modifiers/ModWebbed.java`, registered in `tools/TinkerModifiers.java`. It applies Slowness II for 20 ticks per modifier level, up to level 3. Each application consumes one modifier slot.

TinkPort ports it through `WebbedModifier`:

- `MeleeHitModifierHook` handles player melee hits.
- `MonsterMeleeHitModifierHook.RedirectAfter` handles monster attacks without introducing the modern fully-charged condition used by TCon 3's generic mob-effect module.
- `ProjectileHitModifierHook` handles projectile hits.
- Its recipe consumes one cobweb per application, caps at three levels, and allocates one upgrade slot per application.

Build/package verification passed for commit `2be7df5c41d11d28d5950c1f48db6ece3c312df3` (workflow run [51308500465](https://github.com/pashalle/tinkport/actions/runs/51308500465)). In-game behaviour remains unverified.

## Third concrete feature: Mending Moss

The original implementation is `tools/modifiers/ModMendingMoss.java`; the conversion is in `tools/ToolEvents.java`; items are registered in `shared/TinkerCommons.java`.

- Maximum level 3; each application consumes one upgrade slot because its original `ModifierTrait` uses `freeModifier`.
- XP storage capacity: 100 / 300 / 900 at levels 1 / 2 / 3.
- XP pickup stores from main hand, then offhand.
- While held in a player hotbar/offhand (or a non-player's hand), each 150-tick delay consumes 1 stored XP if damaged and unbroken.
- Each XP repairs (2 + level) durability.
- Right-clicking a block with enchanting power bonus `>= 1` while holding Moss converts one Moss to Mending Moss for 10 player levels.
- Legacy Moss is crafted from a 3×3 set of `blockMossy` ingredients.

TinkPort uses persistent `ToolStack` data, Forge XP pickup and living tick events, a block interaction event, and TCon 3's `ToolDamageUtil.repair`. The Moss recipe uses an extensible `tinkport:mossy_blocks` item tag initially containing mossy cobblestone and mossy stone bricks.

The Forge 1.20.1 pickup event does not permit changing an XP orb's value in place. Partial absorption is handled by canceling/discarding the original orb and spawning a replacement with the remaining value. This needs in-game verification for collisions, merging, and XP conservation.

Build/package verification passed for commit `a9cd57dcf218b8ab2ea597ab8dfd89c8074228ab` (workflow run [51310165625](https://github.com/pashalle/tinkport/actions/runs/51310165625)). Runtime and save/reload behaviour are pending.

## Fourth concrete feature: Fortify

The original is `tools/modifiers/ModFortify.java`; its material-bearing input is `tools/common/item/SharpeningKit.java`. Each valid material with head stats received its own Fortify modifier variant. The Tinker Station recipe required that material's Sharpening Kit plus flint, and applying another variant removed the previous Fortify variant. The modifier copied that material's harvest level to the tool.

TinkPort uses the material-bearing TCon 3 Repair Kit as the replacement input, but accepts it only when its material has `HeadMaterialStats`. A single `FortifyModifier` stores the selected material ID and contributes its head tier through `ToolStatsModifierHook`. Reapplying updates the stored material instead of adding a duplicate modifier.

TCon 3's `ToolTierStat` merges by maximum, so this port can raise harvest tier but cannot reduce a higher tier already present on the tool. That is a target-API semantic difference from the old direct overwrite.

Build/package verification passed for commit `fc27cf41b1041a36acb207d451ab77d51106b358` (workflow run [51312673244](https://github.com/pashalle/tinkport/actions/runs/51312673244)). Runtime testing remains pending.

## Fifth concrete feature: Beheading / Severing compatibility

The original 1.12 class is `tools/modifiers/ModBeheading.java`. It used the attacking tool or Tinkers projectile, rolled a 10%-per-level chance, avoided duplicate head drops for non-player entities, and explicitly handled player deaths under `keepInventory`.

TCon 3 already has a data-driven `severing` modifier, entity-specific severing recipes, and a `PlayerBeheadingRecipe` that preserves the player's skin profile. TinkPort reuses those systems rather than duplicating the ordinary head-drop modifier.

The missing 1.12 behavior is the player `keepInventory` special case. TinkPort adds a `LivingDeathEvent` adapter that runs only when that gamerule is enabled, reads the attacker's native TCon 3 severing level, obtains the existing player-head recipe output, and applies the old 10%-per-level chance. It prefers a Tinkers projectile's display tool before falling back to the attacker's main hand.

Build/package verification passed for commit `82afda58669afdb5d638544a9e6ff71636ae592e` (workflow run [51313801355](https://github.com/pashalle/tinkport/actions/runs/51313801355)). Runtime ordering and modded projectile cases remain pending.

## Sixth concrete feature: Shulking (offensive legacy)

The original `tools/modifiers/ModShulking.java` is a single-level modifier built from 50 popped chorus fruit. The old recipe is registered in `tools/TinkerModifiers.java`. Its current progress controls the duration: `current / 2 + 10` ticks of Levitation I. Completing the 50-item level consumes one modifier slot.

TCon 3's existing `tconstruct:shulking` is a defense-slot armor modifier for crouching protection, not the old Levitation effect. TinkPort keeps both behaviors distinct by registering the port as `tinkport:legacy_shulking`.

The new recipe uses the TCon 3 incremental modifier serializer, one popped chorus fruit per progress, a maximum of one level, and one upgrade slot. The hit hook reads the incremental amount with a fallback of 50 for a completed level, reproducing the old duration formula. Player melee, monster melee, and projectile hits are covered by TCon 3 hooks.

The first CI result for this implementation is pending; runtime verification has not been performed.

## Modifier-slot semantics correction

The old name `ModifierAspect.freeModifier` is misleading: its `FreeModifierAspect` requires at least one available free modifier slot, subtracts that slot, and increments used modifier count. Consequently, `ModWebbed` and `ModMendingMoss` each consume one slot per applied level. Their TinkPort recipes now explicitly allocate `upgrades: 1`. This does **not** apply to Fortify or Embossment, whose old aspects did not consume a modifier slot.

## Seventh concrete feature: Ardite and Sponge materials

The 1.12 TinkerMaterials registry provides both materials with a head, handle, and extra/binding stat. TCon 3 no longer defines either material ID, so TinkPort adds them under its own namespace instead of overwriting modern materials.

- Ardite: head 990 durability, 3.50 mining speed, 3.60 attack, Cobalt-era harvest tier; handle 1.40 multiplier and -200 flat durability; extra durability 450. Stonebound applies to the head; Petramor is the default trait.
- Sponge: head 1050 durability, 3.02 mining speed, no attack bonus, Stone harvest tier; handle 1.20 multiplier and +250 flat durability; extra durability 250. Squeaky is the default trait.

The 1.12 standard tool durability is 1816 for Ardite and 1810 for Sponge. TCon 3 stat boosts are accumulated before handle percentage modifiers, so TinkPort stores the legacy flat handle change divided by the handle multiplier and adds the extra-part durability through the binding trait, with a small truncation margin. TinkPort adds namespaced material definitions, stats, trait resources, sprite palettes, language entries, and material recipes. Ardite currently relies on the forge:ingots/ardite tag; ore generation, smeltery fluid, and the complete processing chain are not yet restored. In-game material loading, recipe usability, and parity for non-standard part layouts remain unverified. The current project build is blocked by unrelated pre-existing compile errors recorded in LEGACY_FEATURE_AUDIT.md.

## Eighth concrete feature: legacy melee stats for mapped materials

TCon 3 still defines several 1.12 materials but no longer gives them melee tool-part stats. TinkPort now contributes the missing head, handle, and binding stats for `tconstruct:obsidian`, `prismarine`, `magma`, `earthslime`, `skyslime`, and `blazewood`, without replacing their existing armor, slime, shell, arrow, or other native stats. It also adds the corresponding material sprite support and dynamic durability traits. Obsidian's craftable flag is restored, and the existing TCon 3 material recipes are reused.

| TCon 3 material | Old head durability / mining speed / attack | Old handle multiplier / flat | Extra durability | Total durability |
|---|---:|---:|---:|---:|
| Obsidian | 139 / 7.07 / 4.20 | 0.90 / -100 | 90 | 106 |
| Prismarine | 430 / 5.50 / 6.20 | 0.60 / -150 | 100 | 168 |
| Magma | 600 / 2.10 / 7.00 | 0.85 / -200 | 150 | 438 |
| Earthslime | 1000 / 4.24 / 1.80 | 0.70 / 0 | 350 | 945 |
| Skyslime | 780 / 4.03 / 1.80 | 1.30 / -50 | 200 | 1224 |
| Blazewood | 550 / 6.00 / 5.50 | 1.00 / -200 | 150 | 500 |

Harvest tiers are translated from the old levels to equivalent modern tiers. TCon 3 applies the handle percentage to all accumulated stat additions, then `StatsNBT.getInt` truncates the float result. TinkPort therefore encodes the old flat handle bonus divided by its multiplier, adds the raw extra-part amount to the binding trait, and includes a small positive precision margin; Magma also needs the old half-point rounding correction. Final integer durability matches the 1.12 result for standard parts: 106 / 168 / 438 / 945 / 1224 / 500. Non-standard part layouts remain to be checked.

**Remaining gaps:** the old shared metadata slime-leaves block, exact sapling/fruit drops, Orange magma-tree growth, and remaining ore/fluid/worldgen pipelines are outstanding. The Blue and Purple legacy fletching inputs now accept Sky and Ender slime leaves at one item per material unit; Orange uses TCon 3's normal Ichor crystal material recipe because its deprecated Ichor foliage has no natural worldgen. TCon 3's three-part Crossbow remains native and is not treated as the Shortbow. Longbow/Shortbow stats, all 27 legacy Arrow head damage values, Feather/Leaves/slime-leaf fletching spread/durability, and the six standard arrow-shaft capacity mappings now have source-level adapters. These resources have not been runtime-tested; current CI still fails on pre-existing Java compilation errors listed in LEGACY_FEATURE_AUDIT.md.

## Ninth concrete feature: Green and Blue Slimey

The legacy Green and Blue Slimey traits each have a 0.33% chance to spawn a size-1 slime on an effective block break or after a confirmed kill. Green spawns the vanilla slime. Blue has its own registered entity, uses TCon 3's sky-slime particles, and drops the modern sky slime ball using the old 0–2 plus Looting count behavior.

The modifiers are assigned to Earthslime and Skyslime respectively. Their traits are repeated in the handle and binding per-stat lists because TCon 3 stat-specific lists replace the material default list. Block-break spawning uses `BlockBreakModifierHook`; kill spawning uses `LivingDeathEvent` after death, so the roll is not made before damage is applied. Projectile kill attribution and mixed main/offhand cases remain runtime verification items.

The blue entity has a client `SlimeRenderer` registration and its loot table is supplied by TinkPort. The code and datapack resources are committed but not yet runtime-tested.
## Tenth concrete feature: legacy slime-leaf fletching

The 1.12 source registers Blue, Orange, and Purple slime-leaf fletching with the same `FletchingMaterialStats(0.8f, 1.25f)`. TinkPort maps those colours to TCon 3's existing fletching-capable materials:

| 1.12 fletching material | TCon 3 material | Legacy accuracy | Durability multiplier |
|---|---|---:|---:|
| Blue slime leaf | `tconstruct:skyslime` | 0.8 | 1.25 |
| Orange slime leaf | `tconstruct:ichor` | 0.8 | 1.25 |
| Purple slime leaf | `tconstruct:enderslime` | 0.8 | 1.25 |

One shared `LegacyFletchingModifier` restores the legacy speed-dependent spread and durability multiplier. The Arrow capacity adapter recognizes all three modern material IDs and folds the 1.25 multiplier into the original head → fletching → shaft → bonus-ammo calculation exactly once. The material trait overlays retain the target version's native ammo and slime traits while adding the legacy behavior.

This restores the fletching statistics using materials that already support TCon 3's fletching part; it does not recreate the old blue/orange/purple slime-leaf blocks, their drops, or their world content. Build verification is still blocked by the existing unrelated Java/API errors, and runtime behavior is pending.

## Eleventh concrete feature: legacy Shortbow

The pinned 1.12 `ShortBow` is a three-part ranged tool: two bow limbs followed by one bowstring. Its source averages the two limbs' draw speed, range, bonus damage, and head durability; reads the bowstring durability multiplier; and uses a 12-tick draw, 3.0 base launch speed, 1.0 base inaccuracy, zero base projectile damage, and a 0.8 damage multiplier. It reports `damagePotential() = 0.7`, uses attack speed 1.5, and repairs through either limb (part indices 0 and 1). While drawing, its client movement input is multiplied by 2.5 to offset vanilla's 0.2 bow slowdown, resulting in half-speed movement.

TinkPort registers an independent `tinkport:shortbow` using TCon 3's `ModifiableBowItem`, not the three-part TCon 3 Crossbow. Its tool definition uses two `bow_limb` parts and one `bowstring`; the building recipe, station layout, ranged-bow tag, model, and three pulling-stage models are included. TCon 3's part-stat repair discovery makes the two repairable limb parts valid repair materials while the statless bowstring is excluded.

The stat adapter maps the two-limb legacy averages and average-head durability. The projectile adapter reproduces the old `ItemBow.getArrowVelocity((int)(progress * 20)) * progress * baseSpeed * range` curve, including its twentieth-step truncation. It also restores Longbow's charge-scaled 2.5 base damage and Shortbow's negative bonus-damage cases that TCon 3's non-negative projectile stat cannot represent. Legacy fletching spread uses the expected old launch speed before the final velocity correction. TCon 3's 0.1 minimum-power rejection is bypassed only for releases of at least five ticks; the projectile is then scaled back to the 1.12 result. Shortbow draw movement restores the source's half-speed behavior.

The old `damagePotential() = 0.7` helper has no direct TCon 3 tool-stat equivalent and is recorded for later tooltip/metadata parity review; it is not substituted for combat damage. Model loading, five-tick release behavior, movement, ammo, durability, repair, and combat parity still require runtime testing. TCon 3's Crossbow remains unchanged and native.

## Twelfth concrete feature: slime-leaf material acquisition

The 1.12 source assigns each Blue, Orange, and Purple slime-leaf fletching material a value of one shard. The modern material mappings are Blue → `tconstruct:skyslime`, Orange → `tconstruct:ichor`, and Purple → `tconstruct:enderslime`. The old metadata leaves block is now represented by three registry blocks with matching saplings because 1.20.1 uses distinct block IDs rather than the old sub-block metadata.

Two alternative material recipes now preserve the original one-item/one-value cost using obtainable TCon 3 tree foliage:

| Legacy colour | TCon 3 ingredient | Result |
|---|---|---|
| Blue | `tconstruct:sky_slime_leaves` | `tconstruct:skyslime` |
| Purple | `tconstruct:ender_slime_leaves` | `tconstruct:enderslime` |

The Blue, Orange, and Purple leaf items now each have matching 1:1 material recipes. Leaves use the modern Sky, Ichor, and Ender colour palettes, but preserve the old decay-only slime-ball drops and four-percent base sapling drop chance. Saplings grow a 5–8 block non-vined TCon slime tree on TCon slime soil. Survival recipes craft each sapling from an Oak Sapling and its matching Sky/Ichor/Ender slimeball. These are compatibility bootstrap recipes, not original 1.12 recipes. The configured tree features are used by planted saplings only. The broad TCon `islands/*` biome tags denote candidate biomes rather than island-only locations, so they are not used for natural tree placement; the old island distribution remains unported. The modern Bloodshroom log substitutes for the removed Magma congealed-slime trunk; the original Orange tree material is not recreated exactly.

The old shared metadata block is represented by three modern block IDs with matching saplings. Sapling growth and colour-specific decay drops are implemented; survival bootstrap recipes provide the first saplings. The crossed Blue/Green/Purple natural island distribution is now restored for Sky/Earth/Ender island candidates with a slime-soil filter. Orange/Blood natural placement still needs Nether-specific height handling; Green/Magma congealed-slime trunk blocks are not exact modern equivalents.

## Thirteenth concrete feature: natural crossed-colour island trees

The 1.12 generator makes three tree attempts per island and deliberately crosses tree colours: Blue and Green slime-island families receive Purple trees; Purple slime islands receive Blue trees. This is not a same-colour assignment.

The 1.20.1 mapping is:
- Sky and Earth slime-island biome candidates → Purple tree.
- Ender slime-island biome candidates → Blue tree.
- Blood/Magma islands → Orange tree (Nether-height scan to the first slime-soil surface).

The Sky/Earth/Ender placed features use `WORLD_SURFACE_WG` to find a candidate surface and then require `tconstruct:slimy_soil` immediately below the origin through a block-predicate filter. The tag-based biome modifier therefore does not plant trees across ordinary Overworld/End biomes: a candidate is rejected unless its surface is actual TCon slime soil. A rarity filter of 2 gives approximately one attempt per two eligible chunks; exact per-island density differs from the old three-attempt generator and needs world testing.

The Nether/Blood case uses a separate `environment_scan`: it starts at absolute Y=127, scans down through any roof blocks, and stops at the first position whose block below is tagged `tconstruct:slimy_soil`. This avoids treating the Nether roof as the tree surface. Orange saplings remain plantable on TCon slime soil.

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
- **Implemented:** code exists in TinkPort.
- **Build-verified:** compiles and packages against the pinned baseline.
- **Runtime-verified:** tested in a Forge client/server runtime.
- **Compatibility-verified:** tested against relevant TCon features and addons.

The project should not mark a feature complete until its applicable status and test evidence are recorded.


> **Full source coverage:** the exhaustive 1.12 file-level inventory is maintained in [PORT_INVENTORY_1_12.md](PORT_INVENTORY_1_12.md). It covers all 643 Java files and 2,270 resource/asset files from the pinned legacy source tree. This document is the coverage checklist; similarly named TCon 3 features are not considered parity until their behavior is compared with the 1.12 implementation.
