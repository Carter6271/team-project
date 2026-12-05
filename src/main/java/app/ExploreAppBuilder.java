package app;

import data_access.RandomDungeonGenerator;
import interface_adapter.ViewManagerModel;
import interface_adapter.explore.DescendController;
import interface_adapter.explore.DescendPresenter;
import data_access.InMemoryCombatDataAccessObject;
import interface_adapter.ViewManagerModel;
import interface_adapter.combat.StartCombatController;
import interface_adapter.combat.CombatActionController;
import interface_adapter.combat.CombatPresenter;
import interface_adapter.combat.CombatViewModel;
import interface_adapter.explore.ExploreViewModel;
import interface_adapter.explore.MoveController;
import interface_adapter.explore.MovePresenter;
import interface_adapter.explore.PickUpItemController;
import interface_adapter.explore.PickUpItemPresenter;
import use_case.combat.StartCombat.StartCombatInputData;
import use_case.combat.CombatAction.CombatActionInputBoundary;
import use_case.combat.CombatAction.CombatActionInteractor;
import use_case.explore.ExploreDataAccessInterface;
import use_case.explore.FloorGenerator;
import use_case.explore.descend.DescendInteractor;
import use_case.explore.move.MoveInputBoundary;
import use_case.explore.move.MoveInteractor;
import use_case.explore.pick_up_item.PickUpItemInputBoundary;
import use_case.explore.pick_up_item.PickUpItemInteractor;
import use_case.combat.CombatDataAccessInterface;
import use_case.combat.StartCombat.StartCombatInputBoundary;
import use_case.combat.StartCombat.StartCombatInteractor;
import data_access.RandomDiceRoller;
import view.ExploreView;
import view.Combat.CombatView;
import view.ViewManager;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.event.WindowEvent;

/**
 * Wires up the Explore use case (Use Case 2). Copy the addExploreView() and
 * addExploreUseCases() methods into the team's AppBuilder when merging.
 *
 * <p>This is the only class that knows about every layer. It creates the
 * objects and plugs them together, so no other class has to "new" its own
 * dependencies (dependency injection). It uses the Builder pattern: each add...()
 * method returns "this" so the calls can be chained.</p>
 */
public class ExploreAppBuilder {
    /** Holds every screen; the CardLayout shows one at a time. */
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    /** Shared by all presenters to switch screens. */
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    /** The game state shared by both Explore interactors. */
    private final ExploreDataAccessInterface dataAccess;

    // Created by the add...() methods below.
    private ExploreViewModel exploreViewModel;
    private ExploreView exploreView;
    private CombatViewModel combatViewModel;
    private CombatView combatView;
    private MoveController moveController;
    /** Builds floors 2, 3, ... when the player goes down the stairs. */
    private FloorGenerator floorGenerator;
    private Runnable defeatHandler = () -> { };

    /**
     * Creates the builder.
     *
     * @param dataAccess the data source for the Explore use cases
     */
    public ExploreAppBuilder(ExploreDataAccessInterface dataAccess) {
        this.dataAccess = dataAccess;
        cardPanel.setLayout(cardLayout);
        // The ViewManager registers itself as a listener, so we don't need to keep a reference.
        new ViewManager(cardPanel, cardLayout, viewManagerModel);
    }

    /**
     * Sets how new floors are built when the player goes down the stairs.
     * Optional: if this isn't called, random floors filled from the D&D 5e API are used.
     *
     * @param floorGenerator the floor generator
     * @return this builder, for chaining
     */
    public ExploreAppBuilder withFloorGenerator(FloorGenerator floorGenerator) {
        this.floorGenerator = floorGenerator;
        return this;
    }

    /** Sets the action run after the player's character is defeated. */
    public ExploreAppBuilder withDefeatHandler(Runnable defeatHandler) {
        this.defeatHandler = defeatHandler;
        return this;
    }

    /**
     * Creates the Explore screen and its view model.
     *
     * @return this builder, for chaining
     */
    public ExploreAppBuilder addExploreView() {
        exploreViewModel = new ExploreViewModel();
        exploreView = new ExploreView(exploreViewModel);
        // Register the screen under its name, so the ViewManager can switch to it.
        cardPanel.add(exploreView, exploreView.getViewName());
        return this;
    }

    /** Adds the Combat screen and registers it with the shared card layout. */
    public ExploreAppBuilder addCombatView() {
        combatViewModel = new CombatViewModel();
        combatView = new CombatView(combatViewModel, exploreViewModel);
        cardPanel.add(combatView, combatView.getViewName());
        return this;
    }

    /**
     * Creates the presenters, interactors and controllers for both Explore actions,
     * and gives the controllers to the view. Call addExploreView() first.
     *
     * @return this builder, for chaining
     */
    public ExploreAppBuilder addExploreUseCases() {
        // Combat is started by Move when it enters a room containing a monster.
        if (combatViewModel == null) addCombatView();
        CombatPresenter combatPresenter = new CombatPresenter(combatViewModel, exploreViewModel,
                viewManagerModel, dataAccess, defeatHandler);
        CombatDataAccessInterface combatDataAccess = new InMemoryCombatDataAccessObject();
        CombatActionInputBoundary combatActionInteractor = new CombatActionInteractor(combatDataAccess,
                combatPresenter, new RandomDiceRoller());
        StartCombatInputBoundary startCombatInteractor = new StartCombatInteractor(
                combatDataAccess, combatPresenter, new RandomDiceRoller());
        StartCombatController combatController = new StartCombatController(startCombatInteractor);

        // Combat actions are handled by their own interactor after combat starts.
        combatView.setCombatController(new CombatActionController(combatActionInteractor));

        if (dataAccess.getDungeon().getCurrentRoom().getMonster() != null) {
            combatController.execute(new StartCombatInputData(dataAccess.getPlayerCharacter(),
                    dataAccess.getDungeon().getCurrentRoom().getMonster()));
        }
        // Move: presenter -> interactor -> controller -> view.
        MovePresenter movePresenter = new MovePresenter(exploreViewModel, viewManagerModel);

        MoveInputBoundary moveInteractor = new MoveInteractor(dataAccess, movePresenter, startCombatInteractor);
        moveController = new MoveController(moveInteractor);
        exploreView.setMoveController(moveController);

        // Pick up item: same chain.
        PickUpItemPresenter pickUpPresenter = new PickUpItemPresenter(exploreViewModel);
        PickUpItemInputBoundary pickUpInteractor = new PickUpItemInteractor(dataAccess, pickUpPresenter);
        exploreView.setPickUpItemController(new PickUpItemController(pickUpInteractor));

        // Descend (go down the stairs): same chain, plus a floor generator.
        if (floorGenerator == null) {
            floorGenerator = new RandomDungeonGenerator();
        }
        DescendPresenter descendPresenter = new DescendPresenter(exploreViewModel);
        DescendInteractor descendInteractor = new DescendInteractor(dataAccess, floorGenerator, descendPresenter);
        exploreView.setDescendController(new DescendController(descendInteractor));
        return this;
    }

    /**
     * Creates the window. Call this last.
     *
     * @return the finished window (not visible yet)
     */
    public JFrame build() {
        JFrame frame = new JFrame("D&D Dungeon Crawler - Explore");
        // Closing the window ends the program.
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(cardPanel);

        // "Exit game" closes the window the same way the window's X button does, so the
        // autosave in ExploreMain runs, then the program ends (EXIT_ON_CLOSE).
        exploreView.setExitAction(() -> frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING)));

        // Show the starting room (this also makes the Explore screen the visible card).
        moveController.showCurrentRoom();
        // Size the window to fit its contents, then centre it on the screen.
        frame.pack();
        frame.setLocationRelativeTo(null);
        return frame;
    }
}
