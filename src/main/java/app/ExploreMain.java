package app;

import data_access.InMemoryExploreDataAccessObject;
import data_access.DungeonFactory;
import interface_adapter.Dnd5eCatalogGateway;
import entity.Inventory;
import entity.characters.CharacterClass;
import entity.characters.PlayerCharacter;
import entity.characters.Race;
import entity.characters.Stats;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Runs the Explore screen on its own for testing and demos.
 * This is the class to run in IntelliJ (it has the main method).
 */
public class ExploreMain {
    /** Small on purpose, so the "inventory full" case is easy to try. */
    private static final int INVENTORY_CAPACITY = 3;

    /**
     * Starts the program.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        // Swing rule: create and change UI components only on the Swing event thread.
        SwingUtilities.invokeLater(() -> showExplore(null));
    }

    /** Opens the Explore program with the character created by the character creator. */
    public static void startGame(PlayerCharacter character) {
        if (character == null) {
            throw new IllegalArgumentException("Player character required");
        }
        SwingUtilities.invokeLater(() -> showExplore(character));
    }

    private static void showExplore(PlayerCharacter character) {
        InMemoryExploreDataAccessObject dataAccess =
                new InMemoryExploreDataAccessObject(
                        DungeonFactory.createFloorOne(new Dnd5eCatalogGateway()),
                        new Inventory(INVENTORY_CAPACITY),
                        character);

        JFrame frame = new ExploreAppBuilder(dataAccess)
                .addExploreView()
                .addCombatView()
                .addExploreUseCases()
                .build();
        if (character != null) {
            frame.setTitle(
                    "D&D Dungeon Crawler - Explore - "
                            + character.getRace().getName()
                            + " "
                            + character.getCharacterClass().getName());
        }
        frame.setVisible(true);
    }
}
