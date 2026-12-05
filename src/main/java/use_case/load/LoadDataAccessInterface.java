package use_case.load;

import entity.Item;
import entity.SavedFloor;

import java.util.List;

public interface LoadDataAccessInterface {
    boolean hasSave(String username);

    int getDeepestFloor(String username);

    String getRaceName(String username);

    String getClassName(String username);

    int getHealth(String username);

    /** The items the player was carrying when they saved (empty if none). */
    List<Item> getInventory(String username);

    /** The state of the floor the player saved on (items left, monsters left, room), or null if unknown. */
    SavedFloor getFloorState(String username);
}