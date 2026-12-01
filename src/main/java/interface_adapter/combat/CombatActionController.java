package interface_adapter.combat;

import use_case.combat.CombatAction.CombatActionInputBoundary;
import use_case.combat.CombatAction.CombatActionInputData;

public class CombatActionController {
    private final CombatActionInputBoundary interactor;

    public CombatActionController(CombatActionInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(CombatActionInputData inputData) {
        interactor.execute(inputData);
    }
}
