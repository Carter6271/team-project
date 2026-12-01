package data_access;

import entity.Item;

import java.util.Collections;
import java.util.List;

/**
 * A source of items for filling dungeon rooms.
 *
 * <p>The dungeon builders depend on this interface, not on the API class, so tests
 * can pass in fake items without using the internet (Dependency Inversion).</p>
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

    /**
     * Lists every item in an equipment category, as "category/index" strings such as
     * "equipment/club" or "magic-items/flame-tongue". Each can be split at the "/"
     * and passed to getItem().
     *
     * <p>This is a default method, so simple sources (like the fakes in tests)
     * only have to write getItem(). The default has no items to list.</p>
     *
     * @param equipmentCategory "weapon", "armor" or "potion"
     * @return the items in that category, or an empty list if they can't be loaded
     */
    default List<String> listItems(String equipmentCategory) {
        return Collections.emptyList();
    }
}
