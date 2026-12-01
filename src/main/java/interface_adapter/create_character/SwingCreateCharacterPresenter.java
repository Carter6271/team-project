package interface_adapter.create_character;

import javax.swing.SwingUtilities;
import use_case.create_character.CreateCharacterOutput;
import use_case.create_character.CreateCharacterResponse;
import view.CharacterCreatorDisplay;

/** Presents character creation results through a Swing display. */
public final class SwingCreateCharacterPresenter implements CreateCharacterOutput {
  private final CharacterCreatorDisplay display;

  /** Creates a presenter that updates the given Swing display. */
  public SwingCreateCharacterPresenter(CharacterCreatorDisplay display) {
    if (display == null) {
      throw new IllegalArgumentException("Character creator display required");
    }
    this.display = display;
  }

  /** Schedules the created-character result to be displayed on Swing's event thread. */
  @Override
  public void presentCreated(CreateCharacterResponse response) {
    String characterResult =
        "<html><b>"
            + response.getRaceName()
            + " "
            + response.getClassName()
            + "</b><br>"
            + response.getStats()  // note Stats.toString() is implicitly called here
            + "</html>";
    SwingUtilities.invokeLater(
        () -> display.showCharacterCreated(characterResult, response.getCharacter()));
  }

  /** Schedules an error message to be displayed on Swing's event thread. */
  @Override
  public void presentError(String message) {
    SwingUtilities.invokeLater(() -> display.showError(message));
  }
}
