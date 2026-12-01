package data_access;

import entity.Item;

/**
 * A source of items for filling dungeon rooms.
 *
 * <p>DungeonFactory depends on this interface, not on the API class, so tests can
 * pass in fake items without using the internet (Dependency Inversion).</p>
 */
public interface ItemDataAccessInterface {

    /** The API's list of ordinary equipment, e.g. "equipment/longsword". */
    String EQUIPMENT = "equipment";

    /** The API's list of magic items, e.g. "magic-items/dragon-slayer". */
    String MAGIC_ITEMS = "magic-items";

    /**
     * Looks up one item.
     *
     * @param category EQUIPMENT or MAGIC_ITEMS
     * @param index    the item's index in the API, e.g. "chain-mail"
     * @return the item, or null if it could not be loaded
     */
    Item getItem(String category, String index);
}
