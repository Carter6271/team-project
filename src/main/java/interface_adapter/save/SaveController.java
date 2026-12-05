package interface_adapter.save;

import entity.Item;
import use_case.save.SaveInputBoundary;
import use_case.save.SaveInputData;

import java.util.List;

public class SaveController {
    private final SaveInputBoundary interactor;

    public SaveController(SaveInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String username, int floor, String raceName, String className, int health) {
        interactor.execute(new SaveInputData(username, floor, raceName, className, health));
    }

    /** Saves the game including the items the player is carrying. */
    public void execute(String username, int floor, String raceName, String className, int health,
                        List<Item> inventory) {
        interactor.execute(new SaveInputData(username, floor, raceName, className, health, inventory));
    }
}
