package use_case.load;

public interface LoadDataAccessInterface {
    boolean hasSave(String username);

    int getDeepestFloor(String username);

    String getRaceName(String username);

    String getClassName(String username);

    int getHealth(String username);
}