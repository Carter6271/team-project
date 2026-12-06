package use_case.save;

public class SaveInteractor implements SaveInputBoundary {
    private final SaveDataAccessInterface dataAccess;
    private final SaveOutputBoundary presenter;

    public SaveInteractor(SaveDataAccessInterface dataAccess, SaveOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(SaveInputData inputData) {
        String username = inputData.getUsername();
        String raceName = inputData.getRaceName();
        String className = inputData.getClassName();

        if (username == null || username.isEmpty()) {
            presenter.prepareFailView("Username is empty");
            return;
        }
        if (raceName == null || raceName.isEmpty() || className == null || className.isEmpty()) {
            presenter.prepareFailView("Character race and class are required");
            return;
        }

        int deepest = inputData.getDeepestFloor();
        if (dataAccess.hasLeaderboardEntry(username)) {
            deepest = Math.max(deepest, dataAccess.getDeepestFloor(username));
        }

        dataAccess.saveGame(username, deepest, raceName, className, inputData.getHealth(),
                inputData.getInventory(), inputData.getFloorState());
        presenter.prepareSuccessView(new SaveOutputData(username, deepest));
    }
}
