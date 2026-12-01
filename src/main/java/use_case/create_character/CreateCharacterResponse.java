package use_case.create_character;

import entity.characters.PlayerCharacter;
import entity.characters.Stats;

/** Represents the character data returned to the view. */
public class CreateCharacterResponse {
  private final String raceName;
  private final String className;
  private final Stats stats;
  private final PlayerCharacter character;

  /** Creates output data containing the selected names and calculated stats. */
  public CreateCharacterResponse(String raceName, String className, Stats stats) {
    this(raceName, className, stats, null);
  }

  /** Creates output data containing the selected names, calculated stats, and character. */
  public CreateCharacterResponse(
      String raceName, String className, Stats stats, PlayerCharacter character) {
    this.raceName = raceName;
    this.className = className;
    this.stats = stats;
    this.character = character;
  }

  /** Returns the name of the character's race. */
  public String getRaceName() {
    return raceName;
  }

  /** Returns the name of the character's class. */
  public String getClassName() {
    return className;
  }

  /** Returns the calculated ability scores. */
  public Stats getStats() {
    return stats;
  }

  /** Returns the created character instance for the game to use. */
  public PlayerCharacter getCharacter() {
    return character;
  }
}
