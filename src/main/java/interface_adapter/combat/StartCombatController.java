package interface_adapter.combat;

import use_case.combat.StartCombat.StartCombatInputBoundary;
import use_case.combat.StartCombat.StartCombatInputData;

public class StartCombatController {
    private final StartCombatInputBoundary interactor;

    public StartCombatController(StartCombatInputBoundary interactor) {
        this.interactor = interactor;
    }

    /** Receives the encounter discovered by the Move use case. */
    public void execute(StartCombatInputData inputData) {
        interactor.execute(inputData);
    }
}
