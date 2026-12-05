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
import use_case.explore.FloorGenerator;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Builds dungeon floors. Floor 1 is the hand-made floor from DungeonFactory;
 * floors 2, 3, ... are random, so every playthrough is different.
 *
 * <p>How a random floor is built:</p>
 * <ol>
 *   <li>Rooms are picked from a pool of room types (the API has no rooms, so we write them).</li>
 *   <li>They're placed on a grid, each next to an existing room, so North/South/East/West
 *       always make sense and every room can be reached.</li>
 *   <li>Each room gets 1-2 random weapons, armor or potions from the D&D 5e API.</li>
 *   <li>Some rooms get a monster (more on deeper floors), and the room farthest from the
 *       start gets stairs down.</li>
 * </ol>
 *
 * <p>Deeper floors have more rooms and more monsters. If the API can't be reached, hard-coded items and a
 * goblin are used instead, so the game still works offline.</p>
 */
public class RandomDungeonGenerator implements FloorGenerator {
    /** A floor has this many rooms plus its floor number (floor 2 has 6 rooms). */
    private static final int BASE_ROOMS = 4;
    /** Floors never get bigger than this. */
    private static final int MAX_ROOMS = 12;
    /** Every this many floors, one more room gets a monster. */
    private static final int FLOORS_PER_EXTRA_MONSTER = 2;
    /** How many random API items to try before using a hard-coded one. */
    private static final int ITEM_ATTEMPTS = 3;

    /** The API's equipment categories we put in rooms. */
    private static final String[] ITEM_CATEGORIES = {"weapon", "armor", "potion"};

    /**
     * Which monsters can appear, by API index. Monsters are Use Case 3 (combat),
     * so this list is easy to change; for now every list includes every monster of CR (challenge rating) 0.25.
     */
    private static final String[] MONSTER_INDEXES = {
            "acolyte", "axe-beak", "blink-dog", "boar", "constrictor-snake", "draft-horse",
            "dretch", "drow", "elk", "flying-sword", "giant-badger", "giant-bat",
            "giant-centipede", "giant-frog", "giant-lizard", "giant-owl",
            "giant-poisonous-snake", "giant-wolf-spider", "goblin", "grimlock", "panther",
            "pseudodragon", "riding-horse", "skeleton", "sprite", "steam-mephit",
            "swarm-of-bats", "swarm-of-rats", "swarm-of-ravens", "violet-fungus", "wolf",
            "zombie"
    };

    /** Name and description of the room where each new floor starts. */
    private static final String[] START_ROOM = {"Stair Landing",
        "The stairs from the floor above end in this cramped landing. The air is colder down here."};

    /** The pool of room types: {name, description}. */
    private static final String[][] ROOM_TYPES = {
        {"Guard Room", "Overturned tables and broken spears litter the floor. "
            + "Whoever kept watch here left in a hurry."},
        {"Crypt", "Stone coffins line the walls, their lids carved with faded names. "
            + "Something has disturbed the dust."},
        {"Flooded Cellar", "Black water reaches your ankles. Crates float in the corners, "
            + "and the walls drip steadily."},
        {"Old Kitchen", "A cold hearth, rusted pots and the smell of something that "
            + "spoiled long ago."},
        {"Barracks", "Rows of rotting bunks. A tattered banner hangs over the doorway."},
        {"Treasure Vault", "A heavy door hangs open on broken hinges. "
            + "Most of the shelves have been emptied, but not all."},
        {"Fungus Cave", "Glowing mushrooms cover the walls in pale blue light. "
            + "The ground is soft underfoot."},
        {"Collapsed Hall", "Half of this hall has fallen in. "
            + "You squeeze between the rubble and the remaining pillars."},
        {"Alchemy Lab", "Cracked flasks and stained tables. "
            + "A few sealed bottles survived whatever happened here."},
        {"Prison Cells", "Rusted bars and empty shackles. "
            + "Scratches on the walls count days no one is counting anymore."},
        {"Chapel", "A small chapel with a cracked altar. "
            + "Faded paintings of saints watch from the walls."},
        {"Forge", "An anvil and a cold furnace. Tools still hang on the wall "
            + "as if the smith just stepped out."},
        {"Bone Pit", "A shallow pit filled with old bones. Something gnawed on them."},
        {"Map Room", "A great table holds a carved map of the dungeon. "
            + "The lower levels are marked with warnings."},
    };

    /** Where items come from (normally the D&D 5e API). */
    private final ItemDataAccessInterface items;
    /** Where monsters come from (normally the team's D&D 5e catalog gateway). */
    private final CatalogGateway monsters;
    /** All the random choices. Tests pass a seeded Random to get the same floor every time. */
    private final Random random;

    /** Creates a generator that uses the D&D 5e API. */
    public RandomDungeonGenerator() {
        // A fixed seed: floors 2, 3, ... are the same every time the game starts.
        // or use new Random() to make every run different again.
        this(new Dnd5eItemDataAccessObject(), new Dnd5eCatalogGateway(), new Random(7));
    }

    /**
     * Creates a generator with the given sources (useful for tests).
     *
     * @param items    where to load items from
     * @param monsters where to load monsters from
     * @param random   source of random choices
     */
    public RandomDungeonGenerator(ItemDataAccessInterface items, CatalogGateway monsters, Random random) {
        this.items = items;
        this.monsters = monsters;
        this.random = random;
    }

    /**
     * Builds a floor: the hand-made floor for floor 1, a random floor otherwise.
     *
     * @param floorNumber which floor to build
     * @return the new floor, with the character in its first room
     */
    @Override
    public Dungeon generateFloor(int floorNumber) {
        if (floorNumber <= 1) {
            return DungeonFactory.createFloorOne(items, monsters);
        }
        int roomCount = Math.min(BASE_ROOMS + floorNumber, MAX_ROOMS);

        // 1. Lay out the rooms on a grid, starting from the landing.
        List<Room> rooms = layOutRooms(roomCount);
        Room start = rooms.get(0);

        // 2. Stairs go in the room farthest from the start, so the player has to explore.
        Room stairsRoom = farthestFrom(start, rooms);
        stairsRoom.setStairsDown(true);

        // 3. Put monsters in random rooms that aren't the start or the stairs.
        //    Deeper floors have more of them (see monsterCountFor).
        List<Room> monsterCandidates = new ArrayList<>(rooms);
        monsterCandidates.remove(start);
        monsterCandidates.remove(stairsRoom);
        int monsterCount = Math.min(monsterCountFor(floorNumber), monsterCandidates.size());
        Collections.shuffle(monsterCandidates, random);
        for (int i = 0; i < monsterCount; i++) {
            monsterCandidates.get(i).setMonster(randomMonster());
        }

        // 4. Every room gets 1 or 2 random items.
        for (Room room : rooms) {
            int itemCount = 1 + random.nextInt(2);
            for (int i = 0; i < itemCount; i++) {
                room.addItem(randomItem());
            }
        }

        return new Dungeon(floorNumber, rooms, start);
    }

    /**
     * How many monster rooms a floor should have: 1 on floors 2-3, 2 on floors 4-5,
     * 3 on floors 6-7, and so on. generateFloor() also makes sure the start and
     * stairs rooms never get one, so there's never more than (rooms - 2).
     *
     * @param floorNumber the floor (2 or deeper)
     * @return the number of monster rooms to place
     */
    static int monsterCountFor(int floorNumber) {
        return 1 + Math.max(0, floorNumber - 2) / FLOORS_PER_EXTRA_MONSTER;
    }

    /**
     * Places rooms on a grid. Each new room is put next to a random existing room
     * and connected to it, so every room can be reached from the start.
     *
     * @param roomCount how many rooms to make
     * @return the rooms; the first one is the starting landing
     */
    private List<Room> layOutRooms(int roomCount) {
        // Shuffle the room types so each floor gets a different mix.
        List<String[]> types = new ArrayList<>();
        Collections.addAll(types, ROOM_TYPES);
        Collections.shuffle(types, random);

        // The grid: "x,y" -> the room at that spot. LinkedHashMap keeps rooms in the order made.
        Map<String, Room> grid = new LinkedHashMap<>();
        Map<Room, int[]> position = new HashMap<>();
        Room start = new Room(START_ROOM[0], START_ROOM[1]);
        grid.put(key(0, 0), start);
        position.put(start, new int[]{0, 0});

        List<Room> rooms = new ArrayList<>();
        rooms.add(start);
        Direction[] directions = Direction.values();
        int nextType = 0;
        while (rooms.size() < roomCount) {
            // Pick an existing room and a direction to build in.
            Room from = rooms.get(random.nextInt(rooms.size()));
            Direction direction = directions[random.nextInt(directions.length)];
            int[] at = position.get(from);
            int x = at[0] + dx(direction);
            int y = at[1] + dy(direction);
            if (grid.containsKey(key(x, y))) {
                // That spot is taken; try again with another room or direction.
                continue;
            }
            String[] type = types.get(nextType % types.size());
            nextType++;
            Room room = new Room(type[0], type[1]);
            // connect() makes a two-way door: "room is <direction> of from".
            from.connect(direction, room);
            grid.put(key(x, y), room);
            position.put(room, new int[]{x, y});
            rooms.add(room);
        }
        return rooms;
    }

    /**
     * Finds the room the most steps away from the start (breadth-first search).
     *
     * @param start the starting room
     * @param rooms all rooms on the floor
     * @return the farthest room
     */
    private static Room farthestFrom(Room start, List<Room> rooms) {
        Map<Room, Integer> distance = new HashMap<>();
        Deque<Room> queue = new ArrayDeque<>();
        distance.put(start, 0);
        queue.add(start);
        Room farthest = start;
        while (!queue.isEmpty()) {
            Room room = queue.poll();
            for (Direction direction : room.getExitDirections()) {
                Room next = room.getExit(direction);
                if (!distance.containsKey(next)) {
                    distance.put(next, distance.get(room) + 1);
                    queue.add(next);
                    if (distance.get(next) > distance.get(farthest)) {
                        farthest = next;
                    }
                }
            }
        }
        return farthest;
    }

    /**
     * Picks a random weapon, armor or potion (from the API if possible) and gives it a
     * random effect and a short description (see ItemFactory).
     *
     * @return an item; never null
     */
    private Item randomItem() {
        return ItemFactory.withRandomEffect(pickItem(), random);
    }

    /**
     * Picks a random weapon, armor or potion, from the API if possible.
     *
     * @return an item; never null
     */
    private Item pickItem() {
        String category = ITEM_CATEGORIES[random.nextInt(ITEM_CATEGORIES.length)];
        List<String> choices = items.listItems(category);
        if (!choices.isEmpty()) {
            // Some API entries may fail to load, so try a few before giving up.
            for (int attempt = 0; attempt < ITEM_ATTEMPTS; attempt++) {
                String path = choices.get(random.nextInt(choices.size()));
                int slash = path.indexOf('/');
                Item item = items.getItem(path.substring(0, slash), path.substring(slash + 1));
                if (item != null) {
                    return item;
                }
            }
        }
        return fallbackItem(category);
    }

    /**
     * A hard-coded item for when the API can't be reached.
     *
     * @param category "weapon", "armor" or "potion"
     * @return a random item of that kind
     */
    private Item fallbackItem(String category) {
        Item[] options;
        switch (category) {
            case "weapon":
                options = new Item[]{
                    new Item("Longsword", "Martial melee weapon. Damage: 1d8 slashing.", ItemType.WEAPON, 5),
                    new Item("Dagger", "Simple melee weapon. Damage: 1d4 piercing.", ItemType.WEAPON, 3),
                    new Item("Greataxe", "Martial melee weapon. Damage: 1d12 slashing.", ItemType.WEAPON, 7),
                };
                break;
            case "armor":
                options = new Item[]{
                    new Item("Chain Mail", "Heavy armor. Sets your Armor Class to 16.", ItemType.ARMOR, 6),
                    new Item("Leather Armor", "Light armor. Sets your Armor Class to 11.", ItemType.ARMOR, 1),
                    new Item("Shield", "A shield. +2 to Armor Class.", ItemType.ARMOR, 2),
                };
                break;
            default:
                options = new Item[]{
                    new Item("Potion of Healing", "You regain 2d4 + 2 hit points when you drink this potion.",
                            ItemType.POTION, 2),
                    new Item("Potion of Heroism", "For 1 hour, you gain 10 temporary hit points "
                            + "and are under the effect of the bless spell.", ItemType.POTION, 6),
                };
                break;
        }
        return options[random.nextInt(options.length)];
    }

    /**
     * Picks a monster, from the API if possible.
     *
     * @return a monster; never null
     */
    private Monster randomMonster() {
        String index = MONSTER_INDEXES[random.nextInt(MONSTER_INDEXES.length)];
        try {
            Monster monster = monsters.getMonster(index);
            if (monster != null) {
                return monster;
            }
        }
        catch (RuntimeException e) {
            // The gateway reports problems by throwing; fall back instead of crashing.
        }
        // The D&D 5e goblin: 7 HP, AC 15, STR 8, DEX 14, CON 10, INT 10, WIS 8, CHA 8.
        return new Monster("Goblin", "goblin", 7, 15, new Stats(8, 14, 10, 10, 8, 8));

    }

    /**
     * @param x grid column
     * @param y grid row
     * @return a map key for that grid spot
     */
    private static String key(int x, int y) {
        return x + "," + y;
    }

    /**
     * @param direction a direction
     * @return how far that direction moves along x (east is +1)
     */
    private static int dx(Direction direction) {
        switch (direction) {
            case EAST:
                return 1;
            case WEST:
                return -1;
            default:
                return 0;
        }
    }

    /**
     * @param direction a direction
     * @return how far that direction moves along y (north is +1)
     */
    private static int dy(Direction direction) {
        switch (direction) {
            case NORTH:
                return 1;
            case SOUTH:
                return -1;
            default:
                return 0;
        }
    }
}
