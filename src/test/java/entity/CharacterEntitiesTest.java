package entity;

import entity.characters.CharacterClass;
import entity.characters.PlayerCharacter;
import entity.characters.Race;
import entity.characters.Stats;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the character entities used when creating a player character.
 */
class CharacterEntitiesTest {

    @Test
    void raceAndClassExposeTheirNamesAndStats() {
        Stats bonuses = new Stats(1, 2, 3, 4, 5, 6);
        Stats baseStats = new Stats(10, 11, 12, 13, 14, 15);
        Race race = new Race("Elf", bonuses);
        CharacterClass characterClass = new CharacterClass("Wizard", baseStats);

        assertEquals("Elf", race.getName());
        assertEquals(bonuses, race.getBonuses());
        assertEquals("Elf", race.toString());
        assertEquals("Wizard", characterClass.getName());
        assertEquals(baseStats, characterClass.getBaseStats());
        assertEquals(0, characterClass.getBonuses().getStrength());
        assertEquals(0, characterClass.getBonuses().getDexterity());
        assertEquals(0, characterClass.getBonuses().getConstitution());
        assertEquals(0, characterClass.getBonuses().getIntelligence());
        assertEquals(0, characterClass.getBonuses().getWisdom());
        assertEquals(0, characterClass.getBonuses().getCharisma());
        assertEquals("Wizard", characterClass.toString());
    }

    @Test
    void playerCharacterAddsClassBonusesToBaseAndRaceStats() {
        Race race = new Race("Elf", new Stats(0, 2, 0, 0, 0, 0));
        CharacterClass characterClass =
                new CharacterClass(
                        "Wizard",
                        new Stats(10, 10, 10, 10, 10, 10),
                        new Stats(0, 0, 0, 2, 0, 0));

        PlayerCharacter character = new PlayerCharacter(race, characterClass);

        assertEquals(10, character.getStats().getStrength());
        assertEquals(12, character.getStats().getDexterity());
        assertEquals(10, character.getStats().getConstitution());
        assertEquals(12, character.getStats().getIntelligence());
        assertEquals(10, character.getStats().getWisdom());
        assertEquals(10, character.getStats().getCharisma());
    }

    @Test
    void statsExposeValuesAndCanBeAdded() {
        Stats base = new Stats(8, 10, 12, 14, 13, 11);
        Stats bonuses = new Stats(1, 2, 3, 4, 5, 6);
        Stats combined = base.plus(bonuses);

        assertEquals(8, base.getStrength());
        assertEquals(10, base.getDexterity());
        assertEquals(12, base.getConstitution());
        assertEquals(14, base.getIntelligence());
        assertEquals(13, base.getWisdom());
        assertEquals(11, base.getCharisma());
        assertEquals(9, combined.getStrength());
        assertEquals(12, combined.getDexterity());
        assertEquals(15, combined.getConstitution());
        assertEquals(18, combined.getIntelligence());
        assertEquals(18, combined.getWisdom());
        assertEquals(17, combined.getCharisma());
        assertEquals("STR 8, DEX 10, CON 12, INT 14, WIS 13, CHA 11", base.toString());
    }

    @Test
    void playerCharacterStartsHealthyAndDamageCannotLowerHealthBelowZero() {
        Race race = new Race("Elf", new Stats(0, 2, 0, 0, 0, 0));
        CharacterClass characterClass = new CharacterClass(
                "Wizard", new Stats(8, 10, 12, 14, 13, 11));
        PlayerCharacter character = new PlayerCharacter(race, characterClass);

        assertSame(race, character.getRace());
        assertSame(characterClass, character.getCharacterClass());
        assertEquals(36, character.getHealth());
        assertEquals(16, character.getArmorClass());
        assertTrue(character.isAlive());

        character.takeDamage(5);
        assertEquals(31, character.getHealth());
        assertTrue(character.isAlive());

        character.takeDamage(100);
        assertEquals(0, character.getHealth());
        assertFalse(character.isAlive());

        character.takeDamage(1);
        assertEquals(0, character.getHealth());
    }

}
