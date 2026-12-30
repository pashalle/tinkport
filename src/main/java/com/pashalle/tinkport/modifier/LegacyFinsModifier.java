package com.pashalle.tinkport.modifier;

import slimeknights.tconstruct.library.modifiers.Modifier;

/**
 * Identity for the legacy Fins data-driven stat module.
 * The module raises WATER_INERTIA directly; no tick hook is needed because
 * TCon 3's modifiable arrows and thrown-ammo entities read that stat during
 * projectile creation and apply it on every water-movement tick.
 */
public final class LegacyFinsModifier extends Modifier {
}
