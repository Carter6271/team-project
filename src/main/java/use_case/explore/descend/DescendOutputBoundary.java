package use_case.explore.descend;

import use_case.explore.move.MoveOutputData;

/**
 * Output boundary for the Descend use case.
 */
public interface DescendOutputBoundary {

    /**
     * The character is on the new floor; show its first room.
     * Reuses MoveOutputData, because both use cases end by showing the room you're in.
     *
     * @param outputData the first room of the new floor
     */
    void prepareSuccessView(MoveOutputData outputData);

    /**
     * The character can't descend (there are no stairs in this room).
     *
     * @param errorMessage message to show the player
     */
    void prepareFailView(String errorMessage);
}
