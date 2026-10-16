package com.hallowedblades.bonus;

import com.hallowedblades.entities.player.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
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
        List<Bonus> choices = new ArrayList<>();
        Set<Class<?>> alreadyChosen = new HashSet<>();
        while (choices.size() < count) {
            boolean special = random.nextFloat() < BonusRarity.SPECIAL.getChance();
            Bonus bonus = pick(special ? specialPool : statPool, player, alreadyChosen);
            if (bonus == null) {
                bonus = pick(special ? statPool : specialPool, player, alreadyChosen);
            }
            if (bonus == null) {
                break;
            }
            choices.add(bonus);
            alreadyChosen.add(bonus.getClass());
        }
        return choices;
    }

    private Bonus pick(List<Supplier<Bonus>> pool, Player player, Set<Class<?>> alreadyChosen) {
        List<Bonus> candidates = new ArrayList<>();
        for (Supplier<Bonus> supplier : pool) {
            Bonus bonus = supplier.get();
            if (!alreadyChosen.contains(bonus.getClass()) && bonus.canBeOfferedTo(player)) {
                candidates.add(bonus);
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(random.nextInt(candidates.size()));
    }

    /**
     * Creates the factory with every bonus of the game: the 4 stat bonuses and the heal on one
     * side, the 3 special bonuses on the other.
     *
     * @param random random generator (give a seed in the tests)
     * @return the factory used by the game
     */
    public static BonusFactory createDefault(Random random) {
        return new BonusFactory(
            List.of(DamageBonus::new, DefenseBonus::new, HealthBonus::new, CooldownBonus::new, HealBonus::new),
            List.of(LifeSteal::new, Execution::new, SecondChance::new),
            random);
    }

    /**
     * Returns the stat bonus constructors.
     *
     * @return the stat bonus constructors
     */
    protected List<Supplier<Bonus>> getStatPool() {
        return statPool;
    }

    /**
     * Returns the special bonus constructors.
     *
     * @return the special bonus constructors
     */
    protected List<Supplier<Bonus>> getSpecialPool() {
        return specialPool;
    }

    /**
     * Returns the random generator.
     *
     * @return the random generator
     */
    protected Random getRandom() {
        return random;
    }
}
