package ac2026.day06;

import java.io.IOException;
import java.util.ArrayList;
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

        int[][] controlPoints = {{47, 30}, {29, 59}, {56, 35}};
        List<int[]> xTransformation = new ArrayList<>();
        List<int[]> yTransformation = new ArrayList<>();
        for (int i = 0; i < controlPoints.length; i++) {
            int[] controlPoint = controlPoints[i];
            int[] gridCoordsForControlPoints = getCoords(coords, i + 1);
            if (gridCoordsForControlPoints != null) {
                xTransformation.add(new int[]{controlPoint[0], gridCoordsForControlPoints[0]});
                yTransformation.add(new int[]{controlPoint[1], gridCoordsForControlPoints[1]});
            }
        }

        int xDirection = (xTransformation.get(0)[0] - xTransformation.get(1)[0]) / (xTransformation.get(0)[1] - xTransformation.get(1)[1]);
        int yDirection = (yTransformation.get(0)[0] - yTransformation.get(1)[0]) / (yTransformation.get(0)[1] - yTransformation.get(1)[1]);

        int xBase = xTransformation.get(0)[0] - xDirection * xTransformation.get(0)[1];
        int yBase = yTransformation.get(0)[0] - yDirection * yTransformation.get(0)[1];

        int[] coordsFor2026 = getCoords(coords, 2026);
        if (coordsFor2026 != null) {
            int x2026 = xBase + xDirection * coordsFor2026[0];
            int y2026 = yBase + yDirection * coordsFor2026[1];
            System.out.println("Coordinates for 2026: " + x2026 + "," + y2026);
        }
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
