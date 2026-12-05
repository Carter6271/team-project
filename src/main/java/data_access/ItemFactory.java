package data_access;

import entity.Item;
import entity.ItemType;

import java.util.Random;

import static java.lang.Math.max;

/**
 * Gives items their game effect: a small random bonus and a short description.
 *
 * <p>The API decides an item's name and type (e.g. "Longsword", a weapon); this class
 * decides what it does in our game, so every item follows the same simple rules:</p>
 * <ul>
 *   <li>Weapon: +1 to +3 attack while carried.</li>
 *   <li>Armor: +1 to +3 Armor Class while carried.</li>
 *   <li>Potion: used in combat. Half restore 5 to 10 HP; the other half give +1 to +3
 *       to a random stat until the fight ends.</li>
 * </ul>
 */
public final class ItemFactory {
    /** Smallest weapon, armor or stat bonus. */
    static final int MIN_BONUS = 1;
    /** Largest weapon, armor or stat bonus. */
    static final int MAX_BONUS = 3;
    /** Smallest amount a healing potion restores. */
    static final int MIN_HEAL = 5;
    /** Largest amount a healing potion restores. */
    static final int MAX_HEAL = 10;

    /** The stats a potion can boost (same names as the Stats entity). */
    static final String[] BOOSTABLE_STATS = {
        "Strength", "Dexterity", "Constitution", "Intelligence", "Wisdom", "Charisma",
    };

    /** Only static methods, so this class is never instantiated. */
    private ItemFactory() {
    }

    /**
     * Makes a copy of an item with a random effect and a short description.
     * The name and type are kept; the old description and value are replaced.
     * Negative returned bonus value denotes alternate item effect
     *
     * @param base   an item from the API or a fallback; only its name and type are used
     * @param random source of random numbers (seeded in tests and demos)
     * @return the item with its game effect
     */
    public static Item withRandomEffect(Item base, Random random) {
        String name = base.getName();
        switch (base.getType()) {
            case WEAPON: {
                int bonus = between(random, MIN_BONUS, MAX_BONUS);
                if (random.nextBoolean()) {
                    bonus = max(1, bonus - 1);
                    return new Item(name,
                            "+" + bonus + " to attack rolls while you carry it.",
                            ItemType.WEAPON, bonus);
                } else {
                    return new Item(name, "+" + bonus + " to damage while you carry it.", ItemType.WEAPON, -1 * bonus);
                }
            }
            case ARMOR: {
                int bonus = between(random, MIN_BONUS, MAX_BONUS);
                if (random.nextBoolean()){
                    bonus = max(1, bonus - 1);
                    return new Item(name, "+" + bonus + " to Armor Class while you carry it.", ItemType.ARMOR, bonus);
                } else {
                    return new Item(name,
                            "-" + bonus + " to damage taken while you carry it.", ItemType.ARMOR, -1 * bonus);
                }
            }
            default: {
                if (random.nextBoolean()) {
                    int heal = between(random, MIN_HEAL, MAX_HEAL);
                    return new Item(name, "Use in combat to restore " + heal + " HP.", ItemType.POTION, heal);
                }
                String stat = BOOSTABLE_STATS[random.nextInt(BOOSTABLE_STATS.length)];
                int bonus = between(random, MIN_BONUS, MAX_BONUS);
                return new Item(name, "Use in combat for +" + bonus + " " + stat + " until the fight ends.",
                        ItemType.POTION, bonus, stat);
            }
        }
    }

    /**
     * A random whole number from low to high, including both ends.
     *
     * @param random source of random numbers
     * @param low    smallest possible result
     * @param high   largest possible result
     * @return a number from low to high
     */
    private static int between(Random random, int low, int high) {
        return low + random.nextInt(high - low + 1);
    }
}
