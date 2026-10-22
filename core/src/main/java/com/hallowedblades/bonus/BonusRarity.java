package com.hallowedblades.bonus;

/**
 * Category of a bonus and its chance to appear in each proposed slot.
 */
public enum BonusRarity {
    /** Stat bonuses: damage, defense, health, cooldowns, instant heal. */
    STAT(0.8f),
    /** Special bonuses: life steal, execution, second chance. */
    SPECIAL(0.2f);

    private final float chance;

    BonusRarity(float chance) {
        this.chance = chance;
    }

    /**
     * Returns the probability, between 0 and 1, that a proposed bonus is of this category.
     *
     * @return the probability, between 0 and 1, that a proposed bonus is of this category
     */
    public float getChance() {
        return chance;
    }
}
