package use_case.explore.descend;

import entity.Dungeon;
import entity.Inventory;
import use_case.explore.ExploreDataAccessInterface;
import use_case.explore.FloorGenerator;
import use_case.explore.move.MoveOutputData;

/**
 * Use Case 2, extension 4b: go down the stairs to the next, deeper floor.
 *
 * <p>The player keeps their inventory. The new floor comes from a FloorGenerator,
 * so this class doesn't know or care how floors are built.</p>
 */
public class DescendInteractor implements DescendInputBoundary {
    /** Where the current floor and inventory come from, and where the new floor goes. */
    private final ExploreDataAccessInterface dataAccess;
    /** Builds the next floor. */
    private final FloorGenerator floorGenerator;
    /** Who to report results to. */
    private final DescendOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param dataAccess     where to get and store the game state
     * @param floorGenerator builds new floors
     * @param presenter      where to send the results
     */
    public DescendInteractor(ExploreDataAccessInterface dataAccess, FloorGenerator floorGenerator,
                             DescendOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.floorGenerator = floorGenerator;
        this.presenter = presenter;
    }

    /** Takes the stairs down, if this room has any. */
    @Override
    public void execute() {
        Dungeon current = dataAccess.getDungeon();
        Inventory inventory = dataAccess.getInventory();

        // Only rooms with stairs lead down.
        if (!current.getCurrentRoom().hasStairsDown()) {
            presenter.prepareFailView("There are no stairs here.");
            return;
        }

        // Build the next floor and put the character in its first room.
        // The inventory comes along unchanged.
        Dungeon next = floorGenerator.generateFloor(current.getFloorNumber() + 1);
        dataAccess.saveState(next, inventory);

        presenter.prepareSuccessView(MoveOutputData.describe(next, inventory));
    }
}
