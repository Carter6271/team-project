package interface_adapter.combat;

import interface_adapter.ViewManagerModel;
import interface_adapter.explore.ExploreState;
import interface_adapter.explore.ExploreViewModel;
import use_case.combat.CombatAction.CombatActionOutputBoundary;
import use_case.combat.CombatAction.CombatActionOutputData;
import use_case.combat.StartCombat.StartCombatOutputBoundary;
import use_case.combat.StartCombat.StartCombatOutputData;
import use_case.explore.ExploreDataAccessInterface;

import javax.swing.Timer;

public class CombatPresenter implements StartCombatOutputBoundary, CombatActionOutputBoundary {
    private static final int VICTORY_ACKNOWLEDGEMENT_DELAY_MS = 2800;

    private final CombatViewModel viewModel;
    private final ExploreViewModel exploreViewModel;
    private final ViewManagerModel viewManagerModel;
    private final ExploreDataAccessInterface exploreDataAccess;

    public CombatPresenter(CombatViewModel viewModel,
                           ExploreViewModel exploreViewModel,
                           ViewManagerModel viewManagerModel,
                           ExploreDataAccessInterface exploreDataAccess) {
        this.viewModel = viewModel;
        this.exploreViewModel = exploreViewModel;
        this.viewManagerModel = viewManagerModel;
        this.exploreDataAccess = exploreDataAccess;
    }

    @Override
    public void prepareSuccessView(StartCombatOutputData outputData) {
        CombatState state = new CombatState();

        state.setMonsterName(outputData.getMonsterName());

        state.setCharacterHealth(outputData.getCharacterHealth());
        state.setMonsterHealth(outputData.getMonsterHealth());

        state.setMessage(outputData.getCombatMessage());

        state.setPlayerTurn(outputData.isPlayerTurn());
        state.setCombatFinished(outputData.isCombatFinished());
        state.setCharacterWon(outputData.isCharacterWon());

        viewModel.setState(state);
    }
    @Override
    public void prepareSuccessView(CombatActionOutputData outputData) {
        CombatState state = new CombatState();

        String previousMessage = viewModel.getState().getMessage();
        String newMessage = previousMessage.isEmpty()
                ? outputData.getCombatMessage()
                : previousMessage + "\n" + outputData.getCombatMessage();

        state.setMonsterName(outputData.getMonsterName());

        state.setCharacterHealth(outputData.getCharacterHealth());
        state.setMonsterHealth(outputData.getMonsterHealth());

        state.setMessage(newMessage);

        state.setPlayerTurn(outputData.isPlayerTurn());
        state.setCombatFinished(outputData.isCombatFinished());
        state.setCharacterWon(outputData.isCharacterWon());

        viewModel.setState(state);

        if (outputData.isCombatFinished() && outputData.isCharacterWon()) {
            clearCurrentRoomMonster(outputData.getMonsterName());
        }
    }

    private void clearCurrentRoomMonster(String monsterName) {
        var dungeon = exploreDataAccess.getDungeon();
        dungeon.getCurrentRoom().setMonster(null);
        exploreDataAccess.saveState(dungeon, exploreDataAccess.getInventory());

        ExploreState exploreState = exploreViewModel.getState();
        exploreState.setMessage("You defeated the " + monsterName + ". You can continue exploring.");
        exploreState.setError(false);
        exploreState.setPendingItemName(null);
        exploreViewModel.notifyStateChanged();

        Timer returnTimer = new Timer(VICTORY_ACKNOWLEDGEMENT_DELAY_MS, event -> {
            viewManagerModel.setState(exploreViewModel.getViewName());
            viewManagerModel.notifyViewChanged();
        });
        returnTimer.setRepeats(false);
        returnTimer.start();
    }
}
