package entity.characters;

/**
 * This entity stores information about a character class fetched from the DnD5e API. It includes
 * the name of the character class and its base stats.
 */
public final class CharacterClass {
    private final String name;
    private final Stats baseStats;
    private final Stats bonuses;

    /**
     * Creates a character class.
     *
     * @param name      the name of the character class
     * @param baseStats the base stats of the character class
     */
    public CharacterClass(String name, Stats baseStats) {
        this(name, baseStats, new Stats(0, 0, 0, 0, 0, 0));
    }

    /**
     * Creates a character class with its base stats and ability-score bonuses.
     *
     * @param name      the name of the character class
     * @param baseStats the base stats of the character class
     * @param bonuses   the ability-score bonuses granted by this class
     */
    public CharacterClass(String name, Stats baseStats, Stats bonuses) {
        this.name = name;
        this.baseStats = baseStats;
        this.bonuses = bonuses;
    }

    /**
     * Returns this class's display name.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the ability scores associated with this class.
     */
    public Stats getBaseStats() {
        return baseStats;
    }

    /**
     * Returns the ability-score bonuses associated with this class.
     */
    public Stats getBonuses() {
        return bonuses;
    }

    /**
     * Returns the class name for display in selection controls.
     */
    @Override
    public String toString() {
        return name;
    }
}
