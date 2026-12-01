package use_case.save;

public interface SaveDataAccessInterface {
    boolean hasSave(String username);

    int getDeepestFloor(String username);

    void saveGame(String username, int floor, String raceName, String className, int health);
}