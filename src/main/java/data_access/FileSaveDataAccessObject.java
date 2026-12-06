package data_access;

import entity.Item;
import entity.ItemType;
import entity.LeaderboardEntry;
import entity.SavedFloor;
import use_case.leaderboard.LeaderboardDataAccessInterface;
import use_case.load.LoadDataAccessInterface;
import use_case.save.SaveDataAccessInterface;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Stores each player's save in a CSV file, so saves survive closing the game.
 * One row per player: username, deepest floor, race, class, health, inventory, floor state.
 *
 * <p>The inventory column lists the items separated by ";". Each item is
 * "name|description|TYPE|value|effectStat", with every part URL-encoded so commas,
 * ";" and "|" inside a name or description can't break the file. Files saved before
 * the inventory column existed are still read (those players get an empty inventory).
 *
 * <p>The floor state column is "floor/currentRoom/room;room;...", where each room is
 * "name|1 or 0 (living monster)|item~item~...". It records what changed on the floor the
 * player saved on, so picked-up items and beaten monsters don't come back.
 */
public class FileSaveDataAccessObject implements SaveDataAccessInterface,
        LeaderboardDataAccessInterface,
        LoadDataAccessInterface {

    private static final String HEADER = "username,deepestFloor,race,class,health,inventory,floorState";
    /** Headers used by older versions; still accepted when reading. */
    private static final String OLD_HEADER = "username,deepestFloor,race,class,health";
    private static final String INVENTORY_HEADER = "username,deepestFloor,race,class,health,inventory";
    private static final String ITEM_SEPARATOR = ";";
    private static final String FIELD_SEPARATOR = "|";
    private static final String PART_SEPARATOR = "/";
    private static final String NAME_SEPARATOR = "~";

    private final File csvFile;

    // All the maps use the username as the key.
    private final Map<String, Integer> deepestFloors = new HashMap<>();
    private final Map<String, String> raceNames = new HashMap<>();
    private final Map<String, String> classNames = new HashMap<>();
    private final Map<String, Integer> healths = new HashMap<>();
    private final Map<String, List<Item>> inventories = new HashMap<>();
    private final Map<String, SavedFloor> floorStates = new HashMap<>();

    /**
     * Opens the save file and loads any existing saves into memory.
     * If the file doesn't exist yet, we start empty; it's created on the first save.
     */
    public FileSaveDataAccessObject(String csvPath) {
        csvFile = new File(csvPath);
        if (csvFile.exists() && csvFile.length() > 0) {
            readFile();
        }
    }

    /** Fills the maps from the file, one line (one player) at a time. */
    private void readFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader(csvFile))) {
            String header = reader.readLine();
            if (!HEADER.equals(header) && !OLD_HEADER.equals(header) && !INVENTORY_HEADER.equals(header)) {
                throw new RuntimeException("Unexpected header in " + csvFile + ": " + header);
            }

            String row;
            while ((row = reader.readLine()) != null) {
                if (row.isEmpty()) {
                    continue;
                }
                // -1 keeps an empty last column (a player carrying nothing).
                String[] columns = row.split(",", -1);
                String username = columns[0];
                deepestFloors.put(username, Integer.parseInt(columns[1].trim()));
                if (columns.length >= 5 && !columns[2].isEmpty() && !columns[3].isEmpty()
                        && !columns[4].trim().isEmpty()) {
                    raceNames.put(username, columns[2]);
                    classNames.put(username, columns[3]);
                    healths.put(username, Integer.parseInt(columns[4].trim()));
                    inventories.put(username, columns.length > 5 ? decodeItems(columns[5]) : new ArrayList<>());
                    SavedFloor floorState = columns.length > 6 ? decodeFloor(columns[6]) : null;
                    if (floorState != null) {
                        floorStates.put(username, floorState);
                    }
                }
            }
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    /** Rewrites the whole file from the maps. */
    private void writeFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(csvFile))) {
            writer.write(HEADER);
            writer.newLine();
            for (String username : deepestFloors.keySet()) {
                writer.write(username + ","
                        + deepestFloors.get(username) + ","
                        + raceNames.getOrDefault(username, "") + ","
                        + classNames.getOrDefault(username, "") + ","
                        + (healths.containsKey(username) ? healths.get(username) : "") + ","
                        + encodeItems(inventories.getOrDefault(username, new ArrayList<>())) + ","
                        + encodeFloor(floorStates.get(username)));
                writer.newLine();
            }
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    // ----- shared by Save and Load -----

    @Override
    public boolean hasSave(String username) {
        return raceNames.containsKey(username) && classNames.containsKey(username) && healths.containsKey(username);
    }

    @Override
    public boolean hasLeaderboardEntry(String username) {
        return deepestFloors.containsKey(username);
    }

    @Override
    public int getDeepestFloor(String username) {
        return deepestFloors.get(username);
    }

    // ----- SaveDataAccessInterface -----

    @Override
    public void saveGame(String username, int floor, String raceName, String className, int health,
                         List<Item> inventory, SavedFloor floorState) {
        deepestFloors.put(username, floor);
        if (floorState == null) {
            floorStates.remove(username);
        } else {
            floorStates.put(username, floorState);
        }
        raceNames.put(username, raceName);
        classNames.put(username, className);
        healths.put(username, health);
        inventories.put(username, new ArrayList<>(inventory));
        writeFile();
    }

    /** Deletes the character save but keeps the deepest floor for the leaderboard. */
    public void deleteCharacterSave(String username) {
        raceNames.remove(username);
        classNames.remove(username);
        healths.remove(username);
        inventories.remove(username);
        floorStates.remove(username);
        writeFile();
    }

    // ----- LoadDataAccessInterface -----

    @Override
    public String getRaceName(String username) {
        return raceNames.get(username);
    }

    @Override
    public String getClassName(String username) {
        return classNames.get(username);
    }

    @Override
    public int getHealth(String username) {
        return healths.get(username);
    }

    @Override
    public List<Item> getInventory(String username) {
        return new ArrayList<>(inventories.getOrDefault(username, new ArrayList<>()));
    }

    @Override
    public SavedFloor getFloorState(String username) {
        return floorStates.get(username);
    }

    // ----- turning items and floors into text and back -----

    /** Floor state -> "2/3/Stair+Landing|0|;Old+Kitchen|0|Potion+of+Healing;...". Null -> "". */
    static String encodeFloor(SavedFloor floor) {
        if (floor == null) {
            return "";
        }
        List<String> rooms = new ArrayList<>();
        for (SavedFloor.SavedRoom room : floor.getRooms()) {
            List<String> names = new ArrayList<>();
            for (String name : room.getItemNames()) {
                names.add(encode(name));
            }
            rooms.add(encode(room.getName()) + FIELD_SEPARATOR
                    + (room.isMonsterPresent() ? "1" : "0") + FIELD_SEPARATOR
                    + String.join(NAME_SEPARATOR, names));
        }
        return floor.getFloorNumber() + PART_SEPARATOR + floor.getCurrentRoomIndex() + PART_SEPARATOR
                + String.join(ITEM_SEPARATOR, rooms);
    }

    /** The reverse of encodeFloor. An empty column means no saved floor (returns null). */
    static SavedFloor decodeFloor(String column) {
        if (column.isEmpty()) {
            return null;
        }
        String[] parts = column.split(PART_SEPARATOR, -1);
        List<SavedFloor.SavedRoom> rooms = new ArrayList<>();
        if (!parts[2].isEmpty()) {
            for (String room : parts[2].split(ITEM_SEPARATOR)) {
                String[] fields = room.split("\\" + FIELD_SEPARATOR, -1);
                List<String> names = new ArrayList<>();
                if (!fields[2].isEmpty()) {
                    for (String name : fields[2].split(NAME_SEPARATOR)) {
                        names.add(decode(name));
                    }
                }
                rooms.add(new SavedFloor.SavedRoom(decode(fields[0]), "1".equals(fields[1]), names));
            }
        }
        return new SavedFloor(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), rooms);
    }

    static String encodeItems(List<Item> items) {
        List<String> parts = new ArrayList<>();
        for (Item item : items) {
            String effect = item.getEffectStat() == null ? "" : item.getEffectStat();
            parts.add(encode(item.getName()) + FIELD_SEPARATOR
                    + encode(item.getDescription()) + FIELD_SEPARATOR
                    + item.getType().name() + FIELD_SEPARATOR
                    + item.getValue() + FIELD_SEPARATOR
                    + encode(effect));
        }
        return String.join(ITEM_SEPARATOR, parts);
    }

    /** The reverse of encodeItems. An empty column means no items. */
    static List<Item> decodeItems(String column) {
        List<Item> items = new ArrayList<>();
        if (column.isEmpty()) {
            return items;
        }
        for (String part : column.split(ITEM_SEPARATOR)) {
            // -1 keeps the empty effectStat at the end
            String[] fields = part.split("\\" + FIELD_SEPARATOR, -1);
            String effect = decode(fields[4]);
            items.add(new Item(
                    decode(fields[0]),
                    decode(fields[1]),
                    ItemType.valueOf(fields[2]),
                    Integer.parseInt(fields[3]),
                    effect.isEmpty() ? null : effect));
        }
        return items;
    }

    private static String encode(String text) {
        try {
            return URLEncoder.encode(text == null ? "" : text, "UTF-8");
        } catch (UnsupportedEncodingException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static String decode(String text) {
        try {
            return URLDecoder.decode(text, "UTF-8");
        } catch (UnsupportedEncodingException ex) {
            throw new IllegalStateException(ex);
        }
    }

    // ----- LeaderboardDataAccessInterface -----

    @Override
    public List<LeaderboardEntry> getAllEntries() {
        List<LeaderboardEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : deepestFloors.entrySet()) {
            entries.add(new LeaderboardEntry(entry.getKey(), entry.getValue()));
        }
        return entries;
    }
}
