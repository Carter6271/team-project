package use_case.save;

import entity.Item;

import java.util.List;

public interface SaveDataAccessInterface {
    boolean hasSave(String username);

    int getDeepestFloor(String username);

    void saveGame(String username, int floor, String raceName, String className, int health,
                  List<Item> inventory);
}