package ac2026.day08;

import java.io.IOException;
import java.util.List;

import ac2026.Base;

public class Day8a extends Base {
    @Override
    public void solve() throws IOException {
        List<String> lines = readLines("day08/8.txt");
        String seed = lines.get(0).substring(6);
        int start = Integer.parseInt(lines.get(1).substring(16));
        int length = Integer.parseInt(lines.get(2).substring(17));

        StringBuilder sb = new StringBuilder(seed);
        int currentPosition = 0;
        while ( sb.length() < start + length ) {
            sb.append(new StringBuilder(sb.substring(currentPosition, 2 * currentPosition + 1)).reverse());
            currentPosition++;
        }
        System.out.println("Phrase: " + sb.toString());
        System.out.println("Password: " + sb.substring(start - 1, start + length - 1));
    }

    public static void main(String[] args) throws IOException {
        new Day8a().solve();
    }
}
