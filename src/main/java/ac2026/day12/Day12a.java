package ac2026.day12;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.regex.Pattern;

import ac2026.Base;

public class Day12a extends Base {

    private static final Pattern ROOM_NAME_PATTERN = Pattern.compile("^Room \"(.{1})\":$");
    private static final int[][] DIRECTIONS = {{0, -1}, {-1, 0}, {0, 1}, {1, 0}}; //left, top, right, bottom

    private record Doorway(int direction, long offset) {} // direction - the same as above + offset along the wall

    private record Room(char[][] recursiveLayout, long size, List<Doorway> doorways, long[][] passPrices) {}

    private record RoomPath(int[] position, long currentPrice, int doorway) {}

    @Override
    public void solve() throws IOException {
        List<String> lines = readLines("day12/12.txt");
        Map<Character, Room> mundaneRooms = convertToRooms(lines);
        Room workshop = getRoom('T', 9, mundaneRooms, new HashMap<>()); // 9 = 8 recursive + 1 to mundane
        long result = getMinimalPassPrice(workshop, 0, 2); // from left to right
        System.out.println(result);
    }

    private long getMinimalPassPrice(Room room, int fromDirection, int toDirection) {
        long minimalPassPrice = Long.MAX_VALUE;
        for (int i = 0; i < room.doorways().size(); i++) {
            for (int j = i + 1; j < room.doorways().size(); j++) {
                if (room.doorways().get(i).direction() == fromDirection && room.doorways().get(j).direction() == toDirection) {
                    minimalPassPrice = Math.min(minimalPassPrice, room.passPrices()[i][j]);
                }
            }
        }
        return minimalPassPrice;
    }

    private Room getRoom(char roomName, int level, Map<Character, Room> mundaneRooms, Map<String, Room> calculatedRooms) {
        if (level == 0) {
            return mundaneRooms.get(roomName);
        }
        String key = roomName + "-" + level;
        if (calculatedRooms.containsKey(key)) {
            return calculatedRooms.get(key); // rooms of the same type on the same level are identical
        }
        char[][] recursiveLayout = mundaneRooms.get(roomName).recursiveLayout();
        Room[][] innerRooms = new Room[recursiveLayout.length][recursiveLayout[0].length];
        for (int row = 0; row < recursiveLayout.length; row++) {
            for (int col = 0; col < recursiveLayout[0].length; col++) {
                innerRooms[row][col] = getRoom(recursiveLayout[row][col], level - 1, mundaneRooms, calculatedRooms);
            }
        }
        Room room = getRecursiveRoom(recursiveLayout, innerRooms);
        calculatedRooms.put(key, room);
        return room;
    }

    private Room getRecursiveRoom(char[][] recursiveLayout, Room[][] innerRooms) {
        List<Doorway> doorways = new ArrayList<>();
        List<int[]> doorwayLocations = new ArrayList<>(); //{row, col, doorway} inside the recursive layout
        for (int direction = 0; direction < DIRECTIONS.length; direction++) {
            for (int i = 0; i < innerRooms.length; i++) {
                int[] position = getWallPosition(direction, i, innerRooms.length);
                Room room = innerRooms[position[0]][position[1]];
                for (int doorway = 0; doorway < room.doorways().size(); doorway++) {
                    if (room.doorways().get(doorway).direction() == direction) {
                        doorways.add(new Doorway(direction, i * room.size() + room.doorways().get(doorway).offset()));
                        doorwayLocations.add(new int[]{position[0], position[1], doorway});
                    }
                }
            }
        }
        long[][] passPrices = new long[doorways.size()][];
        for (int i = 0; i < doorways.size(); i++) {
            passPrices[i] = getRecursivePassPrices(innerRooms, doorwayLocations.get(i), doorwayLocations);
        }
        long size = innerRooms.length * innerRooms[0][0].size(); // all inner rooms have the same size
        return getRoomWithUsefulDoorways(recursiveLayout, size, doorways, passPrices);
    }

    private long[] getRecursivePassPrices(Room[][] innerRooms, int[] start, List<int[]> ends) {
        long[][][] doorwayPrices = new long[innerRooms.length][innerRooms[0].length][];
        for (int row = 0; row < innerRooms.length; row++) {
            for (int col = 0; col < innerRooms[0].length; col++) {
                doorwayPrices[row][col] = new long[innerRooms[row][col].doorways().size()];
                Arrays.fill(doorwayPrices[row][col], Long.MAX_VALUE);
            }
        }
        Queue<RoomPath> queue = new PriorityQueue<>(Comparator.comparingLong(RoomPath::currentPrice));
        queue.add(new RoomPath(new int[]{start[0], start[1]}, 0, start[2]));

        while (!queue.isEmpty()) {
            RoomPath currentRoomPath = queue.poll();
            int[] currentPosition = currentRoomPath.position();
            int currentDoorway = currentRoomPath.doorway();
            if (doorwayPrices[currentPosition[0]][currentPosition[1]][currentDoorway] != Long.MAX_VALUE) {
                continue; // this doorway was already reached for a lower price
            }
            doorwayPrices[currentPosition[0]][currentPosition[1]][currentDoorway] = currentRoomPath.currentPrice();
            Room currentRoom = innerRooms[currentPosition[0]][currentPosition[1]];
            for (int newDoorway = 0; newDoorway < currentRoom.doorways().size(); newDoorway++) {
                long passPrice = currentRoom.passPrices()[currentDoorway][newDoorway];
                if (newDoorway != currentDoorway && passPrice != Long.MAX_VALUE) {
                    queue.add(new RoomPath(currentPosition, currentRoomPath.currentPrice() + passPrice, newDoorway)); // pass through the room
                }
            }
            Doorway doorway = currentRoom.doorways().get(currentDoorway);
            int newRow = currentPosition[0] + DIRECTIONS[doorway.direction()][0];
            int newCol = currentPosition[1] + DIRECTIONS[doorway.direction()][1];
            if (newRow >= 0 && newRow < innerRooms.length && newCol >= 0 && newCol < innerRooms[0].length) {
                int facingDoorway = getFacingDoorway(innerRooms[newRow][newCol], doorway);
                if (facingDoorway != -1) {
                    queue.add(new RoomPath(new int[]{newRow, newCol}, currentRoomPath.currentPrice() + 1, facingDoorway)); // step into the facing doorway of the next room
                }
            }
        }
        long[] passPrices = new long[ends.size()];
        for (int i = 0; i < ends.size(); i++) {
            int[] end = ends.get(i);
            passPrices[i] = doorwayPrices[end[0]][end[1]][end[2]];
        }
        return passPrices;
    }

    private int getFacingDoorway(Room room, Doorway doorway) {
        for (int i = 0; i < room.doorways().size(); i++) {
            Doorway facingDoorway = room.doorways().get(i);
            if (facingDoorway.direction() == (doorway.direction() + 2) % 4 && facingDoorway.offset() == doorway.offset()) {
                return i;
            }
        }
        return -1;
    }

    private Room getRoomWithUsefulDoorways(char[][] recursiveLayout, long size, List<Doorway> doorways, long[][] passPrices) {
        List<Integer> usefulDoorways = new ArrayList<>(); // doorways that lead to another doorway
        for (int i = 0; i < doorways.size(); i++) {
            for (int j = 0; j < doorways.size(); j++) {
                if (i != j && passPrices[i][j] != Long.MAX_VALUE) {
                    usefulDoorways.add(i);
                    break;
                }
            }
        }
        List<Doorway> newDoorways = new ArrayList<>();
        long[][] newPassPrices = new long[usefulDoorways.size()][usefulDoorways.size()];
        for (int i = 0; i < usefulDoorways.size(); i++) {
            newDoorways.add(doorways.get(usefulDoorways.get(i)));
            for (int j = 0; j < usefulDoorways.size(); j++) {
                newPassPrices[i][j] = passPrices[usefulDoorways.get(i)][usefulDoorways.get(j)];
            }
        }
        return new Room(recursiveLayout, size, newDoorways, newPassPrices);
    }

    private int[] getWallPosition(int direction, int offset, int size) {
        int[][] wallPositions = {{offset, 0}, {0, offset}, {offset, size - 1}, {size - 1, offset}}; //left, top, right, bottom
        return wallPositions[direction];
    }

    private Map<Character, Room> convertToRooms(List<String> lines) {
        Map<Character, Room> rooms = new HashMap<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            var matcher = ROOM_NAME_PATTERN.matcher(line);
            if (matcher.matches()) {
                char roomName = matcher.group(1).charAt(0);
                i++;
                int emptyLines = 0;
                List<List<String>> layouts = List.of(new ArrayList<>(), new ArrayList<>());
                while (emptyLines < 2 && i < lines.size() - 1) {
                    i++;
                    line = lines.get(i);
                    if (line.isEmpty()) {
                        emptyLines++;
                        continue;
                    }
                    layouts.get(emptyLines).add(line);
                }
                char[][] recursiveLayout = layouts.get(0).stream().map(String::toCharArray).toArray(char[][]::new);
                char[][] murdaneLayout = layouts.get(1).stream().map(String::toCharArray).toArray(char[][]::new);
                List<Doorway> doorways = getDoorways(murdaneLayout);
                long[][] passPrices = getPassPrices(murdaneLayout, doorways);
                rooms.put(roomName, getRoomWithUsefulDoorways(recursiveLayout, murdaneLayout.length, doorways, passPrices));
            }
        }
        return rooms;
    }

    private List<Doorway> getDoorways(char[][] murdaneLayout) {
        List<Doorway> doorways = new ArrayList<>();
        for (int direction = 0; direction < DIRECTIONS.length; direction++) {
            for (int i = 0; i < murdaneLayout.length; i++) {
                int[] position = getWallPosition(direction, i, murdaneLayout.length);
                if (murdaneLayout[position[0]][position[1]] != '#') {
                    doorways.add(new Doorway(direction, i));
                }
            }
        }
        return doorways;
    }

    private long[][] getPassPrices(char[][] murdaneLayout, List<Doorway> doorways) {
        long[][] passPrices = new long[doorways.size()][doorways.size()];
        for (int i = 0; i < doorways.size(); i++) {
            for (int j = i + 1; j < doorways.size(); j++) {
                int[] start = getWallPosition(doorways.get(i).direction(), (int) doorways.get(i).offset(), murdaneLayout.length);
                int[] end = getWallPosition(doorways.get(j).direction(), (int) doorways.get(j).offset(), murdaneLayout.length);
                long passPrice = getPassPrice(murdaneLayout, start, end);
                passPrices[i][j] = passPrice;
                passPrices[j][i] = passPrice;
            }
        }
        return passPrices;
    }

    private long getPassPrice(char[][] murdaneLayout, int[] start, int[] end) {
        Queue<int[]> queue = new ArrayDeque<>();
        queue.add(start);
        boolean[][] visited = new boolean[murdaneLayout.length][murdaneLayout[0].length];
        visited[start[0]][start[1]] = true;
        int steps = 0;
        while (!queue.isEmpty()) {
            int size = queue.size();
            for (int i = 0; i < size; i++) {
                int[] current = queue.poll();
                if (current[0] == end[0] && current[1] == end[1]) {
                    return steps;
                }
                for (int[] direction : DIRECTIONS) {
                    int newRow = current[0] + direction[0];
                    int newCol = current[1] + direction[1];
                    if (newRow >= 0 && newRow < murdaneLayout.length && newCol >= 0 && newCol < murdaneLayout[0].length && !visited[newRow][newCol] && murdaneLayout[newRow][newCol] != '#') {
                        queue.add(new int[]{newRow, newCol});
                        visited[newRow][newCol] = true;
                    }
                }
            }
            steps++;
        }
        return Long.MAX_VALUE;
    }

    public static void main(String[] args) throws IOException {
        new Day12a().solve();
    }
}
