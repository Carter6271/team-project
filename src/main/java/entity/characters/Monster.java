package entity.characters;

import static java.lang.Math.max;

public class Monster {
    private String name;
    private String index;
    private int health;
    private int maxHealth;
    private int armorClass;
    private final Stats stats;

    public Monster(String name, String index, int maxHealth, int armorClass, Stats stats) {
        this.name = name;
        this.index = index;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.armorClass = armorClass;
        this.stats = stats;
    }

    @Override
    public String toString() {return name;}

    public void takeDamage(int damage) {
        health = max(0, health - damage);
    }

    public boolean isAlive() {
        return health > 0;
    }

    public String getName() {
        return name;
    }

    public int getCurrentHealth() {
        return health;
    }

    public int getArmorClass() {return armorClass;}

    public Stats getStats() {return stats;}

    /**
     * Returns the stat used to attack for the monster.
     */
    public int getAttackingStat() {
        return max(
                max(max(stats.getStrength(), stats.getDexterity()),
                        max(stats.getConstitution(), stats.getIntelligence())),
                max(stats.getWisdom(), stats.getCharisma()));
    }
}
