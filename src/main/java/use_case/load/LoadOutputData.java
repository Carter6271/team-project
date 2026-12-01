package use_case.load;

public class LoadOutputData {
    private final String username;
    private final int floor;
    private final String raceName;
    private final String className;
    private final int health;

    public LoadOutputData(String username, int floor, String raceName, String className, int health) {
        this.username = username;
        this.floor = floor;
        this.raceName = raceName;
        this.className = className;
        this.health = health;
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
}