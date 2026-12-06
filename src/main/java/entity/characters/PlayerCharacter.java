package entity.characters;

import entity.Inventory;
import entity.Item;
import entity.ItemType;

import java.util.HashMap;
import java.util.Map;

import static java.lang.Math.max;
import static java.lang.Math.min;

/**
 * This entity represents the player character. It contains attributes like the player's chosen
 * race, character class, and stats.
 */
public class PlayerCharacter {
    private static final int DEFAULT_INVENTORY_CAPACITY = 10;

    private int health;
    private int maxHealth;
    private int armorClass;
    private final Race race;
    private final CharacterClass characterClass;
    private final Stats stats;
    private Inventory inventory = new Inventory(DEFAULT_INVENTORY_CAPACITY);
    private final Map<String, Integer> combatStatBonuses = new HashMap<>();

    /**
     * Creates a player character.
     *
     * @param race           the race of the character
     * @param characterClass the character class of the character
     */
    public PlayerCharacter(Race race, CharacterClass characterClass) {
        this.race = race;
        this.characterClass = characterClass;
        this.stats = characterClass.getBaseStats()
                .plus(characterClass.getBonuses())
                .plus(race.getBonuses());
        this.maxHealth = this.stats.getConstitution() * 3;
        this.health = this.maxHealth;
        this.armorClass = 10 + (this.stats.getDexterity() / 2);
    }

    public void takeDamage(int damage) {
        int damageReduction = 0;
        for (Item item : inventory.getItems()) {
            if (item.getType() == ItemType.ARMOR && item.getValue() < 0) {
                damageReduction += item.getValue();
            }
        }
        health = max(0, health - max(0, (damage + damageReduction)));
    }
    public void heal(int heal){
        health = min(maxHealth, (health + heal));
    }

    public boolean isAlive() {
        return health > 0;
    }

    public int getHealth() {
        return health;
    }

    public int getArmorClass() {
        return 10 + getStatValue("Dexterity") / 2;
    }

    /**
     * Returns the character's race.
     */
    public Race getRace() {
        return race;
    }

    /**
     * Returns the character's class.
     */
    public CharacterClass getCharacterClass() {
        return characterClass;
    }

    /**
     * Returns the player character's saved stats.
     *
     * @return the stats of the player character
     */
    public Stats getStats() {
        return stats;
    }

    /** Returns the inventory. */
    public Inventory getInventory() {
        return inventory;
    }

    /** Attaches this character to the inventory used by the current game session. */
    public void setInventory(Inventory inventory) {
        if (inventory == null) {
            throw new IllegalArgumentException("Inventory required");
        }
        this.inventory = inventory;
    }

    /**
     * Returns the stat used to attack for the player character.
     */
    public int getAttackingStat() {
        int highestStat = max(
                max(max(getStatValue("Strength"), getStatValue("Dexterity")),
                        max(getStatValue("Constitution"), getStatValue("Intelligence"))),
                max(getStatValue("Wisdom"), getStatValue("Charisma")));
        int weaponBonus = 0;
        for (Item item : inventory.getItems()) {
            if (item.getType() == ItemType.WEAPON && item.getValue() > 0) {
                weaponBonus += item.getValue();
            }
        }
        return highestStat + weaponBonus;
    }
    /** Returns the highest effective stat, including active combat potion bonuses. */
    public int getHighestStat() {
        return max(
                max(max(getStatValue("Strength"), getStatValue("Dexterity")),
                        max(getStatValue("Constitution"), getStatValue("Intelligence"))),
                max(getStatValue("Wisdom"), getStatValue("Charisma")));
    }

    /** Returns the base score plus any temporary bonus active in combat. */
    public int getStatValue(String statName) {
        int baseValue;
        switch (statName) {
            case "Strength":
                baseValue = stats.getStrength();
                break;
            case "Dexterity":
                baseValue = stats.getDexterity();
                break;
            case "Constitution":
                baseValue = stats.getConstitution();
                break;
            case "Intelligence":
                baseValue = stats.getIntelligence();
                break;
            case "Wisdom":
                baseValue = stats.getWisdom();
                break;
            case "Charisma":
                baseValue = stats.getCharisma();
                break;
            default:
                throw new IllegalArgumentException("Unknown stat: " + statName);
        }
        return baseValue + combatStatBonuses.getOrDefault(statName, 0);
    }

    /** Adds a stat bonus that lasts until the current combat encounter ends. */
    public void addCombatStatBonus(String statName, int bonus) {
        if (bonus <= 0) {
            throw new IllegalArgumentException("Combat stat bonus must be positive");
        }
        getStatValue(statName); // Validate the stat name before storing it.
        combatStatBonuses.merge(statName, bonus, Integer::sum);
    }

    /** Removes all temporary stat bonuses when combat ends. */
    public void clearCombatStatBonuses() {
        combatStatBonuses.clear();
    }
}
