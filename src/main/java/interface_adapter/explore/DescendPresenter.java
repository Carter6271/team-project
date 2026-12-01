package interface_adapter.explore;

import use_case.explore.descend.DescendOutputBoundary;
import use_case.explore.move.MoveOutputData;

/**
 * Presents the result of going down the stairs.
 */
public class DescendPresenter implements DescendOutputBoundary {
    /** The Explore screen's data. */
    private final ExploreViewModel exploreViewModel;

    /**
     * Creates the presenter.
     *
     * @param exploreViewModel the Explore screen's view model
     */
    public DescendPresenter(ExploreViewModel exploreViewModel) {
        this.exploreViewModel = exploreViewModel;
    }

    /**
     * Shows the first room of the new floor.
     *
     * @param outputData the room the character is now in
     */
    @Override
    public void prepareSuccessView(MoveOutputData outputData) {
        ExploreState state = exploreViewModel.getState();
        // Same room-filling code as MovePresenter, so both show rooms the same way.
        MovePresenter.fillRoom(state, outputData);
        state.setMessage("You descend the stairs to floor " + outputData.getFloorNumber() + ".");
        state.setError(false);
        exploreViewModel.notifyStateChanged();
    }

    /**
     * Shows why the player couldn't descend.
     *
     * @param errorMessage message to show
     */
    @Override
    public void prepareFailView(String errorMessage) {
        ExploreState state = exploreViewModel.getState();
        state.setMessage(errorMessage);
        state.setError(true);
        exploreViewModel.notifyStateChanged();
    }
}
