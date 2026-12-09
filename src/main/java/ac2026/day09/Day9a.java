package ac2026.day09;

import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import ac2026.Base;

public class Day9a extends Base {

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

    
    @Override
    public void solve() throws IOException {
        char[][] motherboard = readCharMatrix("day09/9.txt");

        fixMotherboard(motherboard);
        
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

    private void fixMotherboard(char[][] motherboard) {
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
                int newY = y, newX = x;
                switch (direction) {
                    case UP -> newY--;
                    case DOWN -> newY++;
                    case LEFT -> newX--;
                    case RIGHT -> newX++;
                }
                boolean isInside = newY >= 0 && newY < motherboard.length && newX >= 0 && newX < motherboard[newY].length;
                char neighbor = isInside ? motherboard[newY][newX] : '#';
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

    public static void main(String[] args) throws IOException {
        new Day9a().solve();
    }
}
