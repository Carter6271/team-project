package app;

import data_access.InMemoryExploreDataAccessObject;
import data_access.RandomDungeonGenerator;
import interface_adapter.save.SaveController;
import entity.Inventory;
import entity.Item;
import entity.characters.PlayerCharacter;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Runs the Explore screen. Run main() on its own for testing and demos,
 * or start it from GameMain / the character creator.
 */
public class ExploreMain {
    /** How many items the player can carry. */
    private static final int INVENTORY_CAPACITY = 10;

    /**
     * Starts the program.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        // Swing rule: create and change UI components only on the Swing event thread.
        SwingUtilities.invokeLater(() -> showExplore(null, null, null, 1, Collections.emptyList()));
    }

    /** Opens the Explore program with the character created by the character creator (no saving). */
    public static void startGame(PlayerCharacter character) {
        startGame(null, character, null);
    }

    /**
     * Opens the Explore program for a logged-in player, starting on floor 1.
     * The game is saved automatically when the window is closed.
     */
    public static void startGame(String username, PlayerCharacter character, SaveController saveController) {
        startGame(username, character, saveController, 1);
    }

    /**
     * Opens the Explore program for a logged-in player, starting on the given floor.
     * Used when loading a save, so a player who didn't die continues where they left off.
     * The game is saved automatically when the window is closed.
     *
     * @param username       the logged-in player
     * @param character      the player's character
     * @param saveController saves the game when the window closes
     * @param floor          the floor to start on (1 = the hand-made first floor)
     */
    public static void startGame(String username, PlayerCharacter character, SaveController saveController,
                                 int floor) {
        startGame(username, character, saveController, floor, Collections.emptyList());
    }

    /**
     * Opens the Explore program for a player loading a save: starts on the saved floor,
     * carrying the saved items.
     *
     * @param savedItems the items the player had when they saved
     */
    public static void startGame(String username, PlayerCharacter character, SaveController saveController,
                                 int floor, List<Item> savedItems) {
        if (character == null) {
            throw new IllegalArgumentException("Player character required");
        }
        List<Item> items = new ArrayList<>(savedItems);
        SwingUtilities.invokeLater(() -> showExplore(username, character, saveController, floor, items));
    }

    private static void showExplore(String username, PlayerCharacter character, SaveController saveController,
                                    int floor, List<Item> savedItems) {
        // Put the saved items back in the pack (addItem stops at the capacity).
        Inventory inventory = new Inventory(INVENTORY_CAPACITY);
        for (Item item : savedItems) {
            inventory.addItem(item);
        }

        // One generator builds the starting floor and every floor below it.
        // Floor 1 is the hand-made floor; deeper floors are random (see RandomDungeonGenerator).
        RandomDungeonGenerator floors = new RandomDungeonGenerator();
        InMemoryExploreDataAccessObject dataAccess =
                new InMemoryExploreDataAccessObject(
                        floors.generateFloor(Math.max(1, floor)),
                        inventory,
                        character);

        JFrame frame = new ExploreAppBuilder(dataAccess)
                .withFloorGenerator(floors)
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

        // Save when the window closes (runs before the program exits), including the inventory.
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
                            player.getHealth(),
                            dataAccess.getInventory().getItems());
                }
            });
        }
        frame.setVisible(true);
    }
}