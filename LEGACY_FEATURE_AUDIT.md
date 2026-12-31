# Tinkers' Construct 2 → Tinkers' Construct 3 Port Audit

## Source pins

- TCon 2: `SlimeKnights/TinkersConstruct`, branch `1.12`, commit `c01173c0408352c50a2e8c5017552323ce42f5b4`.
- TCon 3: `SlimeKnights/TinkersConstruct`, branch `1.20.1`, commit `3975c82d58b343fbc87e53919b211fb04ae42751`.

The audit compares the actual source trees, not only public wiki feature lists. The 1.12 branch contains 643 Java source files; the pinned 1.20.1 branch contains 1,938. A simple filename comparison finds many renamed or relocated classes, so a filename missing from the new branch is **not** by itself evidence that its behaviour was removed.

## Porting priorities

| Area | TCon 2 source area | TCon 3 integration surface | Current status |
|---|---|---|---|
| Tool-part embossment | `tools/modifiers/ModExtraTrait.java`, `ModExtraTraitDisplay.java`, `library/tinkering/PartMaterialType.java`, `library/utils/ToolBuilder.java` | `IToolPart`, `MaterialRegistry`, `ModifierTraitHook`, `ValidateModifierHook`, `ToolStack`, `ITinkerStationRecipe` | Implemented and build-verified; runtime and parity audit pending |
| Webbed | `tools/modifiers/ModWebbed.java`, `tools/TinkerModifiers.java` | `MeleeHitModifierHook`, `MonsterMeleeHitModifierHook`, `ProjectileHitModifierHook`, static modifier registration | Implemented and build-verified; one upgrade slot per level is now allocated; runtime parity pending |
| Mending Moss | `tools/modifiers/ModMendingMoss.java`, `tools/ToolEvents.java`, `shared/TinkerCommons.java` | persistent `ToolStack` data, `PlayerXpEvent.PickupXp`, `LivingTickEvent`, `ToolDamageUtil`, interaction event | Implemented and build-verified; XP-orb and repair timing runtime parity pending |
| Fortify | `tools/modifiers/ModFortify.java`, `tools/common/item/SharpeningKit.java`, `tools/TinkerModifiers.java` | `ToolStatsModifierHook`, `HeadMaterialStats`, `ToolStats.HARVEST_TIER`, material-bearing TCon 3 Repair Kit, custom Tinker Station recipe | Implemented and build-verified; modern max-tier merge differs from legacy overwrite and runtime parity pending |
| Beheading | `tools/modifiers/ModBeheading.java` | Native TCon 3 `severing` modifier and `PlayerBeheadingRecipe`; TinkPort `LivingDeathEvent` compatibility adapter for `keepInventory` | Native equivalent reused; old special player-head drop restored and build-verified; runtime parity pending |
| Glowing (ambient legacy) | `tools/modifiers/ModGlowing.java` | TCon 3 `glowing` is a right-click interaction and is not equivalent; TCon 3 `GlowBlock` and `ToolDamageUtil` support the old selected-tool ambient-light behavior | Implemented as `tinkport:legacy_glowing`; build/runtime parity pending |
| Shulking (offensive legacy) | `tools/modifiers/ModShulking.java`, `tools/TinkerModifiers.java` | TCon 3 incremental modifier recipe, `ModifierEntry#getAmount`, melee/monster/projectile hit hooks | Implemented; first build pending; intentionally separate from modern defensive `tconstruct:shulking` |
| Materials and stats | `library/materials`, `tools/TinkerMaterials.java` | material definitions, `MaterialRegistry`, stat IDs/loaders, data providers | Partially implemented: Ardite/Sponge restored as addon materials; missing legacy melee stats restored for Obsidian, Prismarine, Magma, Earthslime, Skyslime, and Blazewood; ranged stats, processing chains, and worldgen remain |
| Material traits | `library/traits`, `tools/TinkerTraits.java` | modifiers, modifier hooks, material trait data | Partially implemented: many legacy traits and material assignments restored, including Green/Blue Slimey; full per-part compatibility audit remains |
| Modifiers and slots | `library/modifiers`, `tools/modifiers`, modifier aspects | `Modifier`, `ModifierManager`, modifier modules, slot and validation hooks | Audit required |
| Tool parts and tool definitions | `library/tools`, `tools/TinkerTools.java` | tool definitions, part items, stat modules, `ToolStack` | Audit required |
| Tool progression | tool XP/level and modifier-slot logic across tools and modifiers | tool modifiers, slot modules, tool data | Audit required |
| Workstations and recipes | `tools/common/inventory`, `tools/common/block`, recipe match classes | TCon recipe serializers and recipe types; Tinker Station and Modifier Worktable APIs | Embossment uses Tinker Station; Webbed and Mending Moss use modifier recipes that allocate one upgrade slot per level; remaining recipes need audit |
| Smeltery and fluids | `smeltery`, `library/smeltery` | current fluid, melting, casting, alloying, and tank APIs | Audit required |
| World generation | `world` | current world-generation and biome/structure systems | Audit required |
| Gadgets and supporting blocks | `gadgets` | blocks, block entities, item capabilities, interactions | Audit required |
| Book, JEI, and integrations | `library/book`, `plugin` | current book, JEI, and integration APIs | Audit required |
| Rendering and assets | `resources/assets`, `resources/data` | resource-pack models, textures, materials, modifier sprites, data files | Audit required |

## Embossment: source behaviour traced

The old implementation was more than a recipe that writes material traits into tool NBT:

1. `TinkerModifiers.registerExtraTraitModifiers()` generated an extra-trait wrapper for a material/trait set and associated it with compatible tool cores and parts.
2. `ModExtraTrait.addCombination()` matched a material-bearing tool part plus green, blue, and magma slime crystals and a gold block.
3. `ModExtraTrait.canApplyTogether()` checked every wrapped trait against existing modifiers and enchantments in both directions.
4. `ExtraTraitAspect` prevented a second embossment, irrespective of which material was selected.
5. `applyEffect()` called `ToolBuilder.addTrait()` for every wrapped trait.
6. `ToolBuilder.addTrait()` did not increase an already-present trait's level; it only created a trait entry when that trait was absent.

The TinkPort implementation uses one TCon 3 wrapper modifier, stores the selected material ID and part-stat ID in persistent tool data, and rebuilds the wrapped traits using TCon 3's trait hook. Its builder check avoids increasing the level of a trait already present on the tool.

## Webbed: source behaviour traced

The old implementation is `tools/modifiers/ModWebbed.java`:

- It extends `ModifierTrait` with a maximum level of 3 and no separate incremental-progress threshold.
- Its `onHit` callback applies Slowness II (amplifier 1) for `modifier level × 20` ticks.
- `TinkerModifiers.registerModifiers()` registers it as a modifier with cobweb as its recipe input.
- Because `countPerLevel` is zero, `ModifierTrait` adds `LevelAspect` and `freeModifier`. Despite the legacy aspect's confusing name, `FreeModifierAspect` checks for and consumes one available modifier slot per applied level.

TinkPort ports this as a native TCon 3 modifier rather than using the generic `weapon_mob_effect` module. That module's monster-melee path gates effects on fully charged attacks, which would change the old callback semantics. The TinkPort implementation uses:

- `MeleeHitModifierHook` for player melee hits.
- `MonsterMeleeHitModifierHook.RedirectAfter` for monster attacks.
- `ProjectileHitModifierHook` for projectile hits.
- One cobweb per application, a maximum of three levels, and one upgrade slot consumed per application.

The implementation preserves the old effect duration and amplifier. Runtime testing is still required to confirm it behaves correctly across every TCon 3 tool/projectile implementation.

## Mending Moss: source behaviour traced

The original source is `tools/modifiers/ModMendingMoss.java`, with the Moss-to-Mending-Moss conversion in `tools/ToolEvents.java` and item registration in `shared/TinkerCommons.java`.

- The modifier has a maximum level of 3. Its `ModifierTrait` constructor uses the non-incremental `LevelAspect` plus `freeModifier` path, which consumes one modifier slot for each applied level.
- XP pickup checks the player's main hand first, then offhand. The XP orb is reduced by the amount stored on eligible tools.
- Stored-XP capacity is 100 XP at level 1, 300 at level 2, and 900 at level 3.
- A damaged, unbroken tool in a player's hotbar/offhand (or a non-player living entity's held slots) consumes 1 stored XP after each 150-tick delay.
- Each consumed XP repairs (2 + modifier level) durability.
- Right-clicking a block with an enchanting-power bonus of at least 1 while holding Moss converts one Moss into Mending Moss, costing 10 player experience levels.
- The old Moss recipe used the ore-dictionary ingredient `blockMossy` in a 3×3 recipe.

TinkPort ports these systems using `ToolStack` persistent data, `PlayerXpEvent.PickupXp`, `LivingEvent.LivingTickEvent`, `ToolDamageUtil.repair`, and `PlayerInteractEvent.RightClickBlock`. It registers separate `tinkport:moss` and `tinkport:mending_moss` items. Moss is crafted from a 3×3 `tinkport:mossy_blocks` item tag containing vanilla mossy cobblestone and mossy stone bricks; modpacks may extend that tag.

**Known platform difference:** Forge 1.20.1's XP-pickup event exposes the orb value as read-only. When a tool stores only part of an orb, TinkPort cancels the original pickup, discards that orb, and creates a new orb containing the unconsumed remainder. This preserves the XP amount in principle but changes entity identity and requires in-game testing for edge cases such as orb merging, repeated collisions, and pickup timing.

The modifier tooltip shows the XP currently stored on the tool. GitHub Actions compiled and packaged this implementation at commit `a9cd57dcf218b8ab2ea597ab8dfd89c8074228ab` (workflow run [51310165625](https://github.com/pashalle/tinkport/actions/runs/51310165625)). In-game behaviour and save/reload parity remain unverified.



### Slot-cost correction

The first draft incorrectly interpreted the legacy name `freeModifier` as a slotless modifier. The actual TCon 2 `FreeModifierAspect` checks that at least one free modifier is available, decrements the free modifier count, and increments the used-modifier count. Both Webbed and Mending Moss use `ModifierTrait(..., maxLevel=3, countPerLevel=0)`, so each application adds one level and consumes one modifier slot. Their TCon 3 recipes now declare `"slots": {"upgrades": 1}`. They are not slotless. Fortify and Embossment do not use this aspect and remain slotless.

## Fortify: source behaviour traced

The original implementation is `tools/modifiers/ModFortify.java`, with `tools/common/item/SharpeningKit.java` and registration in `tools/TinkerModifiers.java`.

- A Fortify variant was generated for each material with `HEAD` stats.
- The old recipe matched that material's Sharpening Kit plus one flint.
- It was harvest-tool-only and stored its own material-specific modifier ID.
- Applying it wrote the selected material's `HeadMaterialStats.harvestLevel` to the tool.
- When a new material-specific Fortify was applied, earlier Fortify variants were removed; the most recently selected material controlled the resulting harvest level.

TCon 3 no longer has a Sharpening Kit. TinkPort uses its material-bearing `tconstruct:repair_kit` counterpart, requiring the encoded material to have `HeadMaterialStats`, plus flint. A single wrapper modifier stores the chosen material ID in persistent tool data and contributes that material's tier through `ToolStatsModifierHook` and `ToolStats.HARVEST_TIER`. Reapplying with another kit replaces the stored material selection instead of stacking another Fortify entry.

**Known semantic difference:** TCon 3's `ToolTierStat.update` merges tiers by maximum. It can raise a tool's harvest tier but cannot lower a higher tier already supplied by the tool's base materials or other modifiers. The old implementation assigned the selected Fortify tier directly. This difference is intentional and documented rather than hidden.

GitHub Actions compiled and packaged Fortify at commit `fc27cf41b1041a36acb207d451ab77d51106b358` (workflow run [51312673244](https://github.com/pashalle/tinkport/actions/runs/51312673244)). In-game recipe behaviour, repair-kit material compatibility, and harvest-tier result parity remain unverified.

## Beheading: native replacement and compatibility restoration

The TCon 2 implementation is `tools/modifiers/ModBeheading.java`. It:

- checked the attacking tool or Tinkers projectile for Beheading level;
- dropped the entity's registered head when `level > random.nextInt(10)`;
- avoided duplicate heads for non-player entities;
- allowed a player head even when a player's own head was already among drops; and
- used `LivingDeathEvent` to drop a player head when `keepInventory` suppressed the ordinary living-drops event.

TCon 3 already supplies the ordinary beheading path through its `severing` modifier, entity-specific `SeveringRecipe` entries, and `PlayerBeheadingRecipe`. TinkPort reuses that native system rather than registering a duplicate Beheading modifier.

TinkPort adds `BeheadingCompatibilityEvents` for the old `keepInventory` special case. On a player death with `keepInventory` enabled, it reads the attacker's TCon 3 `severing` level (preferring a Tinkers projectile display tool, then the attacker's main-hand tool), uses the existing player-head severing recipe to preserve the skin profile, and applies the old 10%-per-level roll without a looting bonus.

GitHub Actions compiled and packaged the adapter at commit `82afda58669afdb5d638544a9e6ff71636ae592e` (workflow run [51313801355](https://github.com/pashalle/tinkport/actions/runs/51313801355)). The event's ordering relative to vanilla player death loot and modded projectile handling still needs in-game runtime testing.

## Shulking: offensive legacy modifier

The original source is `tools/modifiers/ModShulking.java`, registered in `tools/TinkerModifiers.java`.

- It is a single-level `ModifierTrait` with 50 items of progress per level.
- Its recipe input is exactly `minecraft:chorus_fruit_popped`.
- The 50-item level consumes one modifier slot.
- On hit it applies Levitation I (amplifier 0).
- Duration is `currentProgress / 2 + 10` ticks, so a full level gives 35 ticks.
- It is available on ordinary tools and projectile-capable tools; its old book entry demonstrates a pickaxe, broadsword, and arrow.

TCon 3 already has a modifier named `shulking`, but that is a defensive armor modifier granting crouch protection and reducing crouching attack damage. It is not the old offensive Levitation effect. TinkPort therefore registers the restored behavior as `tinkport:legacy_shulking` to avoid replacing or conflicting with the modern modifier.

The recipe uses TCon 3's `incremental_modifier` serializer with 50 popped chorus fruit, a maximum result level of 1, and one `upgrades` slot. The modifier reads partial progress from `ModifierEntry#getAmount(50)`, preserving the old duration formula while allowing incremental application. It uses melee, monster-melee, and projectile-hit hooks.

Build/package verification is pending for the first implementation. Runtime behavior and parity for every projectile/tool type remain unverified.

### Known parity gaps

- TCon 2 exposed reciprocal modifier/trait/enchantment compatibility methods. TCon 3 does not expose the same pairwise API. TinkPort has added tag-based compatibility hooks, but the tags are intentionally empty until the relevant old trait/modifier implementations are audited and mapped. Do not treat compatibility parity as complete.
- TCon 2 `PartMaterialType` could collect traits from multiple stat categories for some components (for example, bow-related categories). TCon 3's `IToolPart#getStatType()` exposes a specific stat type. The current implementation uses that TCon 3 stat type; multi-stat legacy cases need separate review.
- The recipe has no dedicated JEI display implementation yet.
- GitHub Actions has compiled and packaged the embossment, Webbed, Mending Moss, Fortify, and Beheading compatibility implementations, but no client/server runtime test has yet verified their recipes, trait rebuild, hit callback, XP-orb replacement, repair timing, Fortify tier result, keepInventory drop ordering, tooltip, slot accounting in a live Tinker Station, or save/reload behaviour in-game.

## Evidence and status rules

- **Not audited**: the old behaviour and target extension point have not been traced.
- **Audited**: the old behaviour and a target integration point are documented.
- **Implemented**: code exists in TinkPort.
- **Build-verified**: GitHub Actions compiled and packaged the current source.
- **Runtime-verified**: exercised in a 1.20.1 Forge client/server runtime.
- **Compatibility-verified**: checked against the relevant TCon 3 mechanics and addon interactions.

A feature is not complete until the statuses required by its behaviour are evidenced. A successful Java compile does not prove in-game behaviour.


> **Full source coverage:** the exhaustive 1.12 file-level inventory is maintained in [PORT_INVENTORY_1_12.md](PORT_INVENTORY_1_12.md). It covers all 643 Java files and 2,270 resource/asset files from the pinned legacy source tree. This document is the coverage checklist; similarly named TCon 3 features are not considered parity until their behavior is compared with the 1.12 implementation.


## Legacy Glowing: ambient light restoration

The 1.12 `ModGlowing` is not equivalent to TCon 3's modifier with the same name. The old modifier ran while its tool was selected, checked local light, attempted to place a glow block at the holder and adjacent positions, and damaged the tool by one durability point on success (except in creative mode). TCon 3's native `glowing` is a block-interaction ability. TinkPort therefore registers `tinkport:legacy_glowing` with the original glowstone-dust / ender-eye / glowstone-dust recipe and restores the ambient behavior through the living-tick event. The implementation uses TCon 3's own `GlowBlock` and `ToolDamageUtil`; it does not replace or shadow the modern modifier. Runtime timing, light checks, and non-player holders remain to be tested in-game.


## Legacy Necrotic: damage-based healing

The original 1.12 `ModNecrotic` heals the attacker for 10% of successful damage dealt per modifier level. It is a ten-level `ModifierTrait` and has no durability cost. TCon 3's native `tconstruct:necrotic` instead uses a 5% per-level lifesteal module and consumes one durability per level, so simply reusing the modern modifier would not preserve the old behavior.

TinkPort registers the restored behavior as `tinkport:legacy_necrotic`. The recipe accepts the `forge:wither_bones` tag (the current tag equivalent of the old `boneWithered` ore-dictionary ingredient), allows ten levels, and consumes one upgrade slot per application. The implementation heals after successful player and monster melee hits and does not add any durability damage. Build verification and runtime parity are pending.


## Legacy Bane of Arthropods: incremental anti-mob damage

The 1.12 `ModAntiMonsterType` was instantiated for arthropods as `bane_of_arthopods` (the original identifier's spelling) and for undead as `smite`. Both used five levels, 24 progress items per level, and `7 / 24` bonus damage per item. TCon 3's `bane_of_sssss` is not a direct replacement: it adds a smaller per-level bonus, also targets creepers, and applies Slowness. TCon 3's `smite` also has a different per-level bonus and recipe.

TinkPort now restores the arthropod branch as `tinkport:legacy_bane_of_arthropods`. Its incremental recipe consumes fermented spider eyes, with 24 items per level and a five-level cap. The damage hook applies the original progress-scaled bonus only to entities whose mob type is arthropod. This first adapter currently covers TCon 3 melee damage hooks; projectile parity remains part of the ranged-combat port. Build verification and runtime parity are pending.


## Legacy Knockback: progress-based melee impulse

The 1.12 `ModKnockback` is a 99-level `ModifierTrait` with ten progress items per level. Both a regular piston and a sticky piston are accepted, and each progress item adds exactly 0.1 to the calculated melee knockback. It does not define projectile knockback or sling behavior itself.

TCon 3's native `tconstruct:knockback` applies a different amount per level and also participates in projectile, armor-attribute, and sling systems. TinkPort therefore adds `tinkport:legacy_knockback`, with a tag containing the two legacy piston ingredients and an incremental recipe requiring ten pistons per level. Its melee hook adds 0.1 per total progress, including partial progress. The old `ModifierTrait` path consumes one upgrade slot per full level. Player melee knockback is implemented; parity for TCon 3 monster tool attacks is not yet established because the modern monster-hit callback does not return a replacement knockback value. Build and runtime verification are pending.


## Legacy Reinforced: probabilistic durability negation

The 1.12 `ModReinforced` has five levels and grants a 20% chance per level to negate incoming tool damage. At level five it writes the vanilla `Unbreakable` flag. Its old ingredient is the generic metadata item `tconstruct:materials` with metadata 14 (`reinforcement`), one per level.

TCon 3's native `reinforced` is not an equivalent: it reduces damage according to its own level formula and has a separate `unbreakable` modifier interaction. TinkPort adds `tinkport:legacy_reinforced`. Its tool-damage hook cancels a damage operation with probability 0.2 × level, reaching guaranteed cancellation at level five. This reproduces the effective durability behavior for damage routed through TCon 3's `ToolDamageUtil`; it does not set the unmanaged vanilla NBT flag, so external mods that inspect that raw flag may observe a difference.

The old generic reinforcement metadata item is absent in TCon 3. The recipe therefore accepts the current TCon reinforcement variants through `tinkport:legacy_reinforcement_inputs` as a practical ingredient bridge. The original metadata-item crafting route remains part of the broader item/material port. Build and runtime verification are pending.

## Legacy Sharpness: original diminishing-return attack formula

The 1.12 `ModSharpness` accepts quartz gems at one progress each and quartz blocks at four progress each. It has five levels, with 72 progress per level. Its bonus is calculated from the tool's original attack stat: each progress item adds 0.05 − 0.025 × attack/10 while attack is at most 10; 0.025 − 0.01 × attack/20 while attack is at most 20; and 0.015 above 20. Each complete level adds another flat 0.25 attack damage. The old formula's code adds 0.015 in the last branch even though its comment says 0.02; TinkPort follows the executable formula.

TCon 3's same-named Sharpness uses a flat +0.75 attack damage per level, so TinkPort registers `tinkport:legacy_sharpness`. Two incremental recipes preserve the old quartz-gem and quartz-block progress values, and the melee damage hook computes the legacy bonus from the base damage supplied by the modern attack context. This covers the TCon 3 melee damage hook; exact equivalence for external attribute modifiers or non-melee tool damage paths remains to be tested. Build and runtime verification are pending.


## Legacy Fiery: progress-scaled fire and secondary damage

The 1.12 `ModFiery` has five levels and 25 blaze-powder progress per level. On a successful hit it sets the target on fire for `1 + currentProgress / 8` seconds and attempts secondary fire damage of `currentProgress / 15` health points. The secondary damage uses fire damage typing, suppresses knockback, and resets hurt resistance after a successful secondary hit.

TCon 3's native `fiery` is not equivalent: its melee effect sets a fixed five seconds per level and its other module applies a separate armor counter effect. TinkPort restores the progress-scaled fire duration and damage under `tinkport:legacy_fiery`, with 25 blaze powder per level and the legacy five-level cap. The TCon 3 melee/monster melee and projectile-hit hooks are registered. The current adapter uses the modern `on_fire` damage source; exact source attribution, suppression of secondary knockback, and old hurt-resistance reset behavior still require a dedicated compatibility implementation/runtime check. Build verification is pending.


## Legacy Diamond and Emerald: direct stat upgrades

The 1.12 `ModDiamond` is a one-application modifier that adds 500 durability, one attack damage, and 0.5 mining speed. It raises harvest level by one but caps the result at the old Obsidian level (3). `ModEmerald` is also one application: it adds half the original tool's durability and raises harvest level by one, capped at the old Diamond level (2). Emerald's durability calculation uses the original tool stats, not already modified durability.

TCon 3's same-named Diamond and Emerald modifiers use different stat amounts and tier behavior. TinkPort adds `legacy_diamond` and `legacy_emerald` as separate IDs with `ToolStatsModifierHook` implementations. Emerald recomputes original durability from the material-stat list and its per-part scale factors in the tool definition, avoiding contamination from the modifiers that run earlier in the rebuild. Both recipes accept the corresponding Forge gem tag and consume one upgrade slot.

The old tier ladder was numeric (Stone 0, Iron 1, Diamond 2, Obsidian 3, Cobalt 4), while TCon 3 stores Forge `Tier` values. The adapter advances one position in Forge's registered tier order and caps Emerald at `minecraft:diamond` and Diamond at `minecraft:netherite` as the closest current progression points to the old Diamond and Obsidian caps. Since third-party tier sorting can change that order, the helper refuses to advance if either bound is absent from the registry. This is a platform mapping, not an assertion that the old numeric tiers and Forge tiers are identical. Build and runtime verification are pending.


## Legacy Haste: three separate stat curves

The 1.12 `ModHaste(50)` has five levels and 50 redstone progress per level. It excludes tools in the old `NO_MELEE` category, then applies effects by category:

- Harvest tools: each progress adds `0.15 - 0.05 × speed/15` while speed is at most 15; `0.1 - 0.05 × (speed - 15)/10` while speed is at most 25; and `0.05` above 25. Each complete level adds another flat 0.5 mining speed.
- Weapons: attack speed increases by 0.2 per full level, equivalently 0.004 per redstone progress.
- Launchers: draw speed increases proportionally by 0.1 per full level, equivalently 0.002 (0.2%) per progress.

TCon 3's native Haste applies different mining-speed behavior, so TinkPort restores the old curves as `tinkport:legacy_haste` through `ToolStatsModifierHook`. It queries the tool's current stat builder value so the harvest curve starts from the speed already contributed by its material parts and earlier stat modifiers. The two incremental recipes accept redstone dust (one progress) and redstone blocks (nine progress) and retain the five-level, 50-per-level progression.

The implementation uses current TCon 3 tags for harvest, melee weapon, and ranged tools in place of the old `Category` set. That mapping and the exclusion behavior for legacy `NO_MELEE` tool categories need runtime verification against special tools. Build and runtime verification are pending.


## Legacy Soulbound: death retention

The 1.12 `ModSoulbound` is a single-application `ToolModifier` with only `DataAspect` and `SingleAspect`; unlike the modifiers registered with `ModifierAspect.freeModifier`, it does not consume an upgrade slot. Its recipe ingredient is one Nether Star. On normal player death it removes the tool from the drops before other death-inventory modifiers run, then transfers it from the old player instance to the respawned player. It deliberately does nothing when `keepInventory` is enabled and ignores fake players.

TCon 3 already provides the equivalent soulbound volatile flag and death-retention handler. TinkPort registers `tinkport:legacy_soulbound` with the same `tconstruct:soulbound` volatile flag, but preserves the old Nether Star ingredient and slotless recipe instead of the modern Echo Shard and upgrade-slot cost. This reuses the current engine's death transfer rather than duplicating two overlapping player-death event handlers. Build and runtime verification are pending.


## Legacy Silk Touch: enchantment and stat penalties

The 1.12 `ModSilktouch` is a single-application upgrade that consumes one modifier slot. It adds vanilla Silk Touch, then subtracts three from mining speed and attack damage, clamping each result to at least one. It cannot coexist with Looting, Fortune, the Squeaky trait, or Luck.

The original ingredient is one `silky_jewel`. Its crafting chain is also restored: eight string plus one gold ingot makes Silky Cloth; four Silky Cloth plus one emerald makes a Silky Jewel. TinkPort uses separate `legacy_silky_cloth` and `legacy_silky_jewel` item IDs, so the old string/gold recipe is preserved without replacing TCon 3's newer cobweb-and-rose-gold Silky Cloth. Their display models reuse current material textures; custom legacy artwork is not yet added.

`tinkport:legacy_silktouch` implements the enchantment through TCon 3's `EnchantmentModifierHook` and the old stat penalties through `ToolStatsModifierHook`. The upgrade recipe consumes one upgrade slot. The old incompatibility rules still need a complete TCon 3 validation bridge; the 1.20.1 modifier system does not expose TCon 2's direct `canApplyTogether` contract, so those restrictions are not yet claimed as restored. Build and runtime verification are pending.


## Legacy Blasting: mining-speed blend, drop chance, and particles

The 1.12 `ModBlasting` has three levels and consumes one modifier slot per level. It is harvest-only and requires three TNT. For a block with hardness greater than zero, it computes `toolMiningSpeed × hardness / divisor`, where the divisor is 10 at level I, 5 at level II, and 1.1 at level III. It blends this target speed with Forge's original break speed using `level / 3` as the target weight. Zero-hardness blocks are left untouched. Each broken block also emits a large explosion particle one time in twenty, otherwise a normal explosion particle. Finally, drop chance is multiplied by `1 - level/3`, yielding 2/3, 1/3, and 0 at levels I–III. It is incompatible with Silk Touch, Looting, Fortune, Luck, Squeaky, and Autosmelt.

TCon 3's native Blasting data module changes mining speed based on blast resistance, which is not the same formula. TinkPort registers `tinkport:legacy_blasting` with the old 3-TNT recipe and three upgrade levels. Its break-speed hook reads the tool's actual mining-speed stat and block hardness, the per-block hook emits explosion particles, and the loot hook independently discards each block-drop stack with the legacy suppression probability. Since Forge 1.20.1 no longer exposes the old `BlockEvent.HarvestDropsEvent` drop-chance field, `ProcessLootModifierHook` is used to reproduce the per-stack probability at loot processing time. Old incompatibility restrictions remain pending a full TCon 3 modifier-validation bridge. Build and runtime parity are pending.


## Legacy Creative: triangular modifier-slot progression

The 1.12 `ModCreative` has no modifier-slot cost of its own and is hidden from the normal modifier display. Each application increments its modifier level, then adds the current level to the tool's free-modifier count. This yields a triangular slot total: level 1 adds 1 slot, level 2 adds 2 more (3 total), level 3 adds 3 more (6 total), and so forth.

TinkPort restores it as `tinkport:legacy_creative`, using TCon 3's `VolatileDataModifierHook` and `ToolDataNBT.addSlots(SlotType.UPGRADE, count)`. The calculated slot amount is `level × (level + 1) / 2`, which reconstructs the full legacy total every time volatile tool data is rebuilt. The modifier is hidden and its recipe uses the old special-purpose item represented by `tinkport:legacy_creative_modifier`, with no slot cost. The item is registered but intentionally has no ordinary crafting recipe, matching the old creative-only modifier token role. The current recipe permits up to 99 applications; the old implementation did not define a practical hard cap, so this is a finite compatibility bound rather than a recovered 1.12 maximum. Build and runtime verification are pending.


## Legacy Smite: incremental undead damage

The 1.12 `ModAntiMonsterType` also had an undead instance named `smite`. Like Bane of Arthropods, it had five levels, 24 progress items per level, and added `7 / 24` damage per invested item. Its item was Consecrated Soil, one per progress. The old category filter allowed harvest tools, weapons, and projectiles.

TinkPort registers `tinkport:legacy_smite` separately from modern TCon 3 Smite, because the native modifier uses a different five-item progression and damage value. It accepts the restored `tinkport:legacy_consecrated_soil` token, preserves the 24-per-level progression and five-level cap, and applies the old bonus to undead targets in player and monster melee damage hooks. The token currently has the legacy soil texture; the original soil block variants and graveyard-soil smelting chain are still in the block/material restoration pass. Ranged projectile damage integration remains pending.


## Legacy Fins: projectile water drag

The 1.12 `ModFins` extends `ProjectileModifierTrait`, whose constructor follows `ModifierTrait`'s non-levelled path: it is a projectile-only trait and consumes one modifier slot. Its recipe accepts two fish. In the TCon 2 projectile update, the ordinary air slowdown and the extra water multiplier are applied first; the trait then restores velocity by the inverse of that combined slowdown and applies `1 - getSlowdown() × 0.8`. With the standard 0.01 projectile slowdown, the final velocity after each in-water movement step is 0.992 of the velocity before the ordinary drag.

TinkPort registers `tinkport:legacy_fins` separately from modern TCon 3 Fins. It records the projectile's water inertia through the current launch/thrown hooks and adjusts the post-tick drag on the server for `AbstractArrow` instances, including TCon's `ThrownTool`. The recipe consumes two fish and one upgrade slot and is limited to current ranged launchers and thrown-ammo tools. This is an adapter rather than a true per-projectile movement hook: non-arrow projectile subclasses and client-side interpolation need runtime parity testing.
## Legacy Luck: fortune, looting, and probabilistic progression

The 1.12 `ModLuck` is applicable to harvest tools, weapons, and projectiles, with three effective Luck levels. Its level thresholds are 60, 180, and 360 cumulative progress (60, then 120, then 180 additional points). One lapis gem grants one progress and a lapis block grants nine. Each successful block break is one 3% progress attempt; each full two health points successfully dealt in melee is another independent 3% attempt. Harvest tools receive Fortune at the effective Luck level, and weapons receive Looting at that level. Its `FreeFirstModifierAspect` consumes one slot only when the modifier is first added. Luck cannot coexist with Silk Touch.

TinkPort restores the automatic progress and Fortune/Looting mapping as `tinkport:legacy_luck`. The initial recipe packages 60 lapis progress and one upgrade slot; subsequent levels use the old 120-then-180 progression and consume no additional slots. The progress counter is stored in namespaced persistent tool data. The enchantment hook uses the maximum of the current Fortune/Looting level and the earned Luck level, matching the legacy `applyEnchantments` logic rather than adding the two levels. Manual lapis feeding into an existing modifier and the Silk Touch incompatibility rule remain outstanding. Projectile-specific use and hit progression also requires a separate parity pass. Build/runtime verification pending.


## Material-trait resource overlay semantics

TCon 3's `MergingJsonDataLoader` reads resource stacks by resource ID. TinkPort places overlays under the same `tconstruct` resource IDs as the upstream material files, so the TinkPort resource is layered over the TCon resource. The merge is at the JSON-resource level, not by appending trait arrays: `MaterialTraits.Builder.setDefaultTraits` replaces the default list when supplied, and `setTraits` replaces the list for each supplied stat key. Stat keys omitted by the overlay remain inherited from lower-priority resources. Consequently, every default or per-stat list that TinkPort changes must explicitly retain the native TCon traits that belong in that list. The current overlays are being reconciled against the pinned upstream source for that reason.

The first batch restores:

- **Aquadynamic** on prismarine: the old water bonus and rainfall/downfall-scaled mining-speed bonus.
- **Aridiculous** on scorched stone heads: the original biome temperature/rainfall coefficient affects mining speed and melee damage.
- **Cheapskate** on rock heads: multiply the built tool's durability by 0.8.
- **Coldblooded** on manyullyn: add half the base attack damage against targets at full health.
- **Fractured** on bone: add 1.5 attack damage to the built tool stat.
- **Depthdigger** as a registered trait modifier: add (72 − Y) / 30 mining speed below Y=72. The legacy source registered it but did not assign it to a built-in material in `TinkerMaterials`, so it is not automatically attached.
- **Hellish** on scorched stone (default and head): +4 damage against non-fire-immune targets.
- **Holy** on silver: +5 undead damage and Weakness for 50 ticks.

The material mappings follow the closest modern material identifiers: `rock` for Stone, `scorched_stone` for Netherrack, and the same IDs for prismarine, manyullyn, bone, and silver. Per-stat placement follows the old `TinkerMaterials` calls. These are new legacy modifier IDs, so TCon 3's native traits remain alongside them. Build and runtime parity are pending.


## Legacy trait adapters: repair, durability, and stat formulas

This batch separates old material traits from modern TCon 3 traits where their formulas materially differ:

- **Cheap** on rock: +5% repair factor.
- **Dense** on bronze: the original cubic wear-dependent chance to reduce an incoming durability hit by at least one and at most half the hit.
- **Duritos** on obsidian: 10% chance to double tool damage, 40% chance to cancel it, and 50% chance to leave it unchanged.
- **Crumbling** on knightslime heads: multiplies break speed against blocks that do not require the correct tool by half the tool's mining-speed stat.
- **Jagged** on prismarine heads: adds the original `2 × ln(durability damage / 72 + 1)` melee damage.
- **Lightweight** on cobalt: restores the 10% attack-speed, mining-speed, and launcher draw-speed increases.
- **Stonebound** is registered with its original logarithmic mining-speed formula but is not yet attached to a material. TCon 3 has no Ardite material definition; silently moving this trait to Cobalt or another material would alter the 1.12 material mapping. Restoring Ardite's material and part data remains outstanding.

Modern `cheap`, `dense`, `crumbling`, `jagged`, `stonebound`, and `lightweight` IDs remain untouched. These adapters use `legacy_*` IDs to preserve the executable 1.12 behavior. Build/runtime verification is pending.


## Additional legacy traits: passive repair, knockback, poison, and fire synergy

The source-level comparison and adapters now include four more 1.12 material traits:

- **Ecological** on wood: while the tool is carried but not actively being used, it rolls a 1-in-800 chance each tick to repair one durability. The adapter uses TCon 3's inventory-tick hook and direct repair utility.
- **Heavy** on lead: adds 1.0 knockback resistance while held in either hand.
- **Poisonous** on lead: after a successful melee hit, applies Poison for 101 ticks.
- **Superheat** on the head stat of modern magma: against a burning target, adds 35% of base attack damage. The current adapter covers melee and monster-melee damage hooks; ranged damage parity remains pending.

The earlier trait batch now retains the native TCon 3 traits in every modified default list and preserves existing per-stat entries: wood/cultivated, rock/stonebound, bone/pierce, manyullyn/ambush, lead/heavy, bronze/maintained, scorched stone/scorching, cobalt/lightweight, prismarine's ammunition and shell traits, knight's slime's default and armor traits, and silver's armor/melee/ranged traits. The material JSON files use the same `tconstruct` resource IDs as the upstream files. Each replaced default or per-stat list explicitly carries forward native entries; unmentioned stat keys remain inherited. Build and runtime verification remain pending.


## Legacy on-hit traits: Freezing, Prickly, Splinters, and Squeaky

The next adapters restore the following 1.12 behaviors:

- **Freezing** on ice: each hit applies Slowness for 30 ticks; if Slowness is already active, the amplifier increases by one, capped at IV.
- **Prickly** on cactus heads: a successful hit triggers a randomized secondary cactus-style damage amount, using TCon 3's armor-piercing damage type.
- **Splinters** is registered for embossment and future material compatibility: after a successful/failed melee attempt or block break, it has a 1-in-150 chance to deal 0.1 armor-piercing damage to the wielder while preserving the wielder's invulnerability timer. It was not assigned to a built-in material in the pinned 1.12 `TinkerMaterials` file.
- **Squeaky** is assigned to the restored `tinkport:sponge` material. It applies Silk Touch, makes melee damage zero, and plays the TCon squeak sound after successful and failed melee attempts. Its validation hook rejects the legacy Luck and Silk Touch upgrades plus the corresponding TCon 3 native Luck and Silky modifiers. Its enchantment hook suppresses vanilla Fortune and Looting while Squeaky is present. Since TCon 3's validation hook does not expose raw enchantment NBT, externally applied Fortune/Looting enchantments are suppressed rather than rejected at an anvil or datapack boundary; other third-party incompatibilities are not yet generalized.

The modern Ice and Wool traits are retained alongside the legacy defaults; Cactus retains its native Spiny and Thorns traits, with Prickly added only to the head stat. The Sponge-to-Wool approximation has been removed; Sponge now has its own addon material definition, stats, recipe, and Squeaky assignment. Build/runtime verification is pending.


## Legacy Spiky: reflected damage while held

The 1.12 Spiky trait is a held-tool defensive effect. When its wielder is hurt by another living entity, it reflects half the tool's actual attack damage. When the player blocks, it reflects the full attack damage instead. The reflected hit bypasses armor, is marked as thorns damage, and restores the target's prior hurt-resistance timer. The adapter uses Forge's living-hurt event, chooses the main-hand tool before the offhand tool, and guards its secondary damage event against recursive Spiky reflections. It is assigned as a default Cactus trait, while the separate Prickly trait remains on Cactus heads. Build and runtime verification are pending.


## Legacy Crude, Writable, and Tasty

- **Crude** is restored on Flint. The default material trait grants level I (5% bonus base damage against targets with zero armor); the Flint head-specific trait provides level II (10%). TCon 3's native Jagged remains in the default list, and its Tipped ammunition trait is retained.
- **Writable** is restored on Paper. Its default trait grants one free upgrade slot; the head-specific level-II trait grants two. TCon 3's Weak ammunition trait is retained.
- **Tasty** is restored on Pig Iron. While selected by a player who needs food, it rolls the original chance each inventory tick, raises that chance when the player is injured or hunger is low, and consumes five tool durability to restore one food point. The native Tasty trait and Pig Iron skull traits remain present alongside this legacy behavior.

The Crude mapping uses the per-stat head level to mirror the old default/head distinction rather than assigning two additive copies of the same trait to head parts. The old material-source trait inventory is still being audited for traits that had no built-in assignment.


## Legacy Iron, Cobalt, and Manyullyn progression traits

The remaining timed-effect traits are now wired:

- **Magnetic** on Iron: 30-tick item attraction after a hit or block break. The head-specific legacy variant contributes level II; non-head tool parts contribute level I. Tinkers' Construct 3's default `tconstruct:magnetic` entry is replaced for Iron to avoid stacking its different 40-tick, 3-block/0.05-force implementation on top of the legacy 1.8-block/0.07-force behavior.
- **Insatiable** on Manyullyn heads: a successful hit refreshes a 100-tick effect, increasing up to level 10. Each effect level adds one-third attack damage and one-third tool durability damage.
- **Momentum** on Cobalt heads: after block breaks, grants an escalating 100-tick effect up to level 32. Mining speed receives the legacy level / 80 contribution.

The shared timed-effect tick handler and Tasty event handler are now registered from the mod entrypoint. The Tasty event's modifier-level check compares the integer level directly. Runtime and build verification remain pending.


## Legacy traits: Crude, Magnetic, Momentum, Insatiable, Writable, and Tasty

- **Crude** is attached to Flint at level 1 by default and level 2 on heads. It adds 5% of base melee damage per level only against targets with zero armor; current native Jagged is retained on the head.
- **Magnetic** is attached to Iron at level 1 by default and level 2 on heads. It applies the old 30-tick item attraction effect after block breaks and melee hits; its timer and pull formula are separate from TCon 3's native Magnetic effect, which remains present.
- **Momentum** is attached to Cobalt heads alongside both native and legacy Lightweight. Each broken block increases its entity-persistent level up to 32; mining speed gains the old active-level / 80 bonus.
- **Insatiable** is attached to Manyullyn heads while native Ambush is preserved. It increments to level 10 for 100 ticks, adds one-third damage per active level, and adds one durability wear per three active levels.
- **Writable** is attached to Paper at level 1 by default and level 2 on heads. Its volatile-data hook adds that many upgrade slots without consuming modifier slots.
- **Tasty** is attached to Pig Iron at level 1 by default and on heads. Its separate legacy passive-nibble behavior checks hunger, saturation, health, and remaining durability every selected-player tick. Native TCon 3 Tasty remains as a separate edible-tool capability.

Where a stat-specific legacy trait list replaces its default list, the current TCon 3 traits are repeated explicitly. The timed legacy effects are stored under TinkPort-specific entity-persistent keys and do not reuse TCon 3's native effect IDs. Build/runtime parity pending.


## Further trait restoration: Unnatural and Splintering

- **Unnatural** is attached to Knightslime's default trait list. It adds one flat mining-speed point for each harvest tier above the block's required tier. Knightslime heads retain the head-specific Crumbling trait instead of receiving the old default Unnatural trait; native Overwield and Overslime are repeated in the head list because TCon 3's stat-specific list replaces the default list.
- **Splintering** is attached to Bone heads. It leaves a 40-tick stacking marker, capped at six stages, and adds 0.3 melee damage per stage. The head-specific list repeats native Pierce; the old Fractured default remains on non-head stats, matching the old material's stat-specific trait assignment.

The old Squeaky host was Sponge, not Wool. Sponge and its part stats are now restored as `tinkport:sponge`, and Squeaky is assigned to that material. The earlier Wool assignment remains removed. Runtime parity pending.


## Legacy Splitting: probabilistic second projectile

The 1.12 Bone shaft trait had a 50% chance after a bow shot to set the projectile count to two, prevent the second projectile from consuming additional ammunition or durability, and add 3 points of bonus inaccuracy. TCon 3's standard multishot count is configured on the launcher, so changing that bow-level value from an arrow material trait would not preserve the old behavior. TinkPort instead hooks the modifiable projectile after the primary arrow is fired, creates a second arrow from a one-item copy of the already-consumed ammo, applies the TCon projectile initialization and hooks, then marks that arrow to suppress recursive splitting. It therefore incurs no extra ammo or bow durability cost. The extra arrow is given 3 inaccuracy on its own launch call; exact interaction with modern ammo accuracy modifiers remains a parity item for the later runtime pass.

## Restored legacy-only materials: Ardite and Sponge

The TCon 2 source defines both materials with distinct head, handle, and extra-part statistics, and assigns their legacy traits to particular material/stat combinations. Neither material has a matching built-in material ID in the pinned TCon 3 source.

TinkPort now adds namespaced TCon 3 material definitions, head/handle/binding stats, trait data, sprite-generator palettes, localization, and material recipes for both materials.

| Legacy material | Head stats (durability / mining speed / attack / harvest tier) | Handle stats (multiplier / flat durability) | Extra durability | Resulting durability | Legacy traits |
|---|---:|---:|---:|---:|---|
| Ardite | 990 / 3.50 / 3.60 / Cobalt | 1.40 / -200 | 450 | 1816 | Stonebound on head; Petramor by default |
| Sponge | 1050 / 3.02 / 0.00 / Stone | 1.20 / +250 | 250 | 1810 | Squeaky by default |

The 1.12 ToolNBT calculation rounds the averaged extra-part durability, multiplies the head-plus-extra total by the averaged handle multiplier with a second rounding step, then adds the averaged flat handle durability. TCon 3's stat builder accumulates ADD modules before handle percentages, and its integer durability read truncates the final float. The data therefore encodes handle-flat / multiplier on the handle trait and unscaled extra durability on the binding trait, plus a small positive precision margin to keep the truncated value at the intended integer. For the standard one-head/one-handle/one-binding assembly this yields Ardite 1816 durability and Sponge 1810, matching 1.12.

**Remaining integration work:** Ardite's recipe currently consumes the forge:ingots/ardite tag. TinkPort has not yet restored Ardite ore generation, ore/raw/ingot items, its smeltery fluid, or the associated smelting/casting chain. Sponge currently consumes the vanilla sponge item. Custom tool definitions with repeated or unusual handle/binding layouts still need stat-parity review.

**Verification:** the resource definitions and dynamic modifier registrations are committed, but they are not runtime-verified. The current GitHub Actions run [52717985986](https://github.com/pashalle/tinkport/actions/runs/52717985986) still fails in Java compilation on the same 18 pre-existing TinkPort errors (event signatures, removed Minecraft APIs, typed stat updates, and persistent-data API calls). The newly added Slimey Java classes are not among the reported errors. The full project build and resource loading therefore remain unverified.


## Restored legacy Slimey traits

Green Slimey and Blue Slimey each have the original 0.33% chance to spawn a size-1 slime after an effective block break or a confirmed kill. Green spawns a vanilla slime. Blue uses a separately registered slime entity with the TCon sky-slime particle and a loot table that drops the modern sky slime ball in the old blue-slime count range. The material defaults are assigned to Earthslime and Skyslime respectively; because stat-specific trait lists replace defaults, the Slimey trait is repeated in the new handle and binding lists alongside the durability compensation modifiers.

Block-break procs use TCon 3's `BlockBreakModifierHook` and require `context.isEffective()`. Kill procs use Forge's `LivingDeathEvent`, after the target is confirmed dead, and inspect the attacker's held TinkPort tool. Projectile kill attribution and mixed main/offhand cases still require runtime verification. Entity registration, client rendering, loot data, and the modifier wiring are implemented but not yet runtime-tested.
## Restored legacy melee stats on existing TCon 3 materials

The 1.12 registry assigned melee-tool head, handle, and extra-part stats to several materials that still exist in TCon 3 but no longer expose those stat types. TinkPort now adds the missing `tconstruct:head`, `tconstruct:handle`, and `tconstruct:binding` stats for Obsidian, Prismarine, Magma, Earthslime, Skyslime, and Blazewood. Existing armor, slime, shell, arrow, and other native TCon 3 stat types are retained.

| Legacy material → TCon 3 ID | Head durability / speed / attack / old tier | Handle multiplier / flat durability | Extra durability | Resulting old-formula durability |
|---|---:|---:|---:|---:|
| Obsidian → `tconstruct:obsidian` | 139 / 7.07 / 4.20 / Cobalt | 0.90 / -100 | 90 | 106 |
| Prismarine → `tconstruct:prismarine` | 430 / 5.50 / 6.20 / Iron | 0.60 / -150 | 100 | 168 |
| Magmaslime → `tconstruct:magma` | 600 / 2.10 / 7.00 / Stone | 0.85 / -200 | 150 | 438 |
| Green slime → `tconstruct:earthslime` | 1000 / 4.24 / 1.80 / Stone | 0.70 / 0 | 350 | 945 |
| Blue slime → `tconstruct:skyslime` | 780 / 4.03 / 1.80 / Stone | 1.30 / -50 | 200 | 1224 |
| Firewood → `tconstruct:blazewood` | 550 / 6.00 / 5.50 / Stone | 1.00 / -200 | 150 | 500 |

Old harvest tiers are mapped to the equivalent modern Minecraft tier IDs: Stone→wood, Iron→stone, Diamond→iron, Obsidian→diamond, and Cobalt→netherite. The TCon 3 material asset generators now list the new stat types so tool-part textures can be generated. Obsidian's material definition is enabled for crafting again; its existing TCon 3 material recipe is reused. The other five existing material recipes are also reused.

TCon 3's `FloatToolStat` computes `(base + additions) × (1 + percentage) × multiplier`; all `stat_boost` ADD modules therefore receive the handle percentage. TinkPort divides the old flat handle bonus by the handle multiplier before adding it, and adds the raw extra-part amount on the binding trait. This algebraically produces the old post-multiplier flat bonus. Because TCon 3's `StatsNBT.getInt` truncates instead of rounding, the binding amount carries a small positive precision margin; Magma also receives the additional half-point needed to reproduce 1.12's `Math.round(637.5) = 638`. For the standard part arrangement the final integer durability matches the old calculation: Obsidian 106, Prismarine 168, Magma 438, Earthslime 945, Skyslime 1224, and Blazewood 500.

**Remaining ranged/material work:** the old shared metadata slime-leaves block, exact sapling/fruit drops, Orange magma-tree growth, and legacy island distribution remain outstanding. Blue and Purple fletching material inputs now have obtainable one-leaf/one-value recipes from TCon 3 Sky/Ender leaves; Orange maps to Ichor, whose normal crystal material recipe is already obtainable, rather than the deprecated and ungenerated Ichor foliage. TCon 3's three-part Crossbow remains separate and native; it is not used as a replacement for the restored TCon 2 Shortbow. Repeated/unusual tool-part layouts and missing material processing, fluids, ore generation, and worldgen remain. Blazewood uses TCon 3's native `autosmelt` modifier alongside its native `spectral` trait. Longbow, Shortbow, Feather/Leaves/slime-leaf fletching, and standard arrow-shaft adapters are source-mapped but have not been tested in a running Forge game.

**Build status:** GitHub Actions run [52717985986](https://github.com/pashalle/tinkport/actions/runs/52717985986) fails during `compileJava` with the same 18 pre-existing Java API/type errors in other TinkPort classes. The newly added Slimey classes, blue slime entity registration, renderer registration, and death-event adapter produced no additional compiler diagnostics in that run. Resource loading and in-game behavior remain unverified.

## Legacy Enderference: melee and projectile coverage

The 1.12 Enderference trait applies a 100-tick, amplifier-II Enderference effect to Endermen on successful melee or projectile hits. The TinkPort adapter now registers the melee, monster-melee, and projectile hit hooks. Player melee only applies the effect after positive damage; monster melee uses TCon 3's guaranteed-hit redirect; projectile hits skip shield-blocked impacts. The existing Forge teleport-event adapter cancels Enderman teleportation while the native TCon 3 Enderference effect is active.

This covers the old material's melee and ranged tool paths without replacing TCon 3's effect or teleport event. Projectile interactions with invulnerability frames and modded projectile implementations still require runtime parity testing.

## Legacy Freezing: ranged hit restoration

The pinned 1.12 source is `tools/traits/TraitFreezing.java`. Its `onHit` callback applies Slowness for 30 ticks. A target without Slowness receives amplifier 0 (Slowness I); a target already affected receives the next amplifier, capped at 4 (Slowness V). The trait is assigned to Ice, whose relevant legacy material stat is the projectile shaft.

TinkPort's `legacy_freezing` modifier now registers player melee, monster melee, and projectile-hit hooks. Ranged impacts apply the same 30-tick amplifier progression, rather than relying on the unrelated modern TCon 3 freezing module's accumulated freeze ticks. The projectile implementation uses the regular projectile-hit callback, so TCon 3's hook dispatcher suppresses it for shield-blocked hits.

The existing Ice material overlay retains TCon 3's native Frostshield and modern ammo Freezing entries while adding the legacy modifier. Client/server synchronization, shield interactions, and non-arrow projectile types still need runtime verification.

## Legacy fletching stats: Feather and Leaves

The 1.12 `FletchingMaterialStats` stores an accuracy value and a durability multiplier. The legacy projectile calculation adjusts arrow spread using projectile speed and the averaged fletching accuracy; a value below 1 increases spread. Tinkers' Construct 2's standard Arrow uses one fletching part.

TinkPort restores the currently available equivalents:

- **Feather:** legacy accuracy 1.0; durability multiplier 1.0.
- **Leaves** (the TCon 3 equivalent of legacy Leaf): legacy accuracy 0.5; durability multiplier 1.5.

TCon 3's `ToolStats.ACCURACY` controls launcher inaccuracy differently, so the port does not force that stat to the legacy fletching value. Instead, `LegacyFletchingModifier` applies the additional speed-dependent spread in the projectile-shot hook, using the actual launch speed and active launcher inaccuracy. It adds independent Gaussian spread with the variance needed to match the legacy combined spread variance. For complete legacy arrow head/shaft/fletching combinations, the shared arrow-capacity adapter incorporates the fletching multiplier in the original durability formula, avoiding a second multiplier application. Mixed combinations retain the standalone fletching durability modifier. The Leaves overlay explicitly retains TCon 3's native Cheap trait.

**Slime-leaf fletching restoration:** the 1.12 source gives all three slime-leaf variants `FletchingMaterialStats(0.8f, 1.25f)`. TinkPort maps Blue → `tconstruct:skyslime`, Orange → `tconstruct:ichor`, and Purple → `tconstruct:enderslime`; all three target materials already support the TCon 3 fletching part. A shared modifier restores the spread and durability values, and the arrow-capacity adapter incorporates the 1.25 multiplier in the old calculation order. The overlays also preserve the target materials' native ammo/slime traits. The old metadata block is represented by three modern registry blocks: `tinkport:blue_slime_leaves`, `tinkport:orange_slime_leaves`, and `tinkport:purple_slime_leaves`, with matching saplings. They extend TCon 3's slime leaf and sapling classes so decay, leaf distance, and TCon slimy-soil placement use the target system. Blue decaying leaves have a one-in-200 chance to drop a Sky slimeball one-third of the time and a vanilla slimeball otherwise; Purple drops an Ender slimeball on the same roll; Orange has no fruit drop. Leaf loot returns the leaves with shears/Silk Touch and uses a 4% base sapling chance with Fortune bonuses. Each sapling grows a 5–8 block non-vined `tconstruct:slime_tree`. Natural tree placement is restored for the crossed Blue/Green/Purple rules: Sky/Earth candidate biomes receive Purple trees, while Ender candidate biomes receive Blue trees. The placed features use `WORLD_SURFACE_WG` followed by a block-predicate filter requiring `tconstruct:slimy_soil` below the origin, so the broad candidate biome tags do not seed ordinary terrain. The Nether/Blood/Orange case uses a separate `environment_scan` from absolute Y=127, allowed to pass through roof blocks, and stops directly above the first `tconstruct:slimy_soil` block. Orange uses the modern Bloodshroom log instead of the removed Magma congealed-slime trunk. The registry conversion and feature wiring are source-complete; actual generation, decay probabilities, sapling growth, and recipe loading still require in-game verification.

## Legacy Longbow material stats

The pinned 1.12 `LongBow` uses two bow limbs, one large plate, and one bowstring. It averages the two limbs' draw speed, range, and bonus damage; takes the average head durability and adds the large plate's extra durability; applies the bowstring durability modifier; and finally multiplies durability by 1.4. Its launcher constants are a 30-tick draw time, projectile speed 5.5, base projectile damage 2.5, base inaccuracy 1.2, and projectile damage multiplier 1.25. All legacy bowstring materials use durability multiplier 1.0.

TinkPort registers `legacy_bow_stats` as a material-limb trait for all 27 legacy materials mapped in `LegacyBowStatsModifier`. The addon adds missing TCon 3 limb and grip stat records where the old materials otherwise could not be selected for those part slots, and preserves existing TCon 3 limb/grip records where they already exist. The adapter runs only for four-part TCon 3 launcher tools with mapped legacy material IDs and a supported legacy bowstring.

The adapter translates the source calculations into TCon 3's four-part Longbow: it normalizes draw speed for TCon 3's 20-tick draw base, converts legacy range against TCon 3's 3× arrow launch factor, derives TCon 3 accuracy from the old 1.2 inaccuracy, and applies the legacy base-plus-bonus projectile damage and 1.25 multiplier. For durability it removes the target Longbow's two limb contributions, grip percentage, fixed 120 base, and both of TCon 3's 1.5 multipliers before applying the legacy average-head-plus-large-plate formula and 1.4 multiplier.

The legacy Longbow and Shortbow use separate part-layout adapters: the four-part Longbow retains its large plate and 1.4 durability multiplier, while the three-part Shortbow uses only two limbs and a bowstring. TCon 3's three-part Crossbow remains on its native stat path. Mixed/third-party part combinations, exact launch spread, resource loading, and all in-game results still require runtime verification.


## Legacy Shortbow restoration

The pinned 1.12 `ShortBow` source defines two bow-limb parts and one bowstring. It averages the two limbs' draw speed, range, bonus damage, and head durability; reads the bowstring durability multiplier; and uses a 12-tick draw, base projectile speed 3.0, base inaccuracy 1.0, zero base projectile damage, and a 0.8 projectile-damage multiplier. It reports `damagePotential() = 0.7`, has attack speed 1.5, and repairs through part indices 0 and 1. Its active-use movement input is multiplied by 2.5 clientside, changing vanilla's 0.2 bow slowdown to half-speed movement.

TinkPort now registers `tinkport:shortbow` as a separate TCon 3 `ModifiableBowItem` with a three-part tool definition, Tinker Station recipe/layout, ranged-bow tag, model, and pulling-stage models. The adapter recognizes only this Shortbow item and its mapped two-limb/legacy-bowstring layout, so it does not reinterpret TCon 3's three-part Crossbow. The tool's part-stat repair discovery exposes the two repairable bow limbs, not the statless bowstring.

The shared ranged adapter reproduces the 1.12 integer-quantized draw-progress launch formula for both bow types. Longbow's 2.5 base damage scales with old launch power; Shortbow's negative limb bonus is restored after TCon 3's non-negative projectile-damage stat clamp. The adapter temporarily enforces the legacy five-tick minimum against TCon 3's 0.1 minimum launch-power gate, then restores the actual legacy projectile velocity. Legacy fletching spread is calculated against the expected old launch speed before the bow's final velocity correction.

The source's `damagePotential() = 0.7` helper has no direct TCon 3 tool-stat equivalent and remains a tooltip/metadata parity item; it is not treated as combat damage. Source-level stat, model, recipe, movement, and material mapping is implemented. Resource loading, five-tick release behavior, movement, repair, ammo accounting, durability, and combat parity still require runtime verification.

## Legacy arrow shaft stats: quiver capacity

The 1.12 `ArrowShaftMaterialStats` stores a durability multiplier and bonus ammo. For the standard TCon 2 Arrow, `ProjectileCore` uses ten durability per arrow. The source calculation runs in this order:

1. Start with the head's durability (one head on the old Arrow).
2. Multiply by the fletching durability modifier and round.
3. Multiply by the shaft modifier and round.
4. Add `bonusAmmo × 10`, then clamp the result to at least one durability.
5. Convert to ammunition capacity with integer division by 10.

TinkPort restores the shaft values and target material mappings:

| TCon 2 shaft | TCon 3 material | Durability multiplier | Bonus ammo |
|---|---|---:|---:|
| Wood | `tconstruct:wood` | 1.00 | 0 |
| Bone | `tconstruct:bone` | 0.90 | 5 |
| Blaze | `tconstruct:blaze` | 0.80 | 3 |
| Reed | `tconstruct:bamboo` | 1.50 | 20 |
| Ice | `tconstruct:ice` | 0.95 | 0 |
| End Rod | `tconstruct:end_rod` | 0.70 | 1 |

The missing TCon 3 `arrow_shaft` stat was added to Ice. Each shaft's explicit `arrow_shaft` trait list carries forward the corresponding TCon 3 ammo traits while adding its legacy behavior and the capacity modifier. In particular, Wood retains Economical plus legacy Ecological; Bone retains Spike and legacy Splitting while restoring Fractured; Blaze retains Fiery and legacy Hovering; Bamboo retains Woodwind and legacy Breakable; Ice retains modern and legacy Freezing; End Rod retains Hover and legacy Endspeed.

TCon 3 stores arrows as individual modifiable projectile items rather than TCon 2's durability-backed quiver. The `legacy_bow_stats` hook intercepts arrow ammunition on both the mapped four-part Longbow and restored three-part Shortbow. It stores shots-used on the inventory arrow stack, decrements the stack only when one quiver's computed capacity is exhausted, and clears the counter on the projectile copy before it can be recovered as a fresh arrow. TCon 3's three-part Crossbow remains on its own native ammo path.

For complete legacy arrow combinations, the shaft adapter computes the old head → fletching → shaft → bonus-ammo order and writes the resulting capacity into the ammo tool's durability stat. Feather and Leaves plus the Blue/Orange/Purple slime-leaf material mappings are supported. The minimum-one target durability stat means an old material combination that calculated zero ammunition is clamped to one shot. Item-stack, projectile recovery, multishot, and runtime behavior still need in-game verification.


## Legacy Arrow head projectile damage

The pinned 1.12 `Arrow.buildTagData` reads the Arrow head's `HeadMaterialStats`, calls `ProjectileNBT.head(head)`, and then adds exactly 2 to the projectile's attack stat. For the standard one-head Arrow, the final projectile damage stat is therefore `HeadMaterialStats.attack + 2`. It is separate from the Longbow's `BowMaterialStats.bonusDamage`.

TCon 3's `ToolStats.PROJECTILE_DAMAGE` has a default value of 2 and is the stat passed to `ModifiableArrow.setBaseDamage`. TinkPort's `legacy_arrow_head` adapter sets this stat to the old head attack plus 2, and only runs for `ModifiableArrowItem` tools.

The mapping covers all 27 head materials from the pinned 1.12 `TinkerMaterials.registerToolMaterialStats` source: Wood, Stone, Flint, Cactus, Bone, Obsidian, Prismarine, Endstone, Paper, Sponge, Firewood, Green Slime, Blue Slime, Knightslime, Magmaslime, Netherrack, Cobalt, Ardite, Manyullyn, Iron, Pig Iron, Copper, Bronze, Lead, Silver, Electrum, and Steel. The TCon 3 arrowhead stat is added to any mapped material that did not previously expose it, allowing the material to occupy the arrowhead part. Each arrowhead trait overlay retains its effective ammo trait list and appends the adapter.

This is a source-level stat mapping only. Arrowhead material assembly, projectile damage after enchantments/modifiers, mixed third-party head materials, and in-game combat parity remain unverified.

**Slime-leaf acquisition recipes:** `tinkport:recipes/tools/materials/slimeleaf_blue` accepts `tconstruct:sky_slime_leaves` for `tconstruct:skyslime`, and `slimeleaf_purple` accepts `tconstruct:ender_slime_leaves` for `tconstruct:enderslime`; both use `needed: 1`, `value: 1`. No Ichor-foliage recipe is added because the corresponding modern feature is deprecated and not naturally placed; the existing Ichor crystal recipe is the valid Orange material source.

**Legacy slime foliage implementation:** three leaf blocks and three saplings have been registered, with tinted block/item models, leaf and sapling loot tables, 1:1 material recipes, and configured/placed tree features. The old metadata values become registry IDs in 1.20.1. Blue/Orange/Purple leaves use Sky/Ichor/Ender tint palettes; Blue/Purple/Orange trees use Skyroot/Enderbark/Bloodshroom logs. This is a structural port, not an exact trunk-material port. Worldgen and random-tick behavior remain runtime verification items.

**Natural crossed-colour island tree placement:** Purple trees are added to Sky/Earth slime-island candidate biomes; Blue trees are added to Ender-island candidate biomes. Both placed features have a `tconstruct:slimy_soil` block-predicate at offset `[0,-1,0]` after the world-surface heightmap. The natural copies use `planted:false`; sapling-growth copies retain `planted:true`. Orange/Blood placement is intentionally not added until the feature can locate the Nether island surface rather than the Nether roof. Current density (`rarity_filter` chance 2) is an approximation of the old three attempts per island and needs in-game tuning.

**Orange/Magma natural tree placement:** a separate placed feature starts at absolute Y=127 in Blood-island candidate biomes and uses `environment_scan` direction `down`, maximum 128 steps, an always-true pass-through condition, and a target condition requiring `tconstruct:slimy_soil` at offset `[0,-1,0]`. This avoids selecting the Nether roof and finds the island surface column. The feature density remains an approximation of the old three attempts per island; runtime testing is required to verify the scan's cost and resulting distribution.
