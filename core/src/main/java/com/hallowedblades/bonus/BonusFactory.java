package com.hallowedblades.bonus;

import com.hallowedblades.entities.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

/**
 * Creates the bonuses proposed after a camp (Factory pattern).
 *
 * <p>The two pools are given from outside, so stat bonuses and special bonuses can be written
 * separately without touching this class. The random generator is also given so tests can use a
 * fixed seed.</p>
 */
public class BonusFactory {

    private final List<Supplier<Bonus>> statPool;
    private final List<Supplier<Bonus>> specialPool;
    private final Random random;

    /**
     * Creates the factory.
     *
     * @param statPool    constructors of the stat bonuses ({@code DamageBonus::new}...)
     * @param specialPool constructors of the special bonuses ({@code LifeSteal::new}...)
     * @param random      random generator
     */
    public BonusFactory(List<Supplier<Bonus>> statPool, List<Supplier<Bonus>> specialPool, Random random) {
        this.statPool = new ArrayList<>(statPool);
        this.specialPool = new ArrayList<>(specialPool);
        this.random = random;
    }

    /**
     * Draws the bonuses proposed to the player: each slot is a stat bonus with
     * {@link BonusRarity#STAT} chance, otherwise a special one. Specials already owned by the
     * player are not proposed again.
     *
     * @param count  number of bonuses to propose (3 in the game)
     * @param player player who will choose
     * @return the proposed bonuses
     */
    public List<Bonus> rollChoices(int count, Player player) {
        // TODO feat/bonus-system
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** @return the stat bonus constructors */
    protected List<Supplier<Bonus>> getStatPool() {
        return statPool;
    }

    /** @return the special bonus constructors */
    protected List<Supplier<Bonus>> getSpecialPool() {
        return specialPool;
    }

    /** @return the random generator */
    protected Random getRandom() {
        return random;
    }
}
