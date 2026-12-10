package ac2026.day10;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

import ac2026.Base;

public class Day10a extends Base {
    @Override
    public void solve() throws IOException {
        List<String> lines = readLines("day10/10.txt");
        List<char[][]> maps = convertToMaps(lines);

        long result = 1;
        for (char[][] mapArray : maps) {
            List<PathData> paths = findPaths(mapArray);
            int mapResults = paths.stream().mapToInt(p -> p.distance).sum();
            result *= mapResults;
            System.out.println("Map result: " + mapResults);
        }
        System.out.println(result);
    }

    private List<PathData> findPaths(char[][] map) {
        List<PathData> paths = new ArrayList<>();
        List<int[]> robots = new ArrayList<>();
        List<int[]> shelters = new ArrayList<>();
        for (int i = 0; i < map.length; i++) {
            for (int j = 0; j < map[i].length; j++) {
                if (map[i][j] == '@') {
                    robots.add(new int[]{i, j});
                }
                else if (map[i][j] == 'S') {
                    shelters.add(new int[]{i, j});
                }
            }
        }

        for (int i = 0; i < robots.size(); i++) {
            int[] robot = robots.get(i);
            for (int j = 0; j < shelters.size(); j++) {
                int[] shelter = shelters.get(j);
                List<Path> path = findMinimalRoute(map, robot, shelter);
                if (path == null) {
                    continue;
                }
                paths.add(new PathData(i, j, path.size() - 1));
            }
        }

        return paths;
    }

    private record Path(int x, int y, List<Path> previousRoute){}

    private List<Path> findMinimalRoute(char[][] map, int[] robot, int[] shelter) {
        Queue<Path> queue = new ArrayDeque<>();
        Path initialPath = new Path(robot[0], robot[1], new ArrayList<>());
        queue.add(initialPath);

        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        boolean[][] visited = new boolean[map.length][map[0].length];
        while (!queue.isEmpty()) {
            Path path = queue.poll();
            if (path.x == shelter[0] && path.y == shelter[1]) {
                List<Path> fullPath = new ArrayList<>(path.previousRoute);
                fullPath.add(path);
                return fullPath;
            }
            for (int[] direction : directions) {
                int newRow = path.x + direction[0];
                int newCol = path.y + direction[1];
                if (map[newRow][newCol] != '#' && !visited[newRow][newCol]) {
                    List<Path> newPreviousRoute = new ArrayList<>(path.previousRoute);
                    newPreviousRoute.add(path);
                    visited[newRow][newCol] = true;
                    queue.add(new Path(newRow, newCol, newPreviousRoute));
                }
            }
        }

        return null;
    }

    private record PathData(int fromRobotId, int toShelterId, int distance) {}

    private List<char[][]> convertToMaps(List<String> lines) {
        List<char[][]> maps = new ArrayList<>();
        List<String> map = new ArrayList<>();
        for (String line : lines) {
            if (line.isEmpty()) {
                if (!map.isEmpty()) {
                    maps.add(convertToMap(map));
                    map.clear();
                }
            }
            else {
                map.add(line);
            }
        }
        if (!map.isEmpty()) {
            maps.add(convertToMap(map));
        }
        return maps;
    }


    private char[][] convertToMap(List<String> map) {
        char[][] mapArray = new char[map.size()][map.get(0).length()];
        for (int i = 0; i < map.size(); i++) {
            mapArray[i] = map.get(i).toCharArray();
        }
        return mapArray;
    }
  
    public static void main(String[] args) throws IOException {
        new Day10a().solve();
    }
}
