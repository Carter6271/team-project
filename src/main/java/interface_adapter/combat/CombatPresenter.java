package interface_adapter.combat;

import use_case.combat.CombatAction.CombatActionOutputBoundary;
import use_case.combat.StartCombat.StartCombatOutputBoundary;
import use_case.combat.StartCombat.StartCombatOutputData;

public class CombatPresenter implements StartCombatOutputBoundary, CombatActionOutputBoundary {
    private final CombatViewModel viewModel;

    public CombatPresenter(CombatViewModel viewModel) {
        this.viewModel = viewModel;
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
}
