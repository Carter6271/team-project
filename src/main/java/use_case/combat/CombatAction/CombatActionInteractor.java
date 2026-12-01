package use_case.combat.CombatAction;

import entity.CombatEncounter;
import use_case.combat.CombatDataAccessInterface;

public class CombatActionInteractor implements CombatActionInputBoundary {
    private final CombatDataAccessInterface dataAccess;

    public CombatActionInteractor(CombatDataAccessInterface dataAccess) {
        this.dataAccess = dataAccess;
    }

    @Override
    public void execute(CombatActionInputData inputData) {
        CombatEncounter combat = dataAccess.getCombat();
        if (combat == null || combat.isDone()) {
            return;
        }

        switch (inputData.getAction()) {
            case ATTACK:
                // Resolve an attack using combat.getCharacter() and combat.getMonster().
                break;
            case USE_ITEM:
                // Use inputData.getItemName() with the active encounter.
                break;
        }
    }
}
