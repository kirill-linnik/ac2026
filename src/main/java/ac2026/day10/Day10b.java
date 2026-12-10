package ac2026.day10;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import ac2026.Base;

public class Day10b extends Base {
    private static final int[][] DIRECTIONS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        
    private record PointDetails(int x, int y, int distance) {}
    private class PathData {
        PointDetails currentPosition;
        PointDetails[][] pointLookup;

        PathData(PointDetails currentPosition, PointDetails[][] pointLookup) {
            this.currentPosition = currentPosition;
            this.pointLookup = pointLookup;
        }
    }

    @Override
    public void solve() throws IOException {
        List<String> lines = readLines("day10/10.txt");
        List<char[][]> maps = convertToMaps(lines);

        long result = 1;
        for (char[][] mapArray : maps) {
            List<PathData> paths = findPaths(mapArray);
            int minDistance = findShortestUnisonDistance(mapArray, paths);
            result *= minDistance;
            System.out.println("Map result: " + minDistance);
        }
        System.out.println(result);
    }

    private int findShortestUnisonDistance(char[][] map, List<PathData> paths) {
        List<PointDetails> robots = new ArrayList<>();
        for (PathData pathData : paths) {
            robots.add(pathData.currentPosition);
        }

        List<Queue<List<PointDetails>>> buckets = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        int totalDistance = getFurthestDistance(robots);
        addToBucket(buckets, totalDistance, robots);

        while (!allRobotsReachedShelters(robots)) {
            while (buckets.get(totalDistance).isEmpty()) {
                totalDistance++;
            }
            robots = buckets.get(totalDistance).poll();
            if (!visited.add(getKey(robots))) {
                continue;
            }

            int nextSteps = totalDistance - getFurthestDistance(robots) + 1;
            for (int[] direction : DIRECTIONS) {
                List<PointDetails> movedRobots = moveRobots(map, paths, robots, direction);
                if (!visited.contains(getKey(movedRobots))) {
                    addToBucket(buckets, nextSteps + getFurthestDistance(movedRobots), movedRobots);
                }
            }
        }
        return totalDistance;
    }

    private void addToBucket(List<Queue<List<PointDetails>>> buckets, int totalDistance, List<PointDetails> robots) {
        while (buckets.size() <= totalDistance) {
            buckets.add(new ArrayDeque<>());
        }
        buckets.get(totalDistance).add(robots);
    }

    private List<PointDetails> moveRobots(char[][] map, List<PathData> paths, List<PointDetails> robots, int[] direction) {
        List<PointDetails> movedRobots = new ArrayList<>();
        for (int i = 0; i < robots.size(); i++) {
            PathData pathData = paths.get(i);
            PointDetails robot = robots.get(i);
            int newX = robot.x() + direction[0];
            int newY = robot.y() + direction[1];

            PointDetails movedPoint = pathData.pointLookup[newX][newY];
            if (movedPoint == null) {
                movedRobots.add(robot);
            }
            else {
                movedRobots.add(movedPoint);
            }
        }
        return movedRobots;
    }

    private int getFurthestDistance(List<PointDetails> robots) {
        int maxDistance = 0;
        for (PointDetails robot : robots) {
            if (robot.distance() > maxDistance) {
                maxDistance = robot.distance();
            }
        }
        return maxDistance;
    }

    private boolean allRobotsReachedShelters(List<PointDetails> robots) {
        for (PointDetails robot : robots) {
            if (robot.distance() != 0) {
                return false;
            }
        }
        return true;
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
            for (int[] shelter : shelters) {
                PointDetails[][] pointLookup = buildPointLookup(map, shelter);
                PointDetails currentPosition = pointLookup[robot[0]][robot[1]];
                if (currentPosition == null) {
                    continue;
                }
                paths.add(new PathData(currentPosition, pointLookup));
            }
        }

        return paths;
    }

    private PointDetails[][] buildPointLookup(char[][] map, int[] shelter) {
        PointDetails[][] pointLookup = new PointDetails[map.length][map[0].length];
        Queue<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{shelter[0], shelter[1]});
        pointLookup[shelter[0]][shelter[1]] = new PointDetails(shelter[0], shelter[1], 0);

        while (!queue.isEmpty()) {
            int[] point = queue.poll();
            int x = point[0];
            int y = point[1];
            int distance = pointLookup[x][y].distance();

            for (int[] direction : DIRECTIONS) {
                int newX = x + direction[0];
                int newY = y + direction[1];
                if (map[newX][newY] == '#' || pointLookup[newX][newY] != null) {
                    continue;
                }
                pointLookup[newX][newY] = new PointDetails(newX, newY, distance + 1);
                queue.add(new int[]{newX, newY});
            }
        }
        return pointLookup;
    }

    private String getKey(List<PointDetails> robots) {
        StringBuilder sb = new StringBuilder();
        for (PointDetails robot : robots) {
            sb.append(robot.x()).append(",").append(robot.y()).append(";");
        }
        return sb.toString();
    }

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
        new Day10b().solve();
    }
}
