package ac2026.day06;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import ac2026.Base;

public class Day6b extends Base {

    @Override
    public void solve() throws IOException {
        List<String> lines = readLines("day06/6.txt");
        Map<Integer, Set<Integer>> nodes = new HashMap<>();

        for (String line : lines) {
            String[] parts = line.split("-");
            int nodeValue = Integer.parseInt(parts[0]);
            String[] neighbors = parts[1].split(",");

            if (!nodes.containsKey(nodeValue)) {
                nodes.put(nodeValue, new HashSet<>());
            }
            for (String neighbor : neighbors) {
                int neighborValue = Integer.parseInt(neighbor);
                nodes.get(nodeValue).add(neighborValue);
                if (!nodes.containsKey(neighborValue)) {
                    nodes.put(neighborValue, new HashSet<>());
                    nodes.get(neighborValue).add(nodeValue);
                }
                nodes.get(neighborValue).add(nodeValue);
            }
        }

        int sideSize = (int) Math.sqrt(nodes.size());
        int[][] coords = new int[sideSize][sideSize];

        Set<Integer> visited = new HashSet<>();
        Map.Entry<Integer, Set<Integer>> entry = nodes.entrySet().stream().filter(e -> e.getValue().size() == 2).findFirst().orElse(null);
        coords[0][0] = entry.getKey();
        visited.add(entry.getKey());
        Iterator<Integer> neighbors = entry.getValue().iterator();
        coords[0][1] = neighbors.next();
        visited.add(coords[0][1]);
        coords[1][0] = neighbors.next();
        visited.add(coords[1][0]);

        for (int i = 2; i < sideSize; i++) {
            for (int x = 0; x <= i; x++) {
                int y = i - x;
                Map.Entry<Integer, Set<Integer>> nextEntry = getNextEntry(nodes, coords, visited, x, y);
                coords[x][y] = nextEntry.getKey();
                visited.add(coords[x][y]);
            }
        }

        /*
        The light with ID 1 goes at coordinates 47,30.
The light with ID 2 goes at coordinates 29,59.
The light with ID 3 goes at coordinates 56,35.

Coords of 1: 13, 4
Coords of 3: 4, 9
Coords of 2026: 19, 11

19 -> 41
13 -> 47
4  -> 56

4  -> 30
9  -> 35
11 -> 37 

So, 41,37*/
    }

    private int[] getCoords(int[][] coords, int value) {
        int sideSize = coords.length;
        int[] result = new int[2];
        for (int i = 0; i < sideSize; i++) {
            for (int j = 0; j < sideSize; j++) {
                if (coords[i][j] == value) {
                    result[0] = i;
                    result[1] = j;
                    return result;
                }
            }
        }
        return null;
    }

    private Map.Entry<Integer, Set<Integer>> getNextEntry(Map<Integer, Set<Integer>> nodes, int[][] coords, Set<Integer> visited, int x, int y) {
        if (x == 0) {
            int neighborInclude = coords[x][y - 1];
            int neighborExclude = coords[x + 1][y - 2];
            return nodes.entrySet().stream()
                    .filter(e -> e.getValue().contains(neighborInclude) && !e.getValue().contains(neighborExclude) && !visited.contains(e.getKey()))
                    .findFirst()
                    .orElse(null);
        } else if (y == 0) {
            int neighborInclude = coords[x - 1][y];
            int neighborExclude = coords[x - 1][y + 1];
            return nodes.entrySet().stream()
                    .filter(e -> e.getValue().contains(neighborInclude) && !e.getValue().contains(neighborExclude) && !visited.contains(e.getKey()))
                    .findFirst()
                    .orElse(null);
        }
        int neighborInclude1 = coords[x - 1][y];
        int neighborInclude2 = coords[x][y - 1];
        return nodes.entrySet().stream()
                .filter(e -> e.getValue().contains(neighborInclude1) && e.getValue().contains(neighborInclude2) && !visited.contains(e.getKey()))
                .findFirst()
                .orElse(null);
    }

    public static void main(String[] args) throws IOException {
        new Day6b().solve();
    }
}
