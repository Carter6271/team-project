package entity.characters;

import entity.Inventory;
import entity.Item;
import entity.ItemType;

import static java.lang.Math.max;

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
        health = max(0, health - (damage + damageReduction));
    }
    public void heal(int heal){
        health = health + heal;
    }

    public boolean isAlive() {
        return health > 0;
    }

    public int getHealth() {
        return health;
    }

    public int getArmorClass() {
        return armorClass;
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
                max(max(stats.getStrength(), stats.getDexterity()),
                        max(stats.getConstitution(), stats.getIntelligence())),
                max(stats.getWisdom(), stats.getCharisma()));
        int weaponBonus = 0;
        for (Item item : inventory.getItems()) {
            if (item.getType() == ItemType.WEAPON && item.getValue() > 0) {
                weaponBonus += item.getValue();
            }
        }
        return highestStat + weaponBonus;
    }
    /**
     * Returns character's highest stat, without bonuses
    */
    public int getHighestStat() {
        return max(
                max(max(stats.getStrength(), stats.getDexterity()),
                        max(stats.getConstitution(), stats.getIntelligence())),
                max(stats.getWisdom(), stats.getCharisma()));
    }
}
