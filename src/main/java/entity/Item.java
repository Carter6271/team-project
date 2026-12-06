package entity;

/**
 * A magical item lying in a room or carried in an inventory.
 *
 * <p>What the value means depends on the type:</p>
 * <ul>
 *   <li>WEAPON: added to the character's attacking stat or damage while carried.</li>
 *   <li>ARMOR: added to the character's Armor Class or nullifies damage while carried.</li>
 *   <li>POTION: used up in combat. If effectStat is null it restores that many HP;
 *       otherwise it adds that much to the named stat (e.g. "Strength") for the fight.</li>
 * </ul>
 *
 * <p>Items are immutable (all fields are final): once created, an item never
 * changes. Only its location (room or inventory) changes.</p>
 */
public class Item {
    /** Name shown to the player, e.g. "Potion of Healing". */
    private final String name;
    /** Longer text shown when the player examines the item (Use Case 2, step 6). */
    private final String description;
    /** Weapon, armor or potion. */
    private final ItemType type;
    /** How powerful the item is (see the class comment for what it means per type). */
    private final int value;
    /** For stat potions, the stat they boost (e.g. "Strength"); null for everything else. */
    private final String effectStat;

    /**
     * Creates an item.
     *
     * @param name        the item's name
     * @param description what the item does
     * @param type        weapon, armor or potion
     * @param value       the item's power
     */
    public Item(String name, String description, ItemType type, int value) {
        this(name, description, type, value, null);
    }

    /**
     * Creates an item that may boost a stat (used for stat potions).
     *
     * @param name        the item's name
     * @param description what the item does
     * @param type        weapon, armor or potion
     * @param value       the item's power
     * @param effectStat  the stat a potion boosts, e.g. "Strength", or null
     */
    public Item(String name, String description, ItemType type, int value, String effectStat) {
        this.name = name;
        this.description = description;
        this.type = type;
        this.value = value;
        this.effectStat = effectStat;
    }

    /**
     * For stat potions, which stat they boost.
     *
     * @return e.g. "Strength", or null for healing potions, weapons and armor
     */
    public String getEffectStat() {
        return effectStat;
    }

    /**
     * Checks whether this is a potion that restores HP.
     *
     * @return true for potions with no stat to boost
     */
    public boolean isHealingPotion() {
        return type == ItemType.POTION && effectStat == null;
    }

    /** @return the item's name */
    public String getName() {
        return name;
    }

    /** @return the item's description */
    public String getDescription() {
        return description;
    }

    /** @return weapon, armor or potion */
    public ItemType getType() {
        return type;
    }

    /** @return the item's power */
    public int getValue() {
        return value;
    }

    /**
     * Readable form for debugging, e.g. "Longsword (WEAPON, 8)".
     *
     * @return a short summary of the item
     */
    @Override
    public String toString() {
        return name + " (" + type + ", " + value + ")";
    }
}
