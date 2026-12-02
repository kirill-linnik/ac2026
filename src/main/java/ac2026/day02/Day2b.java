package ac2026.day02;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import ac2026.Base;

public class Day2b extends Base {
    @Override
    public void solve() throws IOException {
        List<String> lines = readLines("day02/2.txt");
        String program = lines.get(0);
        char[] longestPathPattern = "rvbgyo".toCharArray(); //longest jumps
        
        for ( int i = 0; i < longestPathPattern.length; i++ ) {
            char step = longestPathPattern[i];
            program = program.replaceAll(step + "", i + "");
        }

        char[] programChars = program.toCharArray();
        Arrays.sort(programChars);
        StringBuilder sb = new StringBuilder();
        for ( char c : programChars ) {
            sb.append(longestPathPattern[Character.getNumericValue(c)]);
        }
        program = sb.toString();
        System.out.println("Sorted program chars: " + program);

        String pathPattern = "roygbv"; // and then, once we have it re-arranged, copy-paste from 2a
        String path = pathPattern;

        int position = 1;
        int distance = 0;
        for (char step : program.toCharArray()) {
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
        new Day2b().solve();
    }
}
