package use_case.combat.CombatAction;

public class CombatActionOutputData {
    private final String monsterName;

    private final int characterHealth;
    private final int monsterHealth;

    private final String combatMessage;

    private final boolean isPlayerTurn;
    private final boolean combatFinished;
    private final boolean characterWon;

    public CombatActionOutputData(String monsterName,
                                  int characterHealth,
                                  int monsterHealth,
                                  String combatMessage,
                                  boolean isPlayerTurn,
                                  boolean combatFinished,
                                  boolean characterWon) {
        this.monsterName = monsterName;
        this.characterHealth = characterHealth;
        this.monsterHealth = monsterHealth;
        this.combatMessage = combatMessage;
        this.isPlayerTurn = isPlayerTurn;
        this.combatFinished = combatFinished;
        this.characterWon = characterWon;
    }

    public String getMonsterName() {
        return monsterName;
    }

    public int getCharacterHealth() {
        return characterHealth;
    }

    public int getMonsterHealth() {
        return monsterHealth;
    }

    public String getCombatMessage() {
        return combatMessage;
    }

    public boolean isPlayerTurn() {return isPlayerTurn;}

    public boolean isCombatFinished() {
        return combatFinished;
    }

    public boolean isCharacterWon() {
        return characterWon;
    }
}
