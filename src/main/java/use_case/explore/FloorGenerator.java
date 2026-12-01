package use_case.explore;

import entity.Dungeon;

/**
 * Creates new dungeon floors. The Descend use case calls this when the player
 * goes down the stairs.
 *
 * <p>It's an interface in the use case layer, so the Descend interactor doesn't
 * know whether floors are random, hand-made, or filled from the D&D 5e API
 * (Dependency Inversion). The data_access layer implements it.</p>
 */
public interface FloorGenerator {

    /**
     * Creates a floor. The character starts in its first room.
     *
     * @param floorNumber which floor to create (1 = top); deeper floors can be bigger
     * @return the new floor
     */
    Dungeon generateFloor(int floorNumber);
}
