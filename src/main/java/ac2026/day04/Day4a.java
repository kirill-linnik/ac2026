package ac2026.day04;

import java.io.IOException;
import java.util.List;

import ac2026.Base;

public class Day4a extends Base {
    private static final char WILDCARD = '?';

    @Override
    public void solve() throws IOException {
        List<String> lines = readLines("day04/4.txt");

        int result = 0;
        for (String line : lines) {
            int lineResult = 0;
            for ( int i = 1; i < line.length(); i++ ) {
                // start with wildcard pattern
                char[] pattern = new char[i];
                for (int j = 0; j < i; j++) {
                    pattern[j] = WILDCARD;
                }

                boolean isGoodPattern = true;
                for ( int j = 0; j < line.length(); j++ ) {
                    int patternIndex = j % i;
                    char lineChar = line.charAt(j);
                    if ( lineChar == WILDCARD ){
                        continue;
                    }
                    if (pattern[patternIndex] != WILDCARD && pattern[patternIndex] != lineChar) {
                        isGoodPattern = false;
                        break;
                    }
                    pattern[patternIndex] = lineChar;
                }
                if (isGoodPattern) {
                    System.out.println("Good pattern of length " + i + ": " + new String(pattern));
                    lineResult = i;
                    break;
                }
            }
            result += lineResult > 0 ? lineResult : line.length();
        }
        System.out.println("Total good patterns: " + result);
    }


    public static void main(String[] args) throws IOException {
        new Day4a().solve();
    }
}
