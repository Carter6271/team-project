package use_case.load;

import entity.Item;
import entity.SavedFloor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LoadOutputData {
    private final String username;
    private final int floor;
    private final String raceName;
    private final String className;
    private final int health;
    private final List<Item> inventory;
    private final SavedFloor floorState;

    /**
     * @param floor      the floor to continue on
     * @param floorState the saved state of that floor, or null
     */
    public LoadOutputData(String username, int floor, String raceName, String className, int health,
                          List<Item> inventory, SavedFloor floorState) {
        this.floorState = floorState;
        this.username = username;
        this.floor = floor;
        this.raceName = raceName;
        this.className = className;
        this.health = health;
        this.inventory = new ArrayList<>(inventory);
    }

    public String getUsername() {
        return username;
    }

    public int getFloor() {
        return floor;
    }

    public String getRaceName() {
        return raceName;
    }

    public String getClassName() {
        return className;
    }

    public int getHealth() {
        return health;
    }

    /** @return the saved items, in the order they were carried */
    public List<Item> getInventory() {
        return Collections.unmodifiableList(inventory);
    }

    /** @return the saved state of the floor, or null if there is none */
    public SavedFloor getFloorState() {
        return floorState;
    }
}