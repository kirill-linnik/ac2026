package ac2026.day11;

import java.io.IOException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import ac2026.Base;

public class Day11a extends Base {
    private static final Pattern ADD_PATTERN = Pattern.compile("^acc = acc \\+ ([\\-]*\\d+).*");
    private static final Pattern SUBSTRACT_PATTERN = Pattern.compile("^acc = ([\\-]*\\d+) \\- acc.*");
    private static final Pattern CONDITIONAL_PATTERN = Pattern.compile(".* if acc ([<>]{1}) ([\\-]*\\d+)$");

    @Override
    public void solve() throws IOException {
        List<String> lines = readLines("day11/11.txt");
        long result = findLocationId(lines);
        System.out.println(result);
    }

    private long findLocationId(List<String> lines) {
        long acc = 2026L;

        for (String line : lines) {
            Matcher matcher = CONDITIONAL_PATTERN.matcher(line);
            if (matcher.matches()) {
                String operator = matcher.group(1);
                long value = Long.parseLong(matcher.group(2));
                if (operator.equals(">") && acc <= value) {
                    continue;
                }
                else if (operator.equals("<") && acc >= value) {
                    continue;
                }
            }
            matcher = ADD_PATTERN.matcher(line);
            if (matcher.matches()) {
                acc += Long.parseLong(matcher.group(1));
                continue;
            }
            matcher = SUBSTRACT_PATTERN.matcher(line);
            if (matcher.matches()) {
                acc = Long.parseLong(matcher.group(1)) - acc;
                continue;
            }
            throw new IllegalArgumentException("Unrecognized line: " + line);
        }

        return acc; 
    }

    public static void main(String[] args) throws IOException {
        new Day11a().solve();
    }
}
