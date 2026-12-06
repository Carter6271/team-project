package data_access;

import entity.Item;
import entity.ItemType;
import entity.SavedFloor;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileSaveDataAccessObjectTest {

    private static File tempFile() throws IOException {
        File file = File.createTempFile("saves", ".csv");
        file.deleteOnExit();
        return file;
    }

    @Test
    void inventoryIsStillThereAfterReopeningTheFile() throws IOException {
        File file = tempFile();
        List<Item> items = Arrays.asList(
                new Item("Longsword", "+2 attack while you carry it.", ItemType.WEAPON, 2),
                // Commas, ";" and "|" in the text must not break the CSV.
                new Item("Odd, Potion; of | Things", "Use in combat for +3 Strength, until the fight ends.",
                        ItemType.POTION, 3, "Strength"),
                new Item("Potion of Healing", "Use in combat to restore 8 HP.", ItemType.POTION, 8));

        new FileSaveDataAccessObject(file.getPath()).saveGame("emily", 2, "Dwarf", "Fighter", 36, items, null);
        // A new object reads the file from disk, like the next time the game starts.
        List<Item> loaded = new FileSaveDataAccessObject(file.getPath()).getInventory("emily");

        assertEquals(3, loaded.size());
        assertEquals("Longsword", loaded.get(0).getName());
        assertEquals(ItemType.WEAPON, loaded.get(0).getType());
        assertEquals(2, loaded.get(0).getValue());
        assertNull(loaded.get(0).getEffectStat());
        assertEquals("Odd, Potion; of | Things", loaded.get(1).getName());
        assertEquals("Use in combat for +3 Strength, until the fight ends.", loaded.get(1).getDescription());
        assertEquals("Strength", loaded.get(1).getEffectStat());
        assertTrue(loaded.get(2).isHealingPotion());
    }

    @Test
    void emptyInventoryLoadsAsEmpty() throws IOException {
        File file = tempFile();
        new FileSaveDataAccessObject(file.getPath())
                .saveGame("val", 4, "Elf", "Wizard", 12, Collections.emptyList(), null);

        FileSaveDataAccessObject reopened = new FileSaveDataAccessObject(file.getPath());
        assertTrue(reopened.getInventory("val").isEmpty());
        assertEquals(4, reopened.getDeepestFloor("val"));
    }

    @Test
    void oldSaveFileWithoutInventoryStillLoads() throws IOException {
        File file = tempFile();
        Files.write(file.toPath(),
                "username,deepestFloor,race,class,health\ncarter,9,Half-Orc,Barbarian,0\n"
                        .getBytes(StandardCharsets.UTF_8));

        FileSaveDataAccessObject dao = new FileSaveDataAccessObject(file.getPath());
        assertEquals(9, dao.getDeepestFloor("carter"));
        assertTrue(dao.getInventory("carter").isEmpty());
    }

    @Test
    void floorStateIsStillThereAfterReopeningTheFile() throws IOException {
        File file = tempFile();
        SavedFloor floor = new SavedFloor(2, 1, Arrays.asList(
                new SavedFloor.SavedRoom("Stair Landing", false, Collections.emptyList()),
                new SavedFloor.SavedRoom("Old Kitchen", true, Arrays.asList("Potion of Healing", "Odd; name|x"))));

        new FileSaveDataAccessObject(file.getPath())
                .saveGame("emily", 5, "Dwarf", "Fighter", 36, Collections.emptyList(), floor);
        SavedFloor loaded = new FileSaveDataAccessObject(file.getPath()).getFloorState("emily");

        assertEquals(2, loaded.getFloorNumber());
        assertEquals(1, loaded.getCurrentRoomIndex());
        assertEquals(2, loaded.getRooms().size());
        assertTrue(loaded.getRooms().get(0).getItemNames().isEmpty());
        assertFalse(loaded.getRooms().get(0).isMonsterPresent());
        assertEquals("Old Kitchen", loaded.getRooms().get(1).getName());
        assertTrue(loaded.getRooms().get(1).isMonsterPresent());
        assertEquals(Arrays.asList("Potion of Healing", "Odd; name|x"), loaded.getRooms().get(1).getItemNames());
    }

    @Test
    void deletingCharacterSaveKeepsLeaderboardScoreAfterReopening() throws IOException {
        File file = tempFile();
        FileSaveDataAccessObject dao = new FileSaveDataAccessObject(file.getPath());
        dao.saveGame("emily", 6, "Dwarf", "Fighter", 0,
                Collections.singletonList(new Item("Potion", "", ItemType.POTION, 5)), null);

        dao.deleteCharacterSave("emily");
        FileSaveDataAccessObject reopened = new FileSaveDataAccessObject(file.getPath());

        assertFalse(reopened.hasSave("emily"));
        assertTrue(reopened.hasLeaderboardEntry("emily"));
        assertEquals(6, reopened.getDeepestFloor("emily"));
        assertEquals("emily", reopened.getAllEntries().get(0).getUsername());
        assertEquals(6, reopened.getAllEntries().get(0).getDeepestFloor());
        assertTrue(reopened.getInventory("emily").isEmpty());
        assertNull(reopened.getFloorState("emily"));
    }
}
