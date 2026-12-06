package use_case.combat.CombatAction;

import entity.CombatEncounter;
import entity.DiceRoller;
import entity.Item;
import entity.ItemType;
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
                Item item = character.getInventory().findItem(inputData.getItemName());
                if (item == null || item.getType() != ItemType.POTION) {
                    // Invalid item uses have no effect and do not use the player's turn.
                    break;
                }

                if (item.isHealingPotion()) {
                    character.heal(item.getValue());
                    message.append("\nYou used ").append(item.getName()).append(" and restored ")
                            .append(item.getValue()).append(" HP.");
                } else {
                    character.addCombatStatBonus(item.getEffectStat(), item.getValue());
                    message.append("\nYou used ").append(item.getName()).append(" and gained +")
                            .append(item.getValue()).append(" ").append(item.getEffectStat())
                            .append(" until combat ends.");
                }
                character.getInventory().removeItem(item);
                combat.setPlayerTurn(false);
                presenter.prepareSuccessView(new CombatActionOutputData(monster.getName(),
                        character.getHealth(), monster.getCurrentHealth(), message.toString(),
                        combat.isPlayerTurn(), combat.isDone(), combat.isDone() && character.isAlive()));
                break;
        }
    }

    private void resolvePlayerAttack(PlayerCharacter character, Monster monster,
                                     StringBuilder message) {
        int attackingStat = character.getAttackingStat();
        String statName = getAttackingStatName(character);
        int attackRoll = diceRoller.roll(20) + (attackingStat - 10);

        message.append("\nYou attack using your ").append(statName).append(".");
        if (attackRoll >= monster.getArmorClass()) {
            String playerClass = character.getCharacterClass().getName();
            int damageBoost = 0;
            for (Item item : character.getInventory().getItems()) {
                if (item.getType() == ItemType.WEAPON && item.getValue() < 0) {
                    damageBoost += Math.abs(item.getValue());
                }
            }
            int damage = getDamageDice(playerClass, diceRoller) + damageBoost;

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
        int attackRoll = diceRoller.roll(20) + ((monster.getAttackingStat() - 10) / 3);

        message.append("\n").append(monster.getName()).append(" attacks!");
        int armorClassBoost = 0;
        for (Item item : character.getInventory().getItems()) {
            if (item.getType() == ItemType.ARMOR && item.getValue() > 0) {
                armorClassBoost += item.getValue();
            }
        }
        if (attackRoll >= character.getArmorClass() + armorClassBoost) {
            int damage = diceRoller.roll(2, 6);
            character.takeDamage(damage);
            int damageReduction = 0;
            for (Item item : character.getInventory().getItems()) {
                if (item.getType() == ItemType.ARMOR && item.getValue() < 0) {
                    damageReduction += item.getValue();
                }
            }
            message.append("\nIt rolled ").append(attackRoll).append(" and hit!")
                    .append("\nYou took ").append(damage).append(" damage.")
                    .append("\n").append(damageReduction).append(" damage blocked by armour!");
        } else {
            message.append("\nIt rolled ").append(attackRoll)
                    .append(" and missed your AC of ").append(character.getArmorClass())
                    .append(".");
        }
        combat.checkStatus();
    }
    //Helper classes:
    /**
     *
     * @param character The player character
     * @return name of stat character uses for attack
     */
    @NotNull
    private static String getAttackingStatName(PlayerCharacter character) {
        String attackingStatName;
        if (character.getStatValue("Strength") == character.getHighestStat()) {
            attackingStatName = "strength";
        } else if (character.getStatValue("Dexterity") == character.getHighestStat()) {
            attackingStatName = "dexterity";
        } else if (character.getStatValue("Constitution") == character.getHighestStat()) {
            attackingStatName = "constitution";
        } else if (character.getStatValue("Intelligence") == character.getHighestStat()) {
            attackingStatName = "intelligence";
        } else if (character.getStatValue("Wisdom") == character.getHighestStat()) {
            attackingStatName = "wisdom";
        } else {
            attackingStatName = "charisma";
        }
        return attackingStatName;
    }

    /**
     *
     * @param characterClass The class of the character
     * @param diceRoller     diceroller object
     * @return damage calculation for specific class
     */
    private static int getDamageDice(String characterClass, DiceRoller diceRoller) {
        int damageRoll;
        switch (characterClass) {
            case "Barbarian":
            case "Paladin":
                damageRoll = diceRoller.roll(1, 12); break;
            case "Bard":
            case "Druid":
            case "Cleric":
                damageRoll = diceRoller.roll(1, 8); break;
            case "Monk":
            case "Wizard":
                damageRoll = diceRoller.roll(1, 10); break;
            case "Fighter":
            case "Ranger":
            case "Sorcerer":
                damageRoll = diceRoller.roll(2, 6); break;
            case "Rogue":
            case "Warlock":
                damageRoll = diceRoller.roll(3, 4); break;
            default: damageRoll = diceRoller.roll(1, 6); break;
        }
        return damageRoll;
    }
}
