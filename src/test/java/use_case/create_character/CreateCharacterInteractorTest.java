package use_case.create_character;

import entity.characters.CharacterClass;
import entity.characters.Monster;
import entity.characters.PlayerCharacter;
import entity.characters.Race;
import entity.characters.Stats;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.CatalogGateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Tests for creating characters from the available race and class catalogs.
 */
class CreateCharacterInteractorTest {
    private Race elf;
    private CharacterClass wizard;
    private CatalogGateway catalog;

    @BeforeEach
    void setUp() {
        elf = new Race("Elf", new Stats(0, 2, 0, 0, 0, 0));
        wizard =
                new CharacterClass(
                        "Wizard",
                        new Stats(8, 10, 12, 14, 13, 11),
                        new Stats(0, 0, 0, 2, 0, 0));
        catalog =
                new CatalogGateway() {
                    @Override
                    public List<Race> getRaces() {
                        return Arrays.asList(elf);
                    }

                    @Override
                    public List<CharacterClass> getClasses() {
                        return Arrays.asList(wizard);
                    }

                    @Override
                    public List<Monster> getMonsters() {
                        return Collections.emptyList();
                    }

                    @Override
                    public Monster getMonster(String index) {
                        return null;
                    }
                };
    }

    @Test
    void createsCharacterAndPresentsCombinedStats() {
        RecordingOutput output = new RecordingOutput();

        new CreateCharacterInteractor(catalog, output)
                .execute(new CreateCharacterRequest("Elf", "Wizard"));

        assertNotNull(output.response);
        assertNull(output.error);
        assertEquals("Elf", output.response.getRaceName());
        assertEquals("Wizard", output.response.getClassName());
        assertEquals(8, output.response.getStats().getStrength());
        assertEquals(12, output.response.getStats().getDexterity());
        assertEquals(12, output.response.getStats().getConstitution());
        assertEquals(16, output.response.getStats().getIntelligence());
        assertEquals(13, output.response.getStats().getWisdom());
        assertEquals(11, output.response.getStats().getCharisma());

        PlayerCharacter character = output.response.getCharacter();
        assertNotNull(character);
        assertSame(elf, character.getRace());
        assertSame(wizard, character.getCharacterClass());
        assertSame(character.getStats(), output.response.getStats());
    }

    @Test
    void unknownRacePresentsErrorWithoutCreatingCharacter() {
        RecordingOutput output = new RecordingOutput();

        new CreateCharacterInteractor(catalog, output)
                .execute(new CreateCharacterRequest("Dwarf", "Wizard"));

        assertNull(output.response);
        assertEquals("Unknown race: Dwarf", output.error);
    }

    @Test
    void unknownClassPresentsErrorWithoutCreatingCharacter() {
        RecordingOutput output = new RecordingOutput();

        new CreateCharacterInteractor(catalog, output)
                .execute(new CreateCharacterRequest("Elf", "Fighter"));

        assertNull(output.response);
        assertEquals("Unknown class: Fighter", output.error);
    }

    @Test
    void responseCanBeCreatedWithoutCharacterForCompatibility() {
        Stats stats = new Stats(8, 10, 12, 14, 13, 11);

        CreateCharacterResponse response = new CreateCharacterResponse("Elf", "Wizard", stats);

        assertEquals("Elf", response.getRaceName());
        assertEquals("Wizard", response.getClassName());
        assertSame(stats, response.getStats());
        assertNull(response.getCharacter());
    }

    /**
     * Records whichever output the interactor presents and rejects duplicate output.
     */
    private static class RecordingOutput implements CreateCharacterOutput {
        private CreateCharacterResponse response;
        private String error;

        @Override
        public void presentCreated(CreateCharacterResponse response) {
            assertNull(this.response, "Character should only be presented once");
            assertNull(error, "A failed request should not also present a character");
            this.response = response;
        }

        @Override
        public void presentError(String message) {
            assertNull(error, "Error should only be presented once");
            assertNull(response, "A failed request should not also present a character");
            assertTrue(message != null && !message.isEmpty());
            error = message;
        }
    }
}
