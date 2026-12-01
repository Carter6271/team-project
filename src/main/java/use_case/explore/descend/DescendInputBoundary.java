package use_case.explore.descend;

/**
 * Input boundary for going down the stairs to the next floor
 * (Use Case 2, extension 4b). The controller calls this interface, and
 * DescendInteractor implements it.
 */
public interface DescendInputBoundary {

    /**
     * Takes the stairs down from the current room. There's no input data,
     * because the player can only descend from the room they're standing in.
     */
    void execute();
}
