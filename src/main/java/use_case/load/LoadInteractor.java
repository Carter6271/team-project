package use_case.load;

import entity.SavedFloor;

public class LoadInteractor implements LoadInputBoundary {
    private final LoadDataAccessInterface dataAccess;
    private final LoadOutputBoundary presenter;

    public LoadInteractor(LoadDataAccessInterface dataAccess, LoadOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(LoadInputData inputData) {
        String username = inputData.getUsername();

        if (username == null || username.isEmpty()) {
            presenter.prepareFailView("Username is empty");
            return;
        }
        if (!dataAccess.hasSave(username)) {
            presenter.prepareFailView("No save found for " + username + ".");
            return;
        }

        // Continue on the floor the player was on when they saved. Older saves only know the
        // deepest floor reached, so fall back to that.
        SavedFloor floorState = dataAccess.getFloorState(username);
        int floor = floorState != null ? floorState.getFloorNumber() : dataAccess.getDeepestFloor(username);
        presenter.prepareSuccessView(new LoadOutputData(
                username,
                floor,
                dataAccess.getRaceName(username),
                dataAccess.getClassName(username),
                dataAccess.getHealth(username),
                dataAccess.getInventory(username),
                floorState));
    }
}