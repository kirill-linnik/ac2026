package ac2026.day05;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import ac2026.Base;

public class Day5a extends Base {

    private static final String OCT = "oct";
    private static final String BKSP = "bksp";

    @Override
    public void solve() throws IOException {
        String line = readLines("day05/5.txt").get(0);
        Set<Integer> seenNumber = new HashSet<>();

        List<List<String>> combinations = produceCombinations(line);
        for (List<String> combination : combinations) {
            int result = 0;
            for (int i = 0; i < combination.size(); i++) {
                String button = combination.get(i);
                if (i == 0 && (OCT.equals(button) || BKSP.equals(button) || button.startsWith("/") || button.startsWith("*"))) {
                    break;
                }
                if (OCT.equals(button)) {
                    result = Integer.parseInt(Integer.toOctalString(result));
                } else if (BKSP.equals(button)) {
                    result /= 10;
                } else if (button.startsWith("/")) {
                    result /= Integer.parseInt(button.substring(1));
                } else if (button.startsWith("*")) {
                    result *= Integer.parseInt(button.substring(1));
                } else if (button.contains("->")) {
                    String[] parts = button.split("->");
                    String from = parts[0];
                    String to = parts[1];
                    result = Integer.parseInt(new String((result + "").getBytes()).replace(from, to));
                } else {
                    result = result * 10 + Integer.parseInt(button);
                }
            }
            seenNumber.add(result);
        }
        int result = seenNumber.stream().mapToInt(Integer::intValue).sum();
        System.out.println(result);
    }

    private List<List<String>> produceCombinations(String line) {
        String[] rawButtons = line.split(" ");
        List<String> buttons = new ArrayList<>();

        for (String rawButton : rawButtons) {
            String button = rawButton.substring(1).substring(0, rawButton.length() - 2);
            buttons.add(button);
        }

        List<List<String>> combinations = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            combinations.addAll(getAllPermutationsWithRepetition(buttons, i));
        }

        return combinations;
    }

    public static void main(String[] args) throws IOException {
        new Day5a().solve();
    }
}
