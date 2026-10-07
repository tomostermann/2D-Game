package com.hallowedblades.entities.effects;

/**
 * Kinds of temporary effects. The magnitude of a {@link StatusEffect} is read as follows.
 */
public enum StatusEffectType {
    /** Movement speed multiplied by (1 - magnitude). Shurikens, spider webs. */
    SLOW,
    /** Defense multiplied by (1 - magnitude). Shurikens. */
    DEFENSE_DOWN,
    /** Defense multiplied by (1 + magnitude). Whirlwind shield (magnitude 0.25 = 125 %). */
    SHIELD,
    /** Enemies ignore the character. Magnitude unused. Shuriken circle. */
    INVISIBLE
}
