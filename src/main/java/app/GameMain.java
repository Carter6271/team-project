package app;

import app.calogin.AppBuilder;
import data_access.FileSaveDataAccessObject;
import entity.characters.CharacterClass;
import entity.characters.PlayerCharacter;
import entity.characters.Race;
import interface_adapter.Dnd5eCatalogGateway;
import interface_adapter.create_character.CreateCharacterController;
import interface_adapter.create_character.SwingCreateCharacterPresenter;
import interface_adapter.load.LoadController;
import interface_adapter.load.StartGamePresenter;
import use_case.create_character.CreateCharacterInteractor;
import use_case.load.LoadInteractor;
import use_case.load.LoadOutputData;
import view.create_character.SwingCharacterCreatorView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * The full game: sign up / log in, then either load your save or create a character,
 * then the dungeon. This is the class to run in IntelliJ.
 */
public class GameMain {
    private static final String SAVE_FILE = "saves.csv";

    private final Dnd5eCatalogGateway catalog = new Dnd5eCatalogGateway();
    private final FileSaveDataAccessObject saves = new FileSaveDataAccessObject(SAVE_FILE);

    private JFrame loginFrame;
    private LoadController loadController;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameMain().start());
    }

    /** Builds the login window and the load use case, then shows the login window. */
    private void start() {
        StartGamePresenter startGamePresenter =
                new StartGamePresenter(this::startFromSave, this::openCharacterCreator);
        loadController = new LoadController(new LoadInteractor(saves, startGamePresenter));

        loginFrame = new AppBuilder()
                .addLoginView()
                .addSignupView()
                .addLoggedInView()
                .setLoginSuccessHandler(this::onLoggedIn)   // must come before addLoginUseCase()
                .addSignupUseCase()
                .addLoginUseCase()
                .addLogoutUseCase()
                .addChangePasswordUseCase()
                .build();
        loginFrame.setTitle("D&D Dungeon Crawler - Login");
        loginFrame.pack();
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setVisible(true);
    }

    /** Called by the login presenter after a successful login. */
    private void onLoggedIn(String username) {
        loadController.execute(username);
    }

    /** Save found: rebuild the character and go straight to the dungeon. */
    private void startFromSave(LoadOutputData save) {
        PlayerCharacter character = rebuildCharacter(save);
        if (character == null) {
            // Saved race/class not in the catalog, or the character was dead: start fresh.
            openCharacterCreator();
            return;
        }
        ExploreMain.startGame(character);
        loginFrame.dispose();
    }

    /** No save: open the character creator, which then starts the dungeon. */
    private void openCharacterCreator() {
        SwingCharacterCreatorView view = new SwingCharacterCreatorView(catalog);
        view.setStartGameHandler(ExploreMain::startGame);
        SwingCreateCharacterPresenter presenter = new SwingCreateCharacterPresenter(view);
        view.setController(
                new CreateCharacterController(new CreateCharacterInteractor(catalog, presenter)));
        view.showWindow();
        loginFrame.dispose();
    }

    /**
     * Turns the saved race/class names back into a real character with the saved health.
     * Returns null if the save can't be used.
     */
    private PlayerCharacter rebuildCharacter(LoadOutputData save) {
        if (save.getHealth() <= 0) {
            return null;
        }

        Race race = null;
        for (Race r : catalog.getRaces()) {
            if (r.getName().equals(save.getRaceName())) {
                race = r;
            }
        }
        CharacterClass characterClass = null;
        for (CharacterClass c : catalog.getClasses()) {
            if (c.getName().equals(save.getClassName())) {
                characterClass = c;
            }
        }
        if (race == null || characterClass == null) {
            return null;
        }

        // A new character starts at full health; knock it down to the saved value.
        PlayerCharacter character = new PlayerCharacter(race, characterClass);
        int damage = character.getHealth() - save.getHealth();
        if (damage > 0) {
            character.takeDamage(damage);
        }
        return character;
    }
}