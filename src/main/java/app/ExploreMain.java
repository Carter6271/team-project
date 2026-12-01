package app;

import data_access.DungeonFactory;
import data_access.InMemoryExploreDataAccessObject;
import entity.Inventory;
import entity.characters.PlayerCharacter;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Runs the Explore screen. Run main() on its own for testing and demos,
 * or start it from GameMain / the character creator.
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
                        DungeonFactory.createFloorOne(),
                        new Inventory(INVENTORY_CAPACITY),
                        character);

        JFrame frame = new ExploreAppBuilder(dataAccess)
                .addExploreView()
                .addPlaceholderCombatView()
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

    /** Opens the Explore program with the character created by the character creator (no saving). */
    public static void startGame(PlayerCharacter character) {
        startGame(null, character, null);
    }

    /**
     * Opens the Explore program for a logged-in player.
     * The game is saved automatically when the window is closed.
     */
    public static void startGame(String username, PlayerCharacter character, SaveController saveController) {
        if (character == null) {
            throw new IllegalArgumentException("Player character required");
        }
        SwingUtilities.invokeLater(() -> showExplore(username, character, saveController));
    }

    private static void showExplore(String username, PlayerCharacter character, SaveController saveController) {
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

        // Save when the window closes (runs before the program exits).
        if (username != null && saveController != null) {
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    PlayerCharacter player = dataAccess.getPlayerCharacter();
                    saveController.execute(
                            username,
                            dataAccess.getDungeon().getFloorNumber(),
                            player.getRace().getName(),
                            player.getCharacterClass().getName(),
                            player.getHealth());
                }
            });
        }
        frame.setVisible(true);
    }
}