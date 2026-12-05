package use_case.load;

import entity.Item;
import entity.SavedFloor;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LoadInteractorTest {

    private static class InMemoryLoadDataAccess implements LoadDataAccessInterface {
        private final Map<String, Integer> floors = new HashMap<>();
        private final Map<String, String> races = new HashMap<>();
        private final Map<String, String> classes = new HashMap<>();
        private final Map<String, Integer> healths = new HashMap<>();

        void put(String username, int floor, String raceName, String className, int health) {
            floors.put(username, floor);
            races.put(username, raceName);
            classes.put(username, className);
            healths.put(username, health);
        }

        @Override
        public boolean hasSave(String username) {
            return floors.containsKey(username);
        }

        @Override
        public int getDeepestFloor(String username) {
            return floors.get(username);
        }

        @Override
        public String getRaceName(String username) {
            return races.get(username);
        }

        @Override
        public String getClassName(String username) {
            return classes.get(username);
        }

        @Override
        public int getHealth(String username) {
            return healths.get(username);
        }

        @Override
        public List<Item> getInventory(String username) {
            return new ArrayList<>();
        }

        final Map<String, SavedFloor> floorStates = new HashMap<>();

        @Override
        public SavedFloor getFloorState(String username) {
            return floorStates.get(username);
        }
    }

    private static class RecordingPresenter implements LoadOutputBoundary {
        LoadOutputData successData;
        String errorMessage;

        @Override
        public void prepareSuccessView(LoadOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }

    @Test
    void loadsExistingSave() {
        InMemoryLoadDataAccess dataAccess = new InMemoryLoadDataAccess();
        dataAccess.put("darius", 5, "Elf", "Wizard", 20);
        RecordingPresenter presenter = new RecordingPresenter();
        LoadInteractor interactor = new LoadInteractor(dataAccess, presenter);

        interactor.execute(new LoadInputData("darius"));

        assertNull(presenter.errorMessage);
        assertEquals("darius", presenter.successData.getUsername());
        assertEquals(5, presenter.successData.getFloor());
        assertEquals("Elf", presenter.successData.getRaceName());
        assertEquals("Wizard", presenter.successData.getClassName());
        assertEquals(20, presenter.successData.getHealth());
    }

    @Test
    void noSaveFails() {
        InMemoryLoadDataAccess dataAccess = new InMemoryLoadDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        LoadInteractor interactor = new LoadInteractor(dataAccess, presenter);

        interactor.execute(new LoadInputData("nobody"));

        assertNotNull(presenter.errorMessage);
        assertNull(presenter.successData);
    }

    @Test
    void emptyUsernameFails() {
        InMemoryLoadDataAccess dataAccess = new InMemoryLoadDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        LoadInteractor interactor = new LoadInteractor(dataAccess, presenter);

        interactor.execute(new LoadInputData(""));

        assertNotNull(presenter.errorMessage);
        assertNull(presenter.successData);
    }

    @Test
    void resumesOnTheSavedFloorNotTheDeepest() {
        InMemoryLoadDataAccess dataAccess = new InMemoryLoadDataAccess();
        dataAccess.put("darius", 5, "Elf", "Wizard", 20);
        SavedFloor floorTwo = new SavedFloor(2, 0, new ArrayList<>());
        dataAccess.floorStates.put("darius", floorTwo);
        RecordingPresenter presenter = new RecordingPresenter();

        new LoadInteractor(dataAccess, presenter).execute(new LoadInputData("darius"));

        assertEquals(2, presenter.successData.getFloor());
        assertSame(floorTwo, presenter.successData.getFloorState());
    }
}
