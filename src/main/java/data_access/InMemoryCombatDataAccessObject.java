package data_access;

import entity.CombatEncounter;
import use_case.combat.CombatDataAccessInterface;

/** Stores the active combat encounter in memory for the current game session. */
public class InMemoryCombatDataAccessObject implements CombatDataAccessInterface {
    private CombatEncounter combat;

    /** Creates an empty combat store. */
    public InMemoryCombatDataAccessObject() {
    }

    /** Creates a combat store containing an existing encounter. */
    public InMemoryCombatDataAccessObject(CombatEncounter combat) {
        this.combat = combat;
    }

    @Override
    public void saveCombat(CombatEncounter combat) {
        this.combat = combat;
    }

    @Override
    public CombatEncounter getCombat() {
        return combat;
    }
}
