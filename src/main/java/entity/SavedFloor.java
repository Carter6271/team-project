package entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What has changed on a floor since it was generated: which items are still in
 * each room, which monsters are still alive, and which room the player is in.
 *
 * <p>Floors are generated the same way every time (seeded), so a save only needs
 * these changes. When loading, the floor is generated again and {@link #applyTo}
 * takes away the items the player already picked up and the monsters they beat.
 */
public final class SavedFloor {

    /** One room's state. */
    public static final class SavedRoom {
        private final String name;
        private final boolean monsterPresent;
        private final List<String> itemNames;

        /**
         * @param name           the room's name (used to check the floor matches)
         * @param monsterPresent true if a living monster is still in the room
         * @param itemNames      names of the items still lying in the room
         */
        public SavedRoom(String name, boolean monsterPresent, List<String> itemNames) {
            this.name = name;
            this.monsterPresent = monsterPresent;
            this.itemNames = new ArrayList<>(itemNames);
        }

        public String getName() {
            return name;
        }

        public boolean isMonsterPresent() {
            return monsterPresent;
        }

        public List<String> getItemNames() {
            return Collections.unmodifiableList(itemNames);
        }
    }

    private final int floorNumber;
    private final int currentRoomIndex;
    private final List<SavedRoom> rooms;

    /**
     * @param floorNumber      the floor this state belongs to
     * @param currentRoomIndex position of the player's room in the floor's room list
     * @param rooms            every room's state, in the same order as {@link Dungeon#getRooms()}
     */
    public SavedFloor(int floorNumber, int currentRoomIndex, List<SavedRoom> rooms) {
        this.floorNumber = floorNumber;
        this.currentRoomIndex = currentRoomIndex;
        this.rooms = new ArrayList<>(rooms);
    }

    /**
     * Records the current state of a floor.
     *
     * @param dungeon the floor the player is on
     * @return its state
     */
    public static SavedFloor of(Dungeon dungeon) {
        List<SavedRoom> saved = new ArrayList<>();
        for (Room room : dungeon.getRooms()) {
            List<String> names = new ArrayList<>();
            for (Item item : room.getItems()) {
                names.add(item.getName());
            }
            saved.add(new SavedRoom(room.getName(), room.monsterPresent(), names));
        }
        int current = dungeon.getRooms().indexOf(dungeon.getCurrentRoom());
        return new SavedFloor(dungeon.getFloorNumber(), current, saved);
    }

    /**
     * Makes a freshly generated floor look the way it was saved: removes items that
     * were picked up and monsters that were beaten, and puts the player back in
     * their room. Does nothing if the floor doesn't match (different floor number,
     * or different rooms), so a mismatch can never break the game.
     *
     * @param dungeon a newly generated copy of the saved floor
     * @return true if the saved state was applied
     */
    public boolean applyTo(Dungeon dungeon) {
        List<Room> actual = dungeon.getRooms();
        if (dungeon.getFloorNumber() != floorNumber || actual.size() != rooms.size()) {
            return false;
        }
        for (int i = 0; i < actual.size(); i++) {
            if (!actual.get(i).getName().equals(rooms.get(i).getName())) {
                return false;
            }
        }
        for (int i = 0; i < actual.size(); i++) {
            Room room = actual.get(i);
            SavedRoom saved = rooms.get(i);
            if (!saved.isMonsterPresent()) {
                room.setMonster(null);
            }
            // Keep one generated item for each saved name; remove the rest.
            List<String> stillThere = new ArrayList<>(saved.getItemNames());
            for (Item item : new ArrayList<>(room.getItems())) {
                if (!stillThere.remove(item.getName())) {
                    room.removeItem(item);
                }
            }
        }
        if (currentRoomIndex >= 0 && currentRoomIndex < actual.size()) {
            dungeon.setCurrentRoom(actual.get(currentRoomIndex));
        }
        return true;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public int getCurrentRoomIndex() {
        return currentRoomIndex;
    }

    public List<SavedRoom> getRooms() {
        return Collections.unmodifiableList(rooms);
    }
}
