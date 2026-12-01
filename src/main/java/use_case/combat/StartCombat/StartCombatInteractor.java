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

        if (!character.isAlive() || !monster.isAlive()) {
            //TODO display error
        }

        CombatEncounter combat = new CombatEncounter(character, monster);

        StartCombatOutputData outputData = new StartCombatOutputData(monster.getName(),
                                                            character.getHealth(), monster.getCurrentHealth(),
                                                            "You started combat with " + monster.getName(),
                                                            false, false);
        presenter.prepareSuccessView(outputData);
    }
}
