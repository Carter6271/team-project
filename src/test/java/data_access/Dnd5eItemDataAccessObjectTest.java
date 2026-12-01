package data_access;

import entity.Item;
import entity.ItemType;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Tests the API JSON parsing with sample responses shaped like the real D&D 5e API,
 * so no internet is needed.
 */
class Dnd5eItemDataAccessObjectTest {

    @Test
    void parsesMagicPotion() {
        JSONObject json = new JSONObject("{"
                + "\"name\": \"Potion of Healing\","
                + "\"equipment_category\": {\"index\": \"potion\", \"name\": \"Potion\"},"
                + "\"rarity\": {\"name\": \"Common\"},"
                + "\"desc\": [\"Potion, common\", \"You regain 2d4 + 2 hit points.\"]"
                + "}");
        Item item = Dnd5eItemDataAccessObject.parseMagicItem(json);
        assertEquals("Potion of Healing", item.getName());
        assertEquals(ItemType.POTION, item.getType());
        // The category line "Potion, common" is skipped.
        assertEquals("You regain 2d4 + 2 hit points.", item.getDescription());
        assertEquals(2, item.getValue());
    }

    @Test
    void parsesMagicWeaponAndJoinsParagraphs() {
        JSONObject json = new JSONObject("{"
                + "\"name\": \"Dragon Slayer\","
                + "\"equipment_category\": {\"index\": \"weapon\", \"name\": \"Weapon\"},"
                + "\"rarity\": {\"name\": \"Rare\"},"
                + "\"desc\": [\"Weapon (any sword), rare\", \"A +1 bonus.\", \"Extra 3d6 to dragons.\"]"
                + "}");
        Item item = Dnd5eItemDataAccessObject.parseMagicItem(json);
        assertEquals(ItemType.WEAPON, item.getType());
        assertEquals("A +1 bonus. Extra 3d6 to dragons.", item.getDescription());
        assertEquals(6, item.getValue());
    }

    @Test
    void parsesWeaponEquipment() {
        JSONObject json = new JSONObject("{"
                + "\"name\": \"Longsword\","
                + "\"equipment_category\": {\"index\": \"weapon\", \"name\": \"Weapon\"},"
                + "\"weapon_category\": \"Martial\", \"weapon_range\": \"Melee\","
                + "\"damage\": {\"damage_dice\": \"1d8\", \"damage_type\": {\"name\": \"Slashing\"}},"
                + "\"desc\": []"
                + "}");
        Item item = Dnd5eItemDataAccessObject.parseEquipment(json);
        assertEquals("Longsword", item.getName());
        assertEquals(ItemType.WEAPON, item.getType());
        assertEquals("Martial melee weapon. Damage: 1d8 slashing.", item.getDescription());
        // 1d8 averages 4.5, rounded up to 5.
        assertEquals(5, item.getValue());
    }

    @Test
    void parsesBodyArmor() {
        JSONObject json = new JSONObject("{"
                + "\"name\": \"Chain Mail\","
                + "\"equipment_category\": {\"index\": \"armor\", \"name\": \"Armor\"},"
                + "\"armor_category\": \"Heavy\", \"armor_class\": {\"base\": 16}"
                + "}");
        Item item = Dnd5eItemDataAccessObject.parseEquipment(json);
        assertEquals(ItemType.ARMOR, item.getType());
        assertEquals("Heavy armor. Sets your Armor Class to 16.", item.getDescription());
        // Armor Class 16 is 6 more than an unarmored 10.
        assertEquals(6, item.getValue());
    }

    @Test
    void parsesShield() {
        JSONObject json = new JSONObject("{"
                + "\"name\": \"Shield\","
                + "\"equipment_category\": {\"index\": \"armor\", \"name\": \"Armor\"},"
                + "\"armor_category\": \"Shield\", \"armor_class\": {\"base\": 2}"
                + "}");
        Item item = Dnd5eItemDataAccessObject.parseEquipment(json);
        assertEquals(ItemType.ARMOR, item.getType());
        assertEquals(2, item.getValue());
    }

    @Test
    void helperMappings() {
        assertEquals(ItemType.ARMOR, Dnd5eItemDataAccessObject.typeFor("Wondrous Items"));
        assertEquals(10, Dnd5eItemDataAccessObject.powerForRarity("Legendary"));
        assertEquals(3, Dnd5eItemDataAccessObject.powerForRarity("Varies"));
        assertEquals(7, Dnd5eItemDataAccessObject.averageRoll("2d6"));
        assertEquals(4, Dnd5eItemDataAccessObject.averageRoll("1d4+1"));
        assertEquals(0, Dnd5eItemDataAccessObject.averageRoll("not dice"));
    }

    @Test
    void parsesCategoryList() {
        JSONObject json = new JSONObject("{\"equipment\": ["
                + "{\"index\": \"club\", \"url\": \"/api/2014/equipment/club\"},"
                + "{\"index\": \"flame-tongue\", \"url\": \"/api/2014/magic-items/flame-tongue\"},"
                + "{\"index\": \"odd\", \"url\": \"/api/2014/spells/odd\"}"
                + "]}");
        // Spells (or anything that isn't equipment or a magic item) are skipped.
        assertEquals(Arrays.asList("equipment/club", "magic-items/flame-tongue"),
                Dnd5eItemDataAccessObject.parseCategoryList(json));
    }

    @Test
    void findsFirstVariant() {
        JSONObject parent = new JSONObject("{\"variants\": ["
                + "{\"index\": \"potion-of-giant-strength-hill\"},"
                + "{\"index\": \"potion-of-giant-strength-frost\"}]}");
        assertEquals("potion-of-giant-strength-hill", Dnd5eItemDataAccessObject.firstVariant(parent));
        assertNull(Dnd5eItemDataAccessObject.firstVariant(new JSONObject("{\"variants\": []}")));
    }
}
