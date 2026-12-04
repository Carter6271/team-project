package data_access;

import entity.Item;
import entity.ItemType;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests that items get the simple effects and short descriptions we agreed on.
 * Uses many seeds so every random outcome gets checked.
 */
class ItemFactoryTest {

    private static final Item SWORD = new Item("Longsword", "A long API description...", ItemType.WEAPON, 99);
    private static final Item MAIL = new Item("Chain Mail", "A long API description...", ItemType.ARMOR, 99);
    private static final Item POTION = new Item("Potion of Healing", "A long API description...",
            ItemType.POTION, 99);

    @Test
    void weaponGivesSmallAttackBonus() {
        for (int seed = 0; seed < 100; seed++) {
            Item item = ItemFactory.withRandomEffect(SWORD, new Random(seed));
            assertEquals("Longsword", item.getName());
            assertEquals(ItemType.WEAPON, item.getType());
            assertTrue(item.getValue() >= 1 && item.getValue() <= 3, "bonus " + item.getValue());
            assertEquals("+" + item.getValue() + " attack while you carry it.", item.getDescription());
            assertNull(item.getEffectStat());
        }
    }

    @Test
    void armorGivesSmallArmorClassBonus() {
        for (int seed = 0; seed < 100; seed++) {
            Item item = ItemFactory.withRandomEffect(MAIL, new Random(seed));
            assertEquals(ItemType.ARMOR, item.getType());
            assertTrue(item.getValue() >= 1 && item.getValue() <= 3);
            assertEquals("+" + item.getValue() + " Armor Class while you carry it.", item.getDescription());
            assertNull(item.getEffectStat());
        }
    }

    @Test
    void potionsEitherHealOrBoostAStat() {
        boolean sawHeal = false;
        boolean sawBoost = false;
        // One Random for all potions, like the game uses. (New Randoms with seeds 0, 1, 2, ...
        // all give the same first coin flip, so they'd never show both kinds.)
        Random random = new Random(1);
        for (int i = 0; i < 100; i++) {
            Item item = ItemFactory.withRandomEffect(POTION, random);
            assertEquals(ItemType.POTION, item.getType());
            if (item.isHealingPotion()) {
                sawHeal = true;
                assertTrue(item.getValue() >= 5 && item.getValue() <= 10, "heal " + item.getValue());
                assertEquals("Use in combat to restore " + item.getValue() + " HP.", item.getDescription());
            }
            else {
                sawBoost = true;
                assertTrue(item.getValue() >= 1 && item.getValue() <= 3);
                assertTrue(Arrays.asList(ItemFactory.BOOSTABLE_STATS).contains(item.getEffectStat()));
                assertEquals("Use in combat for +" + item.getValue() + " " + item.getEffectStat()
                        + " until the fight ends.", item.getDescription());
            }
        }
        assertTrue(sawHeal, "some potions heal");
        assertTrue(sawBoost, "some potions boost a stat");
    }

    @Test
    void sameSeedGivesSameEffect() {
        Item first = ItemFactory.withRandomEffect(POTION, new Random(42));
        Item second = ItemFactory.withRandomEffect(POTION, new Random(42));
        assertEquals(first.getDescription(), second.getDescription());
    }
}
