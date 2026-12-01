package use_case.explore;

import data_access.InMemoryExploreDataAccessObject;
import entity.Direction;
import entity.Dungeon;
import entity.Inventory;
import entity.Item;
import entity.ItemType;
import entity.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.explore.descend.DescendInteractor;
import use_case.explore.descend.DescendOutputBoundary;
import use_case.explore.move.MoveOutputData;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Tests for DescendInteractor (Use Case 2, extension 4b).
 */
class DescendInteractorTest {
    private Room start;
    private Room stairs;
    private Dungeon floorOne;
    private Inventory inventory;
    private InMemoryExploreDataAccessObject dataAccess;

    /** A fake floor generator: makes a one-room floor with the requested number. */
    private final FloorGenerator generator = floorNumber -> {
        Room landing = new Room("Landing " + floorNumber, "A new floor.");
        return new Dungeon(floorNumber, Collections.singletonList(landing), landing);
    };

    @BeforeEach
    void setUp() {
        start = new Room("Start", "No stairs here.");
        stairs = new Room("Stairwell", "Stairs lead down.");
        stairs.setStairsDown(true);
        start.connect(Direction.NORTH, stairs);
        floorOne = new Dungeon(1, Arrays.asList(start, stairs), start);
        inventory = new Inventory(3);
        inventory.addItem(new Item("Dagger", "Sharp.", ItemType.WEAPON, 3));
        dataAccess = new InMemoryExploreDataAccessObject(floorOne, inventory);
    }

    @Test
    void cannotDescendWithoutStairs() {
        final boolean[] failed = {false};
        DescendOutputBoundary presenter = new DescendOutputBoundary() {
            @Override
            public void prepareSuccessView(MoveOutputData outputData) {
                fail("Unexpected success view");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertTrue(errorMessage.contains("stairs"));
                failed[0] = true;
            }
        };

        new DescendInteractor(dataAccess, generator, presenter).execute();
        assertTrue(failed[0]);
        assertSame(floorOne, dataAccess.getDungeon());
    }

    @Test
    void descendsToNextFloorKeepingInventory() {
        floorOne.setCurrentRoom(stairs);
        final MoveOutputData[] shown = {null};
        DescendOutputBoundary presenter = new DescendOutputBoundary() {
            @Override
            public void prepareSuccessView(MoveOutputData outputData) {
                shown[0] = outputData;
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Unexpected fail view: " + errorMessage);
            }
        };

        new DescendInteractor(dataAccess, generator, presenter).execute();

        assertNotNull(shown[0]);
        assertEquals(2, shown[0].getFloorNumber());
        assertEquals("Landing 2", shown[0].getRoomName());
        // The new floor was stored, and the inventory came along.
        assertEquals(2, dataAccess.getDungeon().getFloorNumber());
        assertSame(inventory, dataAccess.getInventory());
        assertEquals("Dagger", shown[0].getInventoryItems().get(0).getName());
    }

    @Test
    void outputShowsStairs() {
        floorOne.setCurrentRoom(stairs);
        assertTrue(MoveOutputData.describe(floorOne, inventory).hasStairsDown());
        floorOne.setCurrentRoom(start);
        assertEquals(false, MoveOutputData.describe(floorOne, inventory).hasStairsDown());
    }
}
