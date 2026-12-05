package data_access;

import entity.LeaderboardEntry;
import use_case.leaderboard.LeaderboardDataAccessInterface;
import use_case.load.LoadDataAccessInterface;
import use_case.save.SaveDataAccessInterface;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Stores each player's save in a CSV file, so saves survive closing the game.
 * One row per player: username, deepest floor, race, class, health.
 */
public class FileSaveDataAccessObject implements SaveDataAccessInterface,
        LeaderboardDataAccessInterface,
        LoadDataAccessInterface {

    private static final String HEADER = "username,deepestFloor,race,class,health";

    private final File csvFile;

    // All four maps use the username as the key.
    private final Map<String, Integer> deepestFloors = new HashMap<>();
    private final Map<String, String> raceNames = new HashMap<>();
    private final Map<String, String> classNames = new HashMap<>();
    private final Map<String, Integer> healths = new HashMap<>();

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
            if (!HEADER.equals(header)) {
                throw new RuntimeException("Unexpected header in " + csvFile + ": " + header);
            }

            String row;
            while ((row = reader.readLine()) != null) {
                if (row.isEmpty()) {
                    continue;
                }
                // "darius,6,Elf,Wizard,20" -> ["darius", "6", "Elf", "Wizard", "20"]
                String[] columns = row.split(",", -1);
                String username = columns[0];
                deepestFloors.put(username, Integer.parseInt(columns[1].trim()));
                if (columns.length >= 5 && !columns[2].isEmpty() && !columns[3].isEmpty()
                        && !columns[4].trim().isEmpty()) {
                    raceNames.put(username, columns[2]);
                    classNames.put(username, columns[3]);
                    healths.put(username, Integer.parseInt(columns[4].trim()));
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
                        + (healths.containsKey(username) ? healths.get(username) : ""));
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
    public int getDeepestFloor(String username) {
        return deepestFloors.get(username);
    }

    // ----- SaveDataAccessInterface -----

    @Override
    public void saveGame(String username, int floor, String raceName, String className, int health) {
        deepestFloors.put(username, floor);
        raceNames.put(username, raceName);
        classNames.put(username, className);
        healths.put(username, health);
        writeFile();
    }

    @Override
    public void deleteSave(String username) {
        raceNames.remove(username);
        classNames.remove(username);
        healths.remove(username);
        // Keep deepestFloors so the player remains on the leaderboard.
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
