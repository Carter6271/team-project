package use_case.combat.StartCombat;

import entity.CombatEncounter;
import entity.DiceRoller;
import entity.characters.Monster;
import entity.characters.PlayerCharacter;
import use_case.combat.CombatDataAccessInterface;

public class StartCombatInteractor implements StartCombatInputBoundary {
    private final CombatDataAccessInterface dataAccess;
    private final StartCombatOutputBoundary presenter;
    private final DiceRoller diceRoller;

    public StartCombatInteractor(
            CombatDataAccessInterface dataAccess,
            StartCombatOutputBoundary presenter,
            DiceRoller diceRoller) {

        this.dataAccess = dataAccess;
        this.presenter = presenter;
        this.diceRoller = diceRoller;
    }

    @Override
    public void execute(StartCombatInputData inputData) {
        PlayerCharacter character = inputData.getCharacter();
        Monster monster = inputData.getMonster();

        /* Rolls initiative to find who goes first. Player has slight edvantage with bonus calculation*/
        int playerInitiative = diceRoller.roll(20) + (character.getStats().getDexterity() - 10);
        int monsterInitiative = diceRoller.roll(20) + ((monster.getStats().getDexterity() - 10) / 2);

        boolean playerTurn = playerInitiative >= monsterInitiative;
        StringBuilder message = new StringBuilder();

        dataAccess.saveCombat(new CombatEncounter(character, monster, playerTurn));

        message.append("You started combat with ").append(monster.getName());
        if (playerTurn)  {
            message.append("\n You got a ")
                    .append(playerInitiative)
                    .append(" and monster got a ")
                    .append(monsterInitiative)
                    .append(" on intitiative. You go first!");
        } else {
            message.append("\n You got a ")
                    .append(playerInitiative)
                    .append(" and monster got a ")
                    .append(monsterInitiative)
                    .append(" on intitiative. Monster goes first!");
        }
        StartCombatOutputData outputData = new StartCombatOutputData(monster.getName(),
                                                            character.getHealth(), monster.getCurrentHealth(),
                                                            message.toString(), playerTurn,
                                                            false, false);

        presenter.prepareSuccessView(outputData);
    }
}
