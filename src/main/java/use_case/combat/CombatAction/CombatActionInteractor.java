package use_case.combat.CombatAction;

import entity.CombatEncounter;
import entity.DiceRoller;
import entity.characters.Monster;
import entity.characters.PlayerCharacter;
import org.jetbrains.annotations.NotNull;
import use_case.combat.CombatDataAccessInterface;

public class CombatActionInteractor implements CombatActionInputBoundary {
    private final CombatDataAccessInterface dataAccess;
    private final CombatActionOutputBoundary presenter;
    private final DiceRoller diceRoller;

    public CombatActionInteractor(
            CombatDataAccessInterface dataAccess,
            CombatActionOutputBoundary presenter,
            DiceRoller roller) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
        this.diceRoller = roller;
    }

    @Override
    public void execute(CombatActionInputData inputData) {
        CombatEncounter combat = dataAccess.getCombat();
        if (combat == null || combat.isDone()) {
            return;
        }

        PlayerCharacter character = combat.getCharacter();
        Monster monster = combat.getMonster();
        StringBuilder message = new StringBuilder();

        switch (inputData.getAction()) {
            case ATTACK:
                if (!combat.isPlayerTurn()) {
                    resolveMonsterAttack(combat, message);
                    combat.checkStatus();
                    if (!combat.isDone()) {
                        combat.setPlayerTurn(true);
                    }
                } else {
                    resolvePlayerAttack(character, monster, message);
                    combat.checkStatus();

                    // The view runs the monster's turn after a short pause.
                    if (!combat.isDone()) {
                        combat.setPlayerTurn(false);
                    }
                }

                CombatActionOutputData outputData = new CombatActionOutputData(monster.getName(),
                        character.getHealth(), monster.getCurrentHealth(), message.toString(),
                        combat.isPlayerTurn(), combat.isDone(),
                        combat.isDone() && character.isAlive());
                presenter.prepareSuccessView(outputData);
                break;
            case USE_ITEM:
                break;
        }
    }

    private void resolvePlayerAttack(PlayerCharacter character, Monster monster,
                                     StringBuilder message) {
        int attackingStat = character.getAttackingStat();
        String statName = getAttackingStatName(character, attackingStat);
        int attackRoll = diceRoller.roll(20) + (attackingStat - 10);

        message.append("\nYou attack using your ").append(statName).append(".");
        if (attackRoll >= monster.getArmorClass()) {
            int damage = diceRoller.roll(2, 4);
            monster.takeDamage(damage);
            message.append("\nYou rolled ").append(attackRoll).append(" and hit!")
                    .append("\nThe monster took ").append(damage).append(" damage.");
        } else {
            message.append("\nYou rolled ").append(attackRoll)
                    .append(" and missed the monster's AC of ")
                    .append(monster.getArmorClass()).append(".");
        }
    }

    private void resolveMonsterAttack(CombatEncounter combat, StringBuilder message) {
        PlayerCharacter character = combat.getCharacter();
        Monster monster = combat.getMonster();
        int attackRoll = diceRoller.roll(20) + (monster.getStats().getStrength() - 10);

        message.append("\n").append(monster.getName()).append(" attacks!");
        if (attackRoll >= character.getArmorClass()) {
            int damage = diceRoller.roll(2, 4);
            character.takeDamage(damage);
            message.append("\nIt rolled ").append(attackRoll).append(" and hit!")
                    .append("\nYou took ").append(damage).append(" damage.");
        } else {
            message.append("\nIt rolled ").append(attackRoll)
                    .append(" and missed your AC of ").append(character.getArmorClass())
                    .append(".");
        }
        combat.checkStatus();
    }

    @NotNull
    private static String getAttackingStatName(PlayerCharacter character, int characterAttackingStat) {
        String attackingStatName;
        if (character.getStats().getStrength() == characterAttackingStat) {
            attackingStatName = "strength";
        } else if (character.getStats().getDexterity() == characterAttackingStat) {
            attackingStatName = "dexterity";
        } else if (character.getStats().getConstitution() == characterAttackingStat) {
            attackingStatName = "constitution";
        } else if (character.getStats().getIntelligence() == characterAttackingStat) {
            attackingStatName = "intelligence";
        } else if (character.getStats().getWisdom() == characterAttackingStat) {
            attackingStatName = "wisdom";
        } else {
            attackingStatName = "charisma";
        }
        return attackingStatName;
    }
}
