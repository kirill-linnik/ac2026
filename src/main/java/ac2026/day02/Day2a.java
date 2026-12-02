package ac2026.day02;

import java.io.IOException;
import java.util.List;

import ac2026.Base;

public class Day2a extends Base {
    @Override
    public void solve() throws IOException {
        List<String> lines = readLines("day02/2.txt");
        char[] program = lines.get(0).toCharArray();
        String pathPattern = "roygbv";
        String path = pathPattern;

        int position = 1;
        int distance = 0;
        for (char step : program) {
            int nextIndex = path.indexOf(step, position);
            if (nextIndex == -1) {
                path += pathPattern;
                nextIndex = path.indexOf(step, position);
            }
            int stepDistance = nextIndex - position + 1;
            System.out.println("Step " + step + " distance is " + stepDistance);
            distance += stepDistance;
            position = nextIndex + 1;
        }

        System.out.println("Total distance: " + distance);
    }

    public static void main(String[] args) throws IOException {
        new Day2a().solve();
    }
}
