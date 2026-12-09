package ac2026.day09;

import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import ac2026.Base;

public class Day9b extends Base {
    private enum Direction {
        DOWN, LEFT, UP, RIGHT
    }

    private record ConnectionDetails(Set<Direction> directions, int time){}

    private static final Map<Character, ConnectionDetails> CONNECTIONS = Map.of(
        '|', new ConnectionDetails(Set.of(Direction.UP, Direction.DOWN), 2),
        '-', new ConnectionDetails(Set.of(Direction.LEFT, Direction.RIGHT), 3),
        'F', new ConnectionDetails(Set.of(Direction.DOWN, Direction.RIGHT), 5),
        '7', new ConnectionDetails(Set.of(Direction.DOWN, Direction.LEFT), 7),
        'L', new ConnectionDetails(Set.of(Direction.UP, Direction.RIGHT), 11),
        'J', new ConnectionDetails(Set.of(Direction.UP, Direction.LEFT), 13)
    );

    private static final Map<Direction, Set<Character>> DIRECTION_TO_CONNECTIONS = Map.of(
        Direction.UP, Set.of('.', '|', 'F', '7'),
        Direction.DOWN, Set.of('.', '|', 'J', 'L'),
        Direction.LEFT, Set.of('.', '-', 'F', 'L'),
        Direction.RIGHT, Set.of('.', '-', 'J', '7')
    );

    private static final Map<Direction, Direction> OPPOSITE = Map.of(
        Direction.UP, Direction.DOWN,
        Direction.DOWN, Direction.UP,
        Direction.LEFT, Direction.RIGHT,
        Direction.RIGHT, Direction.LEFT
    );

    private int lengthOfTheMainLoop;

    @Override
    public void solve() throws IOException {
        char[][] motherboard = readCharMatrix("day09/9.txt");

        fixMotherboard(motherboard);
        printMotherboard(motherboard);
        
        long result = 0;
        for ( int y = 0; y < motherboard.length; y++ ) {
            for ( int x = 0; x < motherboard[y].length; x++ ) {
                if ( motherboard[y][x] != '.' && motherboard[y][x] != '#' ) {
                    long positionFactor = 1 + y + 1000 * x;
                    result += positionFactor * CONNECTIONS.get(motherboard[y][x]).time();
                }
            }
        }
        System.out.println(result);
    }

    private void printMotherboard(char[][] motherboard) {
        for (char[] motherboardRow : motherboard) {
            for (int x = 0; x < motherboardRow.length; x++) {
                System.out.print(motherboardRow[x]);
            }
            System.out.println();
        }
    }

    private void fixMotherboard(char[][] motherboard) {
        for (char[] motherboardRow : motherboard) {
            for (char c : motherboardRow) {
                if (c != '#') {
                    lengthOfTheMainLoop++;
                }
            }
        }

        boolean canFix = true;
        while (canFix) {
            canFix = false;
            for (int y = 0; y < motherboard.length; y++) {
                for (int x = 0; x < motherboard[y].length; x++) {
                    if ( motherboard[y][x] != '.' || motherboard[y][x] == '#' ) {
                        continue;
                    }
                    Set<Character> possibleConnections = getPossibleConnections(motherboard, y, x);
                    if (possibleConnections.size() == 1) {
                        motherboard[y][x] = possibleConnections.iterator().next();
                        canFix = true;
                    }
                    else if (possibleConnections.size() > 1) {
                        Set<Character> notClosingConnections = new HashSet<>();
                        for (char connection : possibleConnections) {
                            if (!closesSmallLoop(motherboard, y, x, connection)) {
                                notClosingConnections.add(connection);
                            }
                        }
                        if (notClosingConnections.size() == 1) {
                            motherboard[y][x] = notClosingConnections.iterator().next();
                            canFix = true;
                        }
                    }
                }
            }
        }
    }

    private Set<Character> getPossibleConnections(char[][] motherboard, int y, int x) {
        Set<Character> possibleConnections = new HashSet<>();
        for (Map.Entry<Character, ConnectionDetails> entry : CONNECTIONS.entrySet()) {
            char connectionChar = entry.getKey();
            ConnectionDetails details = entry.getValue();
            Set<Direction> requiredDirections = details.directions();
            boolean canConnect = true;
            for (Direction direction : Direction.values()) {
                int[] neighborPosition = getNeighbor(y, x, direction);
                char neighbor = isInside(motherboard, neighborPosition) ? motherboard[neighborPosition[0]][neighborPosition[1]] : '#';
                Set<Character> validConnections = DIRECTION_TO_CONNECTIONS.get(direction);
                if (requiredDirections.contains(direction)) {
                    if (!validConnections.contains(neighbor)) {
                        canConnect = false;
                        break;
                    }
                }
                else if (neighbor != '.' && validConnections.contains(neighbor)) {
                    canConnect = false;
                    break;
                }
            }
            if (canConnect) {
                possibleConnections.add(connectionChar);
            }
        }
        return possibleConnections;
    }

    private boolean closesSmallLoop(char[][] motherboard, int y, int x, char connection) {
        for (Direction direction : CONNECTIONS.get(connection).directions()) {
            int[] neighbor = getNeighbor(y, x, direction);
            if (motherboard[neighbor[0]][neighbor[1]] != '.') {
                if (walksBackTo(motherboard, neighbor, OPPOSITE.get(direction), y, x, 1)) {
                    return true;
                }
                continue;
            }
            for (Direction neighborDirection : Direction.values()) {
                int[] trace = getNeighbor(neighbor[0], neighbor[1], neighborDirection);
                if (!isInside(motherboard, trace) || (trace[0] == y && trace[1] == x)) {
                    continue;
                }
                char traceChar = motherboard[trace[0]][trace[1]];
                if (traceChar != '.' && DIRECTION_TO_CONNECTIONS.get(neighborDirection).contains(traceChar)
                        && walksBackTo(motherboard, trace, OPPOSITE.get(neighborDirection), y, x, 2)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean walksBackTo(char[][] motherboard, int[] start, Direction cameFrom, int y, int x, int loopLength) {
        int[] current = start;
        while (true) {
            loopLength++;
            Direction next = null;
            for (Direction direction : CONNECTIONS.get(motherboard[current[0]][current[1]]).directions()) {
                if (direction != cameFrom) {
                    next = direction;
                }
            }
            int[] nextCell = getNeighbor(current[0], current[1], next);
            if (motherboard[nextCell[0]][nextCell[1]] == '.') {
                return nextCell[0] == y && nextCell[1] == x && loopLength < lengthOfTheMainLoop;
            }
            current = nextCell;
            cameFrom = OPPOSITE.get(next);
        }
    }

    private int[] getNeighbor(int y, int x, Direction direction) {
        int newY = y, newX = x;
        switch (direction) {
            case UP -> newY--;
            case DOWN -> newY++;
            case LEFT -> newX--;
            case RIGHT -> newX++;
        }
        return new int[]{newY, newX};
    }

    private boolean isInside(char[][] motherboard, int[] position) {
        return position[0] >= 0 && position[0] < motherboard.length && position[1] >= 0 && position[1] < motherboard[position[0]].length;
    }

    public static void main(String[] args) throws IOException {
        new Day9b().solve();
    }
}
