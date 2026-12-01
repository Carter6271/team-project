package use_case.combat;

import entity.CombatEncounter;

public interface CombatDataAccessInterface {

    /** Stores the current combat encounter. */
    void saveCombat(CombatEncounter encounter);

    /**
     * Gets the current combat encounter.
     *
     * @return the current encounter, or null if combat has not started
     */
    CombatEncounter getCombat();
}
