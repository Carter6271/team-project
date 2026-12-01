package interface_adapter.explore;

import use_case.explore.descend.DescendInputBoundary;

/**
 * Turns the "Go down the stairs" button into a Descend request.
 */
public class DescendController {
    /** The use case to call. */
    private final DescendInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor the Descend use case
     */
    public DescendController(DescendInputBoundary interactor) {
        this.interactor = interactor;
    }

    /** Called when the player clicks "Go down the stairs". */
    public void execute() {
        interactor.execute();
    }
}
