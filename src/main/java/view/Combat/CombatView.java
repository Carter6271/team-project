package view.Combat;

import interface_adapter.combat.CombatActionController;
import interface_adapter.combat.CombatState;
import interface_adapter.combat.CombatViewModel;
import interface_adapter.combat.CombatViewModelListener;
import interface_adapter.explore.ExploreState;
import interface_adapter.explore.ExploreViewModel;
import interface_adapter.explore.ExploreViewModelListener;
import use_case.combat.CombatAction.CombatActionInputData;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


/**
 * The Combat screen (Use Case 3): displays the player's character,
 * the monster, their health, and the combat log.
 *
 * The view calls the combat controller when the player chooses an action.
 * It does not calculate attack rolls or damage.
 */
public class CombatView extends JPanel implements CombatViewModelListener, ExploreViewModelListener {

    /** Where this view gets its data from. */
    private final CombatViewModel viewModel;
    private final ExploreViewModel exploreViewModel;

    private CombatActionController combatActionController;

    private static final int ATTACK_DELAY_MS = 800;

    // ----- Swing components -----

    private final JLabel titleLabel = new JLabel("COMBAT", SwingConstants.CENTER);

    private final JLabel characterNameLabel = new JLabel();
    private final JLabel characterHealthLabel = new JLabel();

    private final JLabel monsterNameLabel = new JLabel();
    private final JLabel monsterHealthLabel = new JLabel();

    private final JTextArea combatLogArea = new JTextArea(8, 40);

    private final DefaultListModel<String> inventoryModel = new DefaultListModel<>();
    private final JList<String> inventoryList = new JList<>(inventoryModel);
    private final JLabel inventoryLabel = new JLabel("Inventory");

    private final JButton attackButton = new JButton("Attack");
    private final JButton itemsButton = new JButton("Use Selected Item");
    private boolean monsterTurnScheduled;

    /**
     * Builds the screen and starts listening to the view model.
     *
     * @param viewModel the combat view model
     * @param exploreViewModel the view model containing the current inventory
     */
    public CombatView(CombatViewModel viewModel, ExploreViewModel exploreViewModel) {
        this.viewModel = viewModel;
        this.exploreViewModel = exploreViewModel;

        viewModel.addListener(this);
        exploreViewModel.addListener(this);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(titleLabel, BorderLayout.NORTH);
        add(buildCombatantsPanel(), BorderLayout.CENTER);
        add(buildInventoryPanel(), BorderLayout.EAST);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        wireActions();

        // Display the initial state.
        setFields(viewModel.getState());
        setInventoryFields(exploreViewModel.getState());
    }

    /** Gives this view the controller used for actions during combat. */
    public void setCombatController(CombatActionController combatController) {
        this.combatActionController = combatController;
        scheduleMonsterTurn(viewModel.getState());
    }

    /**
     * @return this screen's name in the CardLayout
     */
    public String getViewName() {return viewModel.getViewName();}

    // =========================================================================
    // Layout: building the panels
    // =========================================================================

    /**
     * Builds the two side-by-side panels showing the player and monster.
     *
     * @return the combatants panel
     */
    private JPanel buildCombatantsPanel() {
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 22f));

        JPanel panel = new JPanel(new GridLayout(1, 2, 15, 0));

        panel.add(buildCharacterPanel());
        panel.add(buildMonsterPanel());

        return panel;
    }

    /**
     * Builds the player's character information.
     *
     * @return the character panel
     */
    private JPanel buildCharacterPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setBorder(BorderFactory.createTitledBorder("Your Character"));

        characterNameLabel.setFont(
                characterNameLabel.getFont().deriveFont(Font.BOLD, 18f)
        );

        panel.add(characterNameLabel);
        panel.add(characterHealthLabel);

        return panel;
    }

    /**
     * Builds the monster's information.
     *
     * @return the monster panel
     */
    private JPanel buildMonsterPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setBorder(BorderFactory.createTitledBorder("Monster"));

        monsterNameLabel.setFont(
                monsterNameLabel.getFont().deriveFont(Font.BOLD, 18f)
        );

        panel.add(monsterNameLabel);
        panel.add(monsterHealthLabel);

        return panel;
    }

    /** Builds the inventory list shown beside the combatants. */
    private JPanel buildInventoryPanel() {
        inventoryList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(inventoryList);
        scroll.setPreferredSize(new Dimension(200, 200));

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        inventoryLabel.setFont(inventoryLabel.getFont().deriveFont(Font.BOLD));
        panel.add(inventoryLabel, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Builds the combat log and the player's action buttons.
     *
     * @return the bottom panel
     */
    private JPanel buildBottomPanel() {
        combatLogArea.setEditable(false);
        combatLogArea.setLineWrap(true);
        combatLogArea.setWrapStyleWord(true);
        combatLogArea.setFont(combatLogArea.getFont().deriveFont(14f));

        JScrollPane logScroll = new JScrollPane(combatLogArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("Combat Log"));
        logScroll.setPreferredSize(new Dimension(400, 150));

        JPanel actionsPanel = new JPanel();
        actionsPanel.add(attackButton);
        actionsPanel.add(itemsButton);

        JPanel panel = new JPanel(new BorderLayout(5, 10));
        panel.add(logScroll, BorderLayout.CENTER);
        panel.add(actionsPanel, BorderLayout.SOUTH);

        return panel;
    }

    // =========================================================================
    // User actions
    // =========================================================================

    /**
     * Connects the attack button to the controller.
     */
    private void wireActions() {
        attackButton.addActionListener(e -> {
            if (combatActionController != null) {
                combatActionController.execute(new CombatActionInputData(
                        CombatActionInputData.Action.ATTACK, null));
            }
        });
        itemsButton.addActionListener(e -> useSelectedItem());
        inventoryList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) {
                    int clickedIndex = inventoryList.locationToIndex(event.getPoint());
                    if (clickedIndex >= 0
                            && inventoryList.getCellBounds(clickedIndex, clickedIndex)
                            .contains(event.getPoint())) {
                        inventoryList.setSelectedIndex(clickedIndex);
                        useSelectedItem();
                    }
                }
            }
        });
    }

    private void useSelectedItem() {
        String itemName = inventoryList.getSelectedValue();
        if (combatActionController != null && itemName != null) {
            combatActionController.execute(new CombatActionInputData(
                    CombatActionInputData.Action.USE_ITEM, itemName));
        }
    }

    // =========================================================================
    // Updates from the view model
    // =========================================================================

    /**
     * Called automatically when the presenter updates the view model.
     * Redraws the screen using the latest combat state.
     */
    @Override
    public void stateChanged() {
        CombatState state = viewModel.getState();
        setFields(state);
        setInventoryFields(exploreViewModel.getState());
        scheduleMonsterTurn(state);
    }

    private void scheduleMonsterTurn(CombatState state) {
        if (state.isCombatFinished() || state.isPlayerTurn() || state.getMonsterName().isEmpty()) {
            monsterTurnScheduled = false;
            return;
        }
        if (monsterTurnScheduled || combatActionController == null) {
            return;
        }

        monsterTurnScheduled = true;
        Timer timer = new Timer(ATTACK_DELAY_MS, event -> {
            monsterTurnScheduled = false;
            combatActionController.execute(new CombatActionInputData(
                    CombatActionInputData.Action.ATTACK, null));
        });
        timer.setRepeats(false);
        timer.start();
    }

    @Override
    public void inventoryFull() {
        setInventoryFields(exploreViewModel.getState());
    }

    /**
     * Copies the state into the Swing components.
     *
     * @param state the current combat state
     */
    private void setFields(CombatState state) {
        characterHealthLabel.setText("Health: " + state.getCharacterHealth());

        monsterNameLabel.setText(state.getMonsterName());
        monsterHealthLabel.setText("Health: " + state.getMonsterHealth());

        combatLogArea.setText(state.getMessage());
        combatLogArea.setCaretPosition(
                combatLogArea.getDocument().getLength()
        );

        boolean combatStarted = !state.getMonsterName().isEmpty();
        attackButton.setEnabled(combatStarted && state.isPlayerTurn() && !state.isCombatFinished());

        if (state.isCombatFinished()) {
            if (state.isCharacterWon()) {
                titleLabel.setText("VICTORY!");
            } else {
                titleLabel.setText("DEFEAT");
            }
        } else {
            titleLabel.setText("COMBAT");
        }
    }

    private void setInventoryFields(ExploreState state) {
        inventoryModel.clear();
        for (String name : state.getInventoryItemNames()) {
            inventoryModel.addElement(name);
        }
        inventoryLabel.setText("Inventory (" + state.getInventoryItemNames().size()
                + "/" + state.getInventoryCapacity() + ")");
    }
}
