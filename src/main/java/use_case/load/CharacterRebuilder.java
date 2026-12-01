package use_case.load;

import entity.characters.CharacterClass;
import entity.characters.PlayerCharacter;
import entity.characters.Race;
import use_case.CatalogGateway;

/**
 * Turns a saved race name, class name and health back into a playable character.
 */
public class CharacterRebuilder {
    private final CatalogGateway catalog;

    public CharacterRebuilder(CatalogGateway catalog) {
        this.catalog = catalog;
    }

    /**
     * @return the rebuilt character, or null if the save can't be used
     *         (dead character, or the race/class isn't in the catalog)
     */
    public PlayerCharacter rebuild(String raceName, String className, int health) {
        if (health <= 0) {
            return null;
        }

        Race race = null;
        for (Race r : catalog.getRaces()) {
            if (r.getName().equals(raceName)) {
                race = r;
            }
        }
        CharacterClass characterClass = null;
        for (CharacterClass c : catalog.getClasses()) {
            if (c.getName().equals(className)) {
                characterClass = c;
            }
        }
        if (race == null || characterClass == null) {
            return null;
        }

        // A new character starts at full health; knock it down to the saved value.
        PlayerCharacter character = new PlayerCharacter(race, characterClass);
        int damage = character.getHealth() - health;
        if (damage > 0) {
            character.takeDamage(damage);
        }
        return character;
    }
}