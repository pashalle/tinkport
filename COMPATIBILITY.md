# Embossment compatibility

Tinkers' Construct 2 used reciprocal `canApplyTogether` calls for material traits, modifiers, and enchantments. Tinkers' Construct 3 no longer exposes that pairwise API. TinkPort therefore uses TCon 3's modifier and enchantment tag systems for the compatibility rules that cannot be queried through the new API.

## Compatibility data tags

- `tinkport:embossment_forbidden_traits`: traits which must not be applied through embossment.
- `tinkport:embossment_conflicts/<trait namespace>/<trait path>`: modifiers that cannot coexist with the named embossed trait.
- `tinkport:embossment_forbidden_enchantments`: enchantments that cannot coexist with any embossment trait.
- `tinkport:embossment_enchantment_conflicts/<trait namespace>/<trait path>`: enchantments that cannot coexist with the named embossed trait.

Modifier tags belong under `data/<namespace>/tinkering/tags/modifiers/`. Enchantment tags belong under `data/<namespace>/tags/enchantments/`.

TinkPort's initial tag is deliberately empty rather than guessing at compatibility rules that no longer exist in the target API. As legacy traits and their old `canApplyTogether` implementations are ported, their known incompatibilities should be added here and regression-tested. Modpack authors can also extend these tags with datapacks.

The initial embossment recipe maps the old green, blue, and magma slime crystals to TCon 3's earth, sky, and ichor slime crystals respectively. This mapping reflects the closest colour/type equivalents in the two versions, not an assertion that the slime systems are otherwise identical.


## Fortify tier compatibility

The 1.12 Fortify modifier directly assigned the selected sharpening-kit material's harvest level and removed earlier material-specific Fortify variants. TCon 3 has no Sharpening Kit and its `ToolTierStat.update` combines tiers using the maximum. TinkPort therefore uses a material-bearing Repair Kit with `HeadMaterialStats`, stores one selected material in persistent tool data, and contributes its harvest tier through the tool-stat hook. Reapplying replaces the stored selection, but the effective harvest tier cannot be reduced below a higher tier from the tool's base materials or other modifiers.

## AOE expansion compatibility

The old 1.12 `harvest_width` and `harvest_height` modifiers were separate markers. ToolEvents interpreted them differently for pickaxe/hatchet/shovel/kama, mattock, and larger AOE tools. TCon 3's `expanded` modifier is a combined expansion counter interpreted by each tool's AOE iterator. It is not a one-to-one replacement, so TinkPort does not currently alias either old modifier to `expanded`.


## Beheading / Severing compatibility

TCon 3's `severing` modifier and its entity-specific recipes replace most of TCon 2's `ModBeheading` functionality. Its `player_beheading` recipe already creates a player head with the player's skin profile.

TCon 2 additionally hooked `LivingDeathEvent` for the case where `keepInventory` prevented the ordinary drops event from running. TinkPort restores that narrow behavior through `BeheadingCompatibilityEvents`, only when `keepInventory` is enabled. It uses the existing TCon 3 player-head recipe and the legacy 10%-per-level roll, without a looting bonus. The event ordering and projectile resolution still require runtime testing.


## Shulking name conflict

TCon 3's `tconstruct:shulking` is a defense-slot armor modifier: it grants damage protection while crouching and reduces attack damage while crouching. TCon 2's `ModShulking` was instead an offensive hit effect applying Levitation I. TinkPort does not replace the TCon 3 modifier; the old effect is registered separately as `tinkport:legacy_shulking`. It uses the legacy 50-popped-chorus-fruit incremental recipe, one upgrade slot, and the old `progress / 2 + 10` tick duration.


## Legacy modifier-slot accounting

TCon 2's `ModifierAspect.freeModifier` is an aspect that consumes an available free modifier slot; it does not make a modifier slotless. The source `ModifierTrait` constructor adds this aspect whenever `countPerLevel == 0`. Therefore:

- Webbed (`maxLevel=3,countPerLevel=0`): one slot per applied level.
- Mending Moss (`maxLevel=3,countPerLevel=0`): one slot per applied level.
- Shulking (`maxLevel=1,countPerLevel=50`): its `MultiAspect` consumes one slot when the 50-item threshold is reached.
- Fortify and Embossment use no `freeModifier` aspect and remain slotless.

The Webbed and Mending Moss TinkPort recipes declare one `upgrades` slot for each application, correcting the initial slotless recipe declarations.
