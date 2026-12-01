package use_case.load;

import entity.characters.CharacterClass;
import entity.characters.Monster;
import entity.characters.PlayerCharacter;
import entity.characters.Race;
import entity.characters.Stats;
import org.junit.jupiter.api.Test;
import use_case.CatalogGateway;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CharacterRebuilderTest {

    // Fake catalog: one race and one class, no network.
    // Wizard has 12 constitution and Elf adds 3, so a new character has 15 * 3 = 45 health.
    private static class FakeCatalog implements CatalogGateway {
        @Override
        public List<Race> getRaces() {
            List<Race> races = new ArrayList<>();
            races.add(new Race("Elf", new Stats(1, 2, 3, 4, 5, 6)));
            return races;
        }

        @Override
        public List<CharacterClass> getClasses() {
            List<CharacterClass> classes = new ArrayList<>();
            classes.add(new CharacterClass("Wizard", new Stats(10, 11, 12, 13, 14, 15)));
            return classes;
        }

        @Override
        public List<Monster> getMonsters() {
            return new ArrayList<>();
        }

        @Override
        public Monster getMonster(String index) {
            return null;
        }
    }

    private final CharacterRebuilder rebuilder = new CharacterRebuilder(new FakeCatalog());

    @Test
    void rebuildsWithSavedRaceClassAndHealth() {
        PlayerCharacter character = rebuilder.rebuild("Elf", "Wizard", 20);

        assertNotNull(character);
        assertEquals("Elf", character.getRace().getName());
        assertEquals("Wizard", character.getCharacterClass().getName());
        assertEquals(20, character.getHealth());
    }

    @Test
    void fullHealthSaveStaysFull() {
        PlayerCharacter character = rebuilder.rebuild("Elf", "Wizard", 45);

        assertEquals(45, character.getHealth());
    }

    @Test
    void healthAboveMaxIsCappedAtFull() {
        // A save can't make a character stronger than a new one.
        PlayerCharacter character = rebuilder.rebuild("Elf", "Wizard", 999);

        assertEquals(45, character.getHealth());
    }

    @Test
    void deadCharacterReturnsNull() {
        assertNull(rebuilder.rebuild("Elf", "Wizard", 0));
    }

    @Test
    void unknownRaceReturnsNull() {
        assertNull(rebuilder.rebuild("Dragonborn", "Wizard", 20));
    }

    @Test
    void unknownClassReturnsNull() {
        assertNull(rebuilder.rebuild("Elf", "Barbarian", 20));
    }
}