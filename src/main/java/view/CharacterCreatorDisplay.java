package view;

import entity.characters.PlayerCharacter;

/** Defines the user-interface operations used to display character creation results. */
public interface CharacterCreatorDisplay {
  /** Displays the formatted character result. */
  void showCharacterCreated(String characterResult);

  /** Displays the formatted result and makes the created entity available to the game launcher. */
  default void showCharacterCreated(String characterResult, PlayerCharacter character) {
    showCharacterCreated(characterResult);
  }

  /** Displays an error produced while loading the catalog or creating a character. */
  void showError(String message);
}
