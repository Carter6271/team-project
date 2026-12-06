package use_case.save;

import entity.Item;
import entity.SavedFloor;

import java.util.List;

public interface SaveDataAccessInterface {
    boolean hasSave(String username);

    /** True when a leaderboard score exists, even if the character save was deleted. */
    default boolean hasLeaderboardEntry(String username) {
        return hasSave(username);
    }

    int getDeepestFloor(String username);

    void saveGame(String username, int floor, String raceName, String className, int health,
                  List<Item> inventory, SavedFloor floorState);
}
