package data_access;

import entity.Direction;
import entity.Dungeon;
import entity.Item;
import entity.ItemType;
import entity.Room;
import entity.characters.Monster;
import entity.characters.Stats;
import interface_adapter.Dnd5eCatalogGateway;
import use_case.CatalogGateway;

import java.util.Arrays;
import java.util.Random;

/**
 * Builds the first floor of the dungeon.
 *
 * <p>The rooms and how they connect are our own design, because the D&D 5e API has
 * no maps or rooms. Everything inside the rooms comes from the API
 * (https://www.dnd5eapi.co/): the items through Dnd5eItemDataAccessObject, and the
 * monster through the team's CatalogGateway. If the API can't be reached, each
 * room falls back to a hard-coded version of the same thing, so the game still works.</p>
 *
 * <p>This is an example of the Factory pattern: it hides the details of building
 * and connecting rooms behind one method call.</p>
 *
 * <p>Map of floor 1:</p>
 * <pre>
 *              [Armory]
 *                 |
 *  [Library] - [Great Hall] - [Shrine]
 *                 |              |
 *            [Entrance]      [Goblin Den]
 * </pre>
 */
public final class DungeonFactory {

    /** Seed for floor 1's item bonuses, so floor 1 is the same on every run (handy for demos). */
    private static final long FLOOR_ONE_ITEM_SEED = 207;

    /** Only static methods, so this class is never instantiated. */
    private DungeonFactory() {
    }

    /**
     * Builds the first floor, loading its items and monster from the D&D 5e API.
     *
     * @return the first floor, with the character at the Entrance
     */
    public static Dungeon createFloorOne() {
        return createFloorOne(new Dnd5eItemDataAccessObject(), new Dnd5eCatalogGateway());
    }

    /**
     * Builds the first floor using the given monster source, and loads items from
     * the D&D 5e API. Kept so callers that only have a CatalogGateway (like
     * ExploreMain) still work.
     *
     * @param catalog where to load monsters from
     * @return the first floor, with the character at the Entrance
     */
    public static Dungeon createFloorOne(CatalogGateway catalog) {
        return createFloorOne(new Dnd5eItemDataAccessObject(), catalog);
    }
  
    /**
     * Builds the first floor, loading its contents from the given sources.
     * Tests use this to pass in fake sources instead of the real API.
     *
     * @param items    where to load items from
     * @param monsters where to load monsters from
     * @return the first floor, with the character at the Entrance
     */
    public static Dungeon createFloorOne(ItemDataAccessInterface items, CatalogGateway monsters) {
        // Rolls each item's random bonus (see ItemFactory).
        Random effects = new Random(FLOOR_ONE_ITEM_SEED);

        // 1. Create the rooms.
        Room entrance = new Room("Entrance",
                "Cold air drifts up a crumbling stone stairway. Torches gutter in iron sconces, "
                        + "and the floor is scratched by the claws of something that passed recently.");
        Room hall = new Room("Great Hall",
                "A vaulted hall with a cracked marble floor. Faded banners of a forgotten "
                        + "kingdom hang from the rafters. Passages lead in every direction.");
        Room armory = new Room("Armory",
                "Racks of rusted weapons line the walls. Most are useless, but a few pieces "
                        + "still gleam with a faint magical light.");
        Room library = new Room("Library",
                "Toppled shelves and scattered scrolls fill this dusty room. A reading desk "
                        + "holds a single unbroken vial.");
        Room shrine = new Room("Shrine",
                "A small shrine to a long-forgotten god. Candles still burn on the altar, "
                        + "though no one has lit them in centuries.");
        Room goblinDen = new Room("Goblin Den",
                "The stench of smoke and rotten meat fills this cramped cave. Bones are piled in the corner.");

        // 2. Connect them, following the map above. connect() also adds the door back.
        entrance.connect(Direction.NORTH, hall);
        hall.connect(Direction.NORTH, armory);
        hall.connect(Direction.WEST, library);
        hall.connect(Direction.EAST, shrine);
        shrine.connect(Direction.SOUTH, goblinDen);

        // Stairs down to floor 2 (Use Case 2, extension 4b). They're in the Library,
        // a dead end with no monster, so they can be reached before combat is connected.
        library.setStairsDown(true);

        // 3. Put items in the rooms. Each item is loaded from the API by its category
        //    and index; the Item after it is the fallback if the API can't be reached.
        entrance.addItem(loadItem(items, effects, ItemDataAccessInterface.MAGIC_ITEMS, "potion-of-healing-common",
                new Item("Potion of Healing",
                        "You regain 2d4 + 2 hit points when you drink this potion. "
                                + "The potion's red liquid glimmers when agitated.",
                        ItemType.POTION, 2)));
        armory.addItem(loadItem(items, effects, ItemDataAccessInterface.EQUIPMENT, "longsword",
                new Item("Longsword", "Martial melee weapon. Damage: 1d8 slashing.",
                        ItemType.WEAPON, 5)));
        armory.addItem(loadItem(items, effects, ItemDataAccessInterface.EQUIPMENT, "chain-mail",
                new Item("Chain Mail", "Heavy armor. Sets your Armor Class to 16.",
                        ItemType.ARMOR, 6)));
        library.addItem(loadItem(items, effects, ItemDataAccessInterface.MAGIC_ITEMS, "potion-of-heroism",
                new Item("Potion of Heroism",
                        "For 1 hour after drinking it, you gain 10 temporary hit points "
                                + "and are under the effect of the bless spell.",
                        ItemType.POTION, 6)));
        shrine.addItem(loadItem(items, effects, ItemDataAccessInterface.MAGIC_ITEMS, "dragon-slayer",
                new Item("Dragon Slayer",
                        "You gain a +1 bonus to attack and damage rolls made with this magic weapon. "
                                + "When you hit a dragon with it, the dragon takes an extra 3d6 damage.",
                        ItemType.WEAPON, 6)));
        shrine.addItem(loadItem(items, effects, ItemDataAccessInterface.EQUIPMENT, "shield",
                new Item("Shield", "A shield. +2 to Armor Class.", ItemType.ARMOR, 2)));

        // 4. Add a monster, so walking into the Goblin Den triggers combat (extension 4a).
        //    The fallback uses the D&D 5e goblin's real numbers: 7 HP, AC 15,
        //    STR 8, DEX 14, CON 10, INT 10, WIS 8, CHA 8.
        goblinDen.setMonster(loadMonster(monsters, "goblin",
                new Monster("Goblin", "goblin", 7, 15, new Stats(8, 14, 10, 10, 8, 8))));

        // 5. Create floor 1, with the character starting at the Entrance.
        return new Dungeon(1,
                Arrays.asList(entrance, hall, armory, library, shrine, goblinDen),
                entrance);
    }
  

    /**
     * Loads an item, or uses the fallback if loading fails, then gives it a random
     * effect and a short description (see ItemFactory).
     *
     * @param items    where to load it from
     * @param effects  rolls the item's random bonus
     * @param category EQUIPMENT or MAGIC_ITEMS
     * @param index    the item's index in the API
     * @param fallback the item to use if loading fails
     * @return the loaded item, or the fallback
     */
    private static Item loadItem(ItemDataAccessInterface items, Random effects, String category,
                                 String index, Item fallback) {
        Item item = items.getItem(category, index);
        return ItemFactory.withRandomEffect(item != null ? item : fallback, effects);
    }

    /**
     * Loads a monster through the team's CatalogGateway, or uses the fallback if
     * that fails (e.g. no internet). The gateway reports problems by throwing an
     * exception, so we catch it here instead of letting the game crash.
     *
     * @param monsters where to load it from
     * @param index    the monster's index in the API
     * @param fallback the monster to use if loading fails
     * @return the loaded monster, or the fallback
     */
    private static Monster loadMonster(CatalogGateway monsters, String index, Monster fallback) {
        try {
            Monster monster = monsters.getMonster(index);
            return monster != null ? monster : fallback;
        }
        catch (RuntimeException e) {
            return fallback;
        }
    }
}
