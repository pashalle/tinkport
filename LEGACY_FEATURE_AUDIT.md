## Legacy fletching stats: Feather and Leaves

The 1.12 `FletchingMaterialStats` stores an accuracy value and a durability multiplier. `ProjectileNBT.fletchings()` averages those values across the arrow's fletching parts, clamps accuracy to 0–1, and multiplies projectile durability by the averaged durability factor. Tinkers' Construct 2's Arrow uses one fletching part, so no averaging ambiguity applies to its normal recipe.

TinkPort restores the currently available equivalent materials:

- **Feather:** legacy accuracy 1.0; durability multiplier 1.0.
- **Leaves** (the TCon 3 equivalent of legacy Leaf): legacy accuracy 0.5; durability multiplier 1.5.

The new `legacy_fletching_feather` and `legacy_fletching_leaves` material traits preserve TCon 3's normal ammo-accuracy baseline and apply the old spread separately in the projectile-shot hook. TCon 2 adds a speed-dependent amount to the launcher's inaccuracy; TinkPort reads the active launcher's inaccuracy and the arrow's actual launch speed, then adds an independent Gaussian spread with the variance required to reproduce the legacy total spread. Feather adds no extra spread; Leaves increases it. Durability uses the legacy material multiplier.

The Leaves overlay explicitly retains TCon 3's native Cheap trait. The legacy blue, orange, and purple slime-leaf fletching materials are still absent from this port and need their material definitions, source items/world content, and matching fletching values restored separately. Exact durability rounding, dispenser/automation launches, and projectile accuracy in-game remain unverified.
