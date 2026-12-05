package entity;

import entity.characters.Monster;
import entity.characters.PlayerCharacter;

public class CombatEncounter {
    private PlayerCharacter character;
    private Monster monster;
    private boolean isDone;
    private boolean isPlayerTurn;

    public CombatEncounter(PlayerCharacter character, Monster monster, boolean isPlayerTurn) {
        this.character = character;
        this.monster = monster;
        this.isPlayerTurn = isPlayerTurn;
        this.isDone = false;
    }

    public PlayerCharacter getCharacter() {
        return character;
    }

    public Monster getMonster() {
        return monster;
    }

    public void setPlayerTurn(boolean playerTurn) {
        isPlayerTurn = playerTurn;
    }

    public boolean isPlayerTurn() {
        return isPlayerTurn;
    }

    public boolean isDone() {
        return isDone;
    }

    public void checkStatus() {
        if (!character.isAlive() || !monster.isAlive()) {
            isDone = true;
            character.clearCombatStatBonuses();
        }
    }
}
