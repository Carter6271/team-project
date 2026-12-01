package interface_adapter.save;

import use_case.save.SaveOutputBoundary;
import use_case.save.SaveOutputData;

/**
 * Save presenter for the automatic save when the game closes.
 * No screen is showing at that point, so it just reports to the console.
 */
public class ConsoleSavePresenter implements SaveOutputBoundary {

    @Override
    public void prepareSuccessView(SaveOutputData outputData) {
        System.out.println("Saved " + outputData.getUsername()
                + " (deepest floor " + outputData.getDeepestFloor() + ")");
    }

    @Override
    public void prepareFailView(String errorMessage) {
        System.err.println("Save failed: " + errorMessage);
    }
}