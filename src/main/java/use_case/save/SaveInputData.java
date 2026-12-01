package use_case.save;

public class SaveInputData {
    private final String username;
    private final int floor;
    private final String raceName;
    private final String className;
    private final int health;

    public SaveInputData(String username, int floor, String raceName, String className, int health) {
        this.username = username;
        this.floor = floor;
        this.raceName = raceName;
        this.className = className;
        this.health = health;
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
}