package data_access;

import entity.Dungeon;
import entity.Item;
import entity.ItemType;
import entity.Room;
import entity.characters.CharacterClass;
import entity.characters.Monster;
import entity.characters.Race;
import entity.characters.Stats;
import org.junit.jupiter.api.Test;
import use_case.CatalogGateway;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests that DungeonFactory fills rooms from its sources, and falls back to
 * hard-coded contents when the sources fail. Uses fake sources, so no internet.
 */
class DungeonFactoryTest {

    /** A fake monster source that returns the given monster, or throws if it's null. */
    private static CatalogGateway monsterSource(Monster monster) {
        return new CatalogGateway() {
            @Override
            public List<Race> getRaces() {
                return Collections.emptyList();
            }

            @Override
            public List<CharacterClass> getClasses() {
                return Collections.emptyList();
            }

            @Override
            public List<Monster> getMonsters() {
                return Collections.emptyList();
            }

            @Override
            public Monster getMonster(String index) {
                if (monster == null) {
                    throw new IllegalStateException("API unavailable");
                }
                return monster;
            }
        };
    }

    /** Finds a room on the floor by name. */
    private static Room room(Dungeon dungeon, String name) {
        for (Room room : dungeon.getRooms()) {
            if (room.getName().equals(name)) {
                return room;
            }
        }
        throw new AssertionError("No room called " + name);
    }

    @Test
    void usesItemsAndMonsterFromSources() {
        Item apiPotion = new Item("API Potion", "From the API.", ItemType.POTION, 9);
        Monster apiGoblin = new Monster("API Goblin", "goblin", 7, 15, new Stats(8, 14, 10, 10, 8, 8));

        Dungeon dungeon = DungeonFactory.createFloorOne(
                (category, index) -> "potion-of-healing-common".equals(index) ? apiPotion : null,
                monsterSource(apiGoblin));

        Item potion = dungeon.getCurrentRoom().getItems().get(0);
        assertEquals(ItemType.POTION, potion.getType());
        assertEquals("Healing potion", potion.getName());
        assertEquals("API Goblin", room(dungeon, "Goblin Den").getMonster().getName());
    }

    @Test
    void asksForTheRightCategories() {
        StringBuilder requests = new StringBuilder();
        DungeonFactory.createFloorOne((category, index) -> {
            requests.append(category).append('/').append(index).append(' ');
            return null;
        }, monsterSource(null));

        assertTrue(requests.toString().contains("magic-items/potion-of-healing-common"));
        assertTrue(requests.toString().contains("equipment/longsword"));
        assertTrue(requests.toString().contains("equipment/chain-mail"));
        assertTrue(requests.toString().contains("magic-items/dragon-slayer"));
    }

    @Test
    void fallsBackWhenSourcesFail() {
        Dungeon dungeon = DungeonFactory.createFloorOne((category, index) -> null, monsterSource(null));

        int totalItems = 0;
        for (Room room : dungeon.getRooms()) {
            totalItems += room.getItems().size();
        }
        assertEquals(6, totalItems);
        assertTrue(dungeon.getCurrentRoom().getItems().stream()
                .anyMatch(item -> item.getType() == ItemType.POTION));

        Monster goblin = room(dungeon, "Goblin Den").getMonster();
        assertEquals("Goblin", goblin.getName());
        assertTrue(goblin.isAlive());
    }

    @Test
    void libraryHasStairsDown() {
        Dungeon dungeon = DungeonFactory.createFloorOne((category, index) -> null, monsterSource(null));
        assertTrue(room(dungeon, "Library").hasStairsDown());
        assertTrue(!dungeon.getCurrentRoom().hasStairsDown());
    }
}
