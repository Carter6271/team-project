package entity;

import entity.characters.Monster;
import entity.characters.Stats;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class SavedFloorTest {

    /** Builds the same small floor every time, like the seeded generator does. */
    private static Dungeon newFloor() {
        Room landing = new Room("Landing", "Start.");
        Room den = new Room("Den", "Smells bad.");
        landing.connect(Direction.EAST, den);
        landing.addItem(new Item("Potion of Healing", "Heals.", ItemType.POTION, 8));
        den.addItem(new Item("Longsword", "+2 attack.", ItemType.WEAPON, 2));
        den.addItem(new Item("Shield", "+1 AC.", ItemType.ARMOR, 1));
        den.setMonster(new Monster("Goblin", "goblin", 7, 15, new Stats(8, 14, 10, 10, 8, 8)));
        return new Dungeon(2, Arrays.asList(landing, den), landing);
    }

    @Test
    void pickedUpItemsAndBeatenMonstersStayGone() {
        Dungeon played = newFloor();
        Room den = played.getRooms().get(1);
        den.removeItem(den.findItem("Longsword"));   // picked up
        den.setMonster(null);                         // beaten
        played.setCurrentRoom(den);

        SavedFloor saved = SavedFloor.of(played);
        Dungeon reloaded = newFloor();
        assertTrue(saved.applyTo(reloaded));

        Room reloadedDen = reloaded.getRooms().get(1);
        assertSame(reloadedDen, reloaded.getCurrentRoom());
        assertNull(reloadedDen.findItem("Longsword"));
        assertNotNull(reloadedDen.findItem("Shield"));
        assertFalse(reloadedDen.monsterPresent());
        assertNotNull(reloaded.getRooms().get(0).findItem("Potion of Healing"));
    }

    @Test
    void differentFloorIsLeftAlone() {
        SavedFloor saved = new SavedFloor(3, 1, Arrays.asList());
        Dungeon floor = newFloor();
        assertFalse(saved.applyTo(floor));
        assertEquals(1, floor.getRooms().get(0).getItems().size());
    }
}
