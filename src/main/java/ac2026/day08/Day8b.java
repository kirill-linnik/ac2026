package ac2026.day08;

import java.io.IOException;
import java.util.List;

import ac2026.Base;

public class Day8b extends Base {
    private static final long OFFSET = 100_000_000_000_000L;
    @Override
    public void solve() throws IOException {
        List<String> lines = readLines("day08/8.txt");
        String seed = lines.get(0).substring(6);
        long start = Long.parseLong(lines.get(1).substring(16)) + OFFSET;
        long length = Long.parseLong(lines.get(2).substring(17));

        int seedLength = seed.length();

        long nrOfIterations = 0;
        long lengthAfterIterations = seedLength;
        while ( lengthAfterIterations < start + length ) {
            nrOfIterations++;
            lengthAfterIterations += nrOfIterations;
        }

        int nrOfIterationsToCache = seedLength / 2 + seedLength % 2;
        StringBuilder cachedChars = new StringBuilder(seed);
        for ( int i = 0; i < nrOfIterationsToCache; i++ ) {
            cachedChars.append(new StringBuilder(seed.substring(i, 2 * i + 1)).reverse());
        }

        System.out.println("Number of iterations: " + nrOfIterations);
        System.out.println("Length after iterations: " + lengthAfterIterations);
        System.out.println("Cached chars: " + cachedChars);

        for ( int i = 0; i < length; i++) {
            long passwordCharPosition = start + i;
            long currentLength = lengthAfterIterations;
            long currentIteration = nrOfIterations;
            while ( passwordCharPosition > cachedChars.length() && currentIteration > nrOfIterationsToCache ) {
                currentLength -= currentIteration;
                if ( passwordCharPosition > currentLength ) {
                    long indexInIteration = passwordCharPosition - currentLength;
                    passwordCharPosition = 2 * currentIteration - indexInIteration;
                }
                currentIteration--;
            }
            System.out.print(cachedChars.charAt((int) passwordCharPosition - 1));
        }
    }

    public static void main(String[] args) throws IOException {
        new Day8b().solve();
    }
}
