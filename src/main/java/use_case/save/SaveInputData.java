package use_case.save;

import entity.Item;
import entity.SavedFloor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SaveInputData {
    private final String username;
    private final int floor;
    private final String raceName;
    private final String className;
    private final int health;
    private final List<Item> inventory;
    private final SavedFloor floorState;

    /** A save with an empty inventory. */
    public SaveInputData(String username, int floor, String raceName, String className, int health) {
        this(username, floor, raceName, className, health, Collections.emptyList());
    }

    /**
     * @param inventory the items the player is carrying (copied, so later changes don't affect the save)
     */
    public SaveInputData(String username, int floor, String raceName, String className, int health,
                         List<Item> inventory) {
        this(username, floor, raceName, className, health, inventory, null);
    }

    /**
     * @param floorState what changed on the current floor (items taken, monsters beaten, current room);
     *                   may be null
     */
    public SaveInputData(String username, int floor, String raceName, String className, int health,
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

    public int getDeepestFloor() {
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

    public List<Item> getInventory() {
        return Collections.unmodifiableList(inventory);
    }

    /** @return the current floor's state, or null if none was given */
    public SavedFloor getFloorState() {
        return floorState;
    }
}