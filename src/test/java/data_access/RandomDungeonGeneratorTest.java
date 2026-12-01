package data_access;

import entity.Direction;
import entity.Dungeon;
import entity.Item;
import entity.ItemType;
import entity.Room;
import entity.characters.CharacterClass;
import entity.characters.Monster;
import entity.characters.Race;
import org.junit.jupiter.api.Test;
import use_case.CatalogGateway;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the random floors with fake item and monster sources and a seeded Random,
 * so no internet is needed and every run builds the same floors.
 */
class RandomDungeonGeneratorTest {

    /** A monster source that always fails, like the API with no internet. */
    private static final CatalogGateway NO_MONSTERS = new CatalogGateway() {
        @Override
        public List<Race> getRaces() {
            return Collections.emptyList();
        }

        @Override
        public List<CharacterClass> getClasses() {
            return Collections.emptyList();
        }

        @Override
        public List<Monster> getMonsters() {
            return Collections.emptyList();
        }

        @Override
        public Monster getMonster(String index) {
            throw new IllegalStateException("API unavailable");
        }
    };

    /** An item source that never finds anything, like the API with no internet. */
    private static final ItemDataAccessInterface NO_ITEMS = (category, index) -> null;

    /** An item source with one fake item per category, like a working API. */
    private static final ItemDataAccessInterface FAKE_API = new ItemDataAccessInterface() {
        @Override
        public Item getItem(String category, String index) {
            return new Item("API " + index, "From the fake API.", ItemType.WEAPON, 1);
        }

        @Override
        public List<String> listItems(String equipmentCategory) {
            List<String> paths = new ArrayList<>();
            paths.add("equipment/fake-" + equipmentCategory);
            return paths;
        }
    };

    /** Rooms reachable from the start, by following doors. */
    private static Set<Room> reachableFrom(Room start) {
        Set<Room> seen = new HashSet<>();
        Deque<Room> queue = new ArrayDeque<>();
        seen.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            Room room = queue.poll();
            for (Direction direction : room.getExitDirections()) {
                Room next = room.getExit(direction);
                if (seen.add(next)) {
                    queue.add(next);
                }
            }
        }
        return seen;
    }

    @Test
    void floorOneIsTheHandMadeFloor() {
        Dungeon floor = new RandomDungeonGenerator(NO_ITEMS, NO_MONSTERS, new Random(1)).generateFloor(1);
        assertEquals(1, floor.getFloorNumber());
        assertEquals("Entrance", floor.getCurrentRoom().getName());
        assertEquals(6, floor.getRooms().size());
    }

    @Test
    void deeperFloorsAreBiggerButCapped() {
        RandomDungeonGenerator generator = new RandomDungeonGenerator(NO_ITEMS, NO_MONSTERS, new Random(2));
        assertEquals(6, generator.generateFloor(2).getRooms().size());
        assertEquals(9, generator.generateFloor(5).getRooms().size());
        assertEquals(12, generator.generateFloor(40).getRooms().size());
    }

    @Test
    void randomFloorIsWellFormed() {
        // Try many seeds, so the rules hold for lots of different random floors.
        for (int seed = 0; seed < 50; seed++) {
            Dungeon floor = new RandomDungeonGenerator(NO_ITEMS, NO_MONSTERS, new Random(seed)).generateFloor(3);
            Room start = floor.getCurrentRoom();
            List<Room> rooms = floor.getRooms();

            assertEquals(3, floor.getFloorNumber());
            assertEquals("Stair Landing", start.getName());
            // Every room can be reached from the start.
            assertEquals(new HashSet<>(rooms), reachableFrom(start));

            int stairs = 0;
            int monsters = 0;
            for (Room room : rooms) {
                if (room.hasStairsDown()) {
                    stairs++;
                    assertFalse(room.monsterPresent(), "No monster on the stairs");
                }
                if (room.monsterPresent()) {
                    monsters++;
                }
                // 1 or 2 items in every room.
                assertTrue(room.getItems().size() >= 1 && room.getItems().size() <= 2);
                // Every door leads back the way it came.
                for (Direction direction : room.getExitDirections()) {
                    assertSame(room, room.getExit(direction).getExit(direction.opposite()));
                }
            }
            assertEquals(1, stairs, "Exactly one staircase");
            assertEquals(1, monsters, "Floor 3 has one monster room");
            assertFalse(start.hasStairsDown());
            assertFalse(start.monsterPresent());
        }
    }

    @Test
    void usesApiItemsWhenAvailable() {
        Dungeon floor = new RandomDungeonGenerator(FAKE_API, NO_MONSTERS, new Random(3)).generateFloor(2);
        for (Room room : floor.getRooms()) {
            for (Item item : room.getItems()) {
                assertTrue(item.getName().startsWith("API fake-"), item.getName());
            }
        }
    }

    @Test
    void fallsBackWhenApiUnavailable() {
        Dungeon floor = new RandomDungeonGenerator(NO_ITEMS, NO_MONSTERS, new Random(4)).generateFloor(2);
        Room monsterRoom = null;
        for (Room room : floor.getRooms()) {
            for (Item item : room.getItems()) {
                assertNotNull(item.getName());
            }
            if (room.monsterPresent()) {
                monsterRoom = room;
            }
        }
        assertNotNull(monsterRoom);
        assertEquals("Goblin", monsterRoom.getMonster().getName());
    }

    @Test
    void sameSeedBuildsTheSameFloor() {
        List<String> first = new ArrayList<>();
        for (Room room : new RandomDungeonGenerator(NO_ITEMS, NO_MONSTERS, new Random(7)).generateFloor(4).getRooms()) {
            first.add(room.getName());
        }
        List<String> second = new ArrayList<>();
        for (Room room : new RandomDungeonGenerator(NO_ITEMS, NO_MONSTERS, new Random(7)).generateFloor(4).getRooms()) {
            second.add(room.getName());
        }
        assertEquals(first, second);
    }

    @Test
    void deeperFloorsHaveMoreMonsters() {
        assertEquals(1, RandomDungeonGenerator.monsterCountFor(2));
        assertEquals(1, RandomDungeonGenerator.monsterCountFor(3));
        assertEquals(2, RandomDungeonGenerator.monsterCountFor(4));
        assertEquals(3, RandomDungeonGenerator.monsterCountFor(6));

        for (int floorNumber = 2; floorNumber <= 30; floorNumber++) {
            Dungeon floor = new RandomDungeonGenerator(NO_ITEMS, NO_MONSTERS, new Random(floorNumber))
                    .generateFloor(floorNumber);
            int monsters = 0;
            for (Room room : floor.getRooms()) {
                if (room.monsterPresent()) {
                    monsters++;
                    assertFalse(room.hasStairsDown(), "No monster on the stairs");
                }
            }
            assertFalse(floor.getCurrentRoom().monsterPresent(), "No monster at the start");
            // As many as the rule says, but never more than the rooms that can hold one.
            int expected = Math.min(RandomDungeonGenerator.monsterCountFor(floorNumber),
                    floor.getRooms().size() - 2);
            assertEquals(expected, monsters, "floor " + floorNumber);
        }
    }
}
