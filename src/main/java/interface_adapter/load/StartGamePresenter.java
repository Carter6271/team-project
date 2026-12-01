package interface_adapter.load;

import use_case.load.LoadOutputBoundary;
import use_case.load.LoadOutputData;

import java.util.function.Consumer;

/**
 * Load presenter used when the game starts: after login, a found save goes
 * straight to the dungeon, and no save goes to the character creator.
 */
public class StartGamePresenter implements LoadOutputBoundary {
    private final Consumer<LoadOutputData> onSaveFound;
    private final Runnable onNoSave;

    public StartGamePresenter(Consumer<LoadOutputData> onSaveFound, Runnable onNoSave) {
        this.onSaveFound = onSaveFound;
        this.onNoSave = onNoSave;
    }

    @Override
    public void prepareSuccessView(LoadOutputData outputData) {
        onSaveFound.accept(outputData);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        // After a successful login the username is never empty,
        // so the only way to get here is "no save yet": treat as a new player.
        onNoSave.run();
    }
}