package use_case.save;

public interface SaveDataAccessInterface {
    boolean hasSave(String username);

    int getDeepestFloor(String username);

    void saveGame(String username, int floor, String raceName, String className, int health);

    /** Removes the character save while retaining the leaderboard score. */
    default void deleteSave(String username) {
        throw new UnsupportedOperationException("Deleting saves is not supported");
    }
}
