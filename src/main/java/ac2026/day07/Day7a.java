package ac2026.day07;

import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import ac2026.Base;

public class Day7a extends Base {

    private static final String SHOVEL = "SHOVEL";
    private static final Pattern PRECISE_PATTERN = Pattern.compile("^(\\w+) is at (\\d+),(\\d+)");
    private static final Pattern RELATIVE_PATTERN = Pattern.compile("^(\\w+) is ([\\+\\-]?\\d+),([\\+\\-]?\\d+) from (\\w+)");
    private static final Pattern BETWEEN_PATTERN = Pattern.compile("^(\\w+) is between (\\w+) and (\\w+)");

    @Override
    public void solve() throws IOException {
        List<String> items = readLines("day07/7.txt");
        Map<String, Point> points = new HashMap<>();

        // process all points with exact position first
        for ( Iterator<String> it = items.iterator(); it.hasNext(); ) {
            String item = it.next();
            Matcher matcher = PRECISE_PATTERN.matcher(item);
            if (matcher.matches()) {
                String name = matcher.group(1);
                int x = Integer.parseInt(matcher.group(2));
                int y = Integer.parseInt(matcher.group(3));
                Point point = new Point(x, y);
                points.put(name, point);
                it.remove();
            }
        }

        // process all relative points
        boolean newPointFound = true;
        while ( !items.isEmpty() && newPointFound){
            newPointFound = false;
            for ( Iterator<String> it = items.iterator(); it.hasNext(); ) {
                String item = it.next();
                Matcher matcher = RELATIVE_PATTERN.matcher(item);
                if (matcher.matches()) {
                    String name = matcher.group(1);
                    int dx = Integer.parseInt(matcher.group(2));
                    int dy = Integer.parseInt(matcher.group(3));
                    String relativeTo = matcher.group(4);
                    Point relativePoint = points.get(relativeTo);
                    if (relativePoint != null) {
                        newPointFound = true;
                        Point point = new Point(relativePoint.x + dx, relativePoint.y + dy);
                        points.put(name, point);
                        it.remove();
                    }
                    else if ( points.containsKey(name) && relativePoint == null ) {
                        newPointFound = true;
                        Point point = new Point(points.get(name).x - dx, points.get(name).y - dy);
                        points.put(relativeTo, point);
                        it.remove();
                    }
                    continue;
                }
                matcher = BETWEEN_PATTERN.matcher(item);
                if (matcher.matches()) {
                    String name = matcher.group(1);
                    String pointA = matcher.group(2);
                    String pointB = matcher.group(3);
                    Point a = points.get(pointA);
                    Point b = points.get(pointB);
                    if (a != null && b != null) {
                        newPointFound = true;
                        Point point = new Point((a.x + b.x) / 2, (a.y + b.y) / 2);
                        points.put(name, point);
                        it.remove();
                        continue;
                    }
                    Point originalPoint = points.get(name);
                    if ( originalPoint == null ){
                        continue;
                    }
                    if ( a!= null && b == null ) {
                        newPointFound = true;
                        Point point = new Point(2 * originalPoint.x - a.x, 2 * originalPoint.y - a.y);
                        points.put(pointB, point);
                        it.remove();
                    }
                    else if ( b!= null && a == null ) {
                        newPointFound = true;
                        Point point = new Point(2 * originalPoint.x - b.x, 2 * originalPoint.y - b.y);
                        points.put(pointA, point);
                        it.remove();
                    }
                }
            }
        }

        System.out.println(SHOVEL + " is at " + points.get(SHOVEL));
        System.out.println("Remaining items count: " + items.size());
    }

    private record Point(int x, int y){}

    public static void main(String[] args) throws IOException {
        new Day7a().solve();
    }
}
