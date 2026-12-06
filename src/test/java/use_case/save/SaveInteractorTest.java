package use_case.save;

import entity.Item;
import entity.ItemType;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SaveInteractorTest {

    // Fake storage: keeps everything in HashMaps instead of a file.
    private static class InMemorySaveDataAccess implements SaveDataAccessInterface {
        final Map<String, Integer> floors = new HashMap<>();
        final Map<String, String> races = new HashMap<>();
        final Map<String, String> classes = new HashMap<>();
        final Map<String, Integer> healths = new HashMap<>();
        final Map<String, List<Item>> inventories = new HashMap<>();

        @Override
        public boolean hasSave(String username) {
            return races.containsKey(username) && classes.containsKey(username) && healths.containsKey(username);
        }

        @Override
        public boolean hasLeaderboardEntry(String username) {
            return floors.containsKey(username);
        }

        @Override
        public int getDeepestFloor(String username) {
            return floors.get(username);
        }

        @Override
        public void saveGame(String username, int floor, String raceName, String className, int health,
                             List<Item> inventory, entity.SavedFloor floorState) {
            inventories.put(username, inventory);
            floors.put(username, floor);
            races.put(username, raceName);
            classes.put(username, className);
            healths.put(username, health);
        }
    }

    // Fake presenter: just remembers what the interactor told it.
    private static class RecordingPresenter implements SaveOutputBoundary {
        SaveOutputData successData;
        String errorMessage;

        @Override
        public void prepareSuccessView(SaveOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }

    @Test
    void firstSaveStoresFloor() {
        InMemorySaveDataAccess dataAccess = new InMemorySaveDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        SaveInteractor interactor = new SaveInteractor(dataAccess, presenter);

        interactor.execute(new SaveInputData("darius", 3, "Elf", "Wizard", 20));

        assertNull(presenter.errorMessage);
        assertEquals(3, presenter.successData.getDeepestFloor());
        assertEquals(3, dataAccess.getDeepestFloor("darius"));
    }

    @Test
    void savesCharacterDetails() {
        InMemorySaveDataAccess dataAccess = new InMemorySaveDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        SaveInteractor interactor = new SaveInteractor(dataAccess, presenter);

        interactor.execute(new SaveInputData("darius", 3, "Elf", "Wizard", 20));

        assertEquals("Elf", dataAccess.races.get("darius"));
        assertEquals("Wizard", dataAccess.classes.get("darius"));
        assertEquals(20, dataAccess.healths.get("darius"));
    }

    @Test
    void lowerFloorKeepsDeepestButUpdatesHealth() {
        InMemorySaveDataAccess dataAccess = new InMemorySaveDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        SaveInteractor interactor = new SaveInteractor(dataAccess, presenter);

        interactor.execute(new SaveInputData("darius", 5, "Elf", "Wizard", 20));
        interactor.execute(new SaveInputData("darius", 2, "Elf", "Wizard", 8));

        // The best floor (5) is kept, but health is the latest value (8).
        assertEquals(5, dataAccess.getDeepestFloor("darius"));
        assertEquals(8, dataAccess.healths.get("darius"));
    }

    @Test
    void newCharacterSaveKeepsLeaderboardScoreFromDeletedCharacter() {
        InMemorySaveDataAccess dataAccess = new InMemorySaveDataAccess();
        dataAccess.floors.put("darius", 8);
        RecordingPresenter presenter = new RecordingPresenter();
        SaveInteractor interactor = new SaveInteractor(dataAccess, presenter);

        interactor.execute(new SaveInputData("darius", 2, "Elf", "Wizard", 20));

        assertEquals(8, dataAccess.getDeepestFloor("darius"));
        assertEquals(8, presenter.successData.getDeepestFloor());
        assertTrue(dataAccess.hasSave("darius"));
    }

    @Test
    void emptyUsernameFails() {
        InMemorySaveDataAccess dataAccess = new InMemorySaveDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        SaveInteractor interactor = new SaveInteractor(dataAccess, presenter);

        interactor.execute(new SaveInputData("", 3, "Elf", "Wizard", 20));

        assertNotNull(presenter.errorMessage);
        assertNull(presenter.successData);
        assertFalse(dataAccess.hasSave(""));
    }

    @Test
    void missingRaceFails() {
        InMemorySaveDataAccess dataAccess = new InMemorySaveDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        SaveInteractor interactor = new SaveInteractor(dataAccess, presenter);

        interactor.execute(new SaveInputData("darius", 3, "", "Wizard", 20));

        assertNotNull(presenter.errorMessage);
        assertFalse(dataAccess.hasSave("darius"));
    }

    @Test
    void saveStoresInventory() {
        InMemorySaveDataAccess dataAccess = new InMemorySaveDataAccess();
        SaveInteractor interactor = new SaveInteractor(dataAccess, new RecordingPresenter());
        List<Item> items = Arrays.asList(
                new Item("Longsword", "+2 attack while you carry it.", ItemType.WEAPON, 2),
                new Item("Potion of Heroism", "+1 Wisdom", ItemType.POTION, 1, "Wisdom"));

        interactor.execute(new SaveInputData("darius", 3, "Elf", "Wizard", 20, items));

        List<Item> saved = dataAccess.inventories.get("darius");
        assertEquals(2, saved.size());
        assertEquals("Longsword", saved.get(0).getName());
        assertEquals("Wisdom", saved.get(1).getEffectStat());
    }
}
