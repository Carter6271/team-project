package use_case.combat.StartCombat;

import entity.characters.Monster;
import entity.characters.PlayerCharacter;

public class StartCombatInputData {
    private final PlayerCharacter character;
    private final Monster monster;

    public StartCombatInputData(PlayerCharacter character, Monster monster) {
        this.character = character;
        this.monster = monster;
    }

    public PlayerCharacter getCharacter() {
        return character;
    }

    public Monster getMonster() {
        return monster;
    }
}
