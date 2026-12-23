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
