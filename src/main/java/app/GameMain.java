package app;

import app.calogin.AppBuilder;
import data_access.FileSaveDataAccessObject;
import entity.characters.PlayerCharacter;
import interface_adapter.Dnd5eCatalogGateway;
import interface_adapter.create_character.CreateCharacterController;
import interface_adapter.create_character.SwingCreateCharacterPresenter;
import interface_adapter.load.LoadController;
import interface_adapter.load.StartGamePresenter;
import interface_adapter.save.ConsoleSavePresenter;
import interface_adapter.save.SaveController;
import interface_adapter.leaderboard.LeaderboardController;
import interface_adapter.leaderboard.LeaderboardPresenter;
import interface_adapter.save.LeaderboardViewModel;
import use_case.leaderboard.LeaderboardInteractor;
import use_case.save.SaveInteractor;
import use_case.create_character.CreateCharacterInteractor;
import use_case.load.LoadInteractor;
import use_case.load.LoadOutputData;
import use_case.load.CharacterRebuilder;
import view.create_character.SwingCharacterCreatorView;
import view.LeaderboardPanel;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;

/**
 * The full game: sign up / log in, then either load your save or create a character,
 * then the dungeon. This is the class to run in IntelliJ.
 */
public class GameMain {
    private static final String SAVE_FILE = "saves.csv";

    private final Dnd5eCatalogGateway catalog = new Dnd5eCatalogGateway();
    private final FileSaveDataAccessObject saves = new FileSaveDataAccessObject(SAVE_FILE);
    private final CharacterRebuilder characterRebuilder = new CharacterRebuilder(catalog);

    private JFrame loginFrame;
    private LoadController loadController;
    private SaveController saveController;
    private AppBuilder loginAppBuilder;
    private LeaderboardController leaderboardController;
    private String currentUsername;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameMain().start());
    }

    /** Builds the login window and the load use case, then shows the login window. */
    private void start() {
        StartGamePresenter startGamePresenter =
                new StartGamePresenter(this::startFromSave, this::openCharacterCreator);
        loadController = new LoadController(new LoadInteractor(saves, startGamePresenter));
        saveController = new SaveController(new SaveInteractor(saves, new ConsoleSavePresenter()));

        loginAppBuilder = new AppBuilder()
                .addLoginView()
                .addSignupView()
                .addLoggedInView()
                .setLoginSuccessHandler(this::onLoggedIn)   // must come before addLoginUseCase()
                .addSignupUseCase()
                .addLoginUseCase()
                .addLogoutUseCase()
                .addChangePasswordUseCase();
        loginFrame = loginAppBuilder.build();
        // Leaderboard on the right side of the login window.
        LeaderboardViewModel leaderboardViewModel = new LeaderboardViewModel();
        LeaderboardPanel leaderboardPanel = new LeaderboardPanel(leaderboardViewModel);
        leaderboardController = new LeaderboardController(
                new LeaderboardInteractor(saves, new LeaderboardPresenter(leaderboardViewModel)));
        loginFrame.add(leaderboardPanel, BorderLayout.EAST);
        leaderboardController.execute();
        loginFrame.setTitle("D&D Dungeon Crawler - Login");
        loginFrame.pack();
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setVisible(true);
    }

    /** Called by the login presenter after a successful login. */
    private void onLoggedIn(String username) {
        currentUsername = username;
        loadController.execute(username);
    }

    /** Save found: rebuild the character and go straight to the dungeon. */
    private void startFromSave(LoadOutputData save) {
        PlayerCharacter character = characterRebuilder.rebuild(
                save.getRaceName(), save.getClassName(), save.getHealth());
        if (character == null) {
            // Saved race/class not in the catalog, or the character was dead: start fresh.
            openCharacterCreator();
            return;
        }
        // Continue where the player was when they last saved: same floor, room, items and cleared rooms.
        ExploreMain.startGame(save.getUsername(), character, saveController, save.getFloor(),
                save.getInventory(), save.getFloorState(),
                () -> returnToLoginAfterDefeat(save.getUsername()));
        loginFrame.setVisible(false);
    }

    /** No save: open the character creator, which then starts the dungeon. */
    private void openCharacterCreator() {
        SwingCharacterCreatorView view = new SwingCharacterCreatorView(catalog);
        view.setStartGameHandler(
                character -> ExploreMain.startGame(currentUsername, character, saveController, 1,
                        java.util.Collections.emptyList(), null,
                        () -> returnToLoginAfterDefeat(currentUsername)));
        SwingCreateCharacterPresenter presenter = new SwingCreateCharacterPresenter(view);
        view.setController(
                new CreateCharacterController(new CreateCharacterInteractor(catalog, presenter)));
        view.showWindow();
        loginFrame.setVisible(false);
    }

    private void returnToLoginAfterDefeat(String username) {
        saves.deleteCharacterSave(username);
        currentUsername = null;
        leaderboardController.execute();
        loginAppBuilder.returnToLogin();
        loginFrame.setVisible(true);
    }
}
