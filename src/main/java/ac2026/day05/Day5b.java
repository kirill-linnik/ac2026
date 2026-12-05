package ac2026.day05;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import ac2026.Base;

public class Day5b extends Base {

    private static final String OCT = "oct";
    private static final String BKSP = "bksp";

    @Override
    public void solve() throws IOException {
        String line = readLines("day05/5.txt").get(0);

        String[] rawButtons = line.split(" ");
        List<String> buttons = new ArrayList<>();

        for (String rawButton : rawButtons) {
            String button = rawButton.substring(1).substring(0, rawButton.length() - 2);
            buttons.add(button);
        }

        Map<Integer, Set<String>> resultMap = new HashMap<>();
        resultMap.put(0, new HashSet<>()); // starting point for any button

        boolean mapUpdated = true;
        while (mapUpdated) {
            mapUpdated = false;
            Map<Integer, Set<String>> newEntries = new HashMap<>();
            for (String button : buttons) {
                for (Map.Entry<Integer, Set<String>> entry : resultMap.entrySet()) {
                    int initialValue = entry.getKey();
                    Set<String> visitors = entry.getValue();
                    if (visitors.contains(button)) {
                        continue;
                    }
                    int newValue = getNewValue(initialValue, button);
                    if (newValue >= 10_000) {
                        continue;
                    }
                    visitors.add(button);
                    if (!resultMap.containsKey(newValue)) {
                        newEntries.put(newValue, new HashSet<>());
                    }
                }
            }
            if (!newEntries.isEmpty()) {
                mapUpdated = true;
                resultMap.putAll(newEntries);
            }
        }

        int result = resultMap.keySet().stream().reduce(0, (a, b) -> a + b);
        System.out.println(result);
    }

    private int getNewValue(int result, String button) {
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
        return result;
    }

    public static void main(String[] args) throws IOException {
        new Day5b().solve();
    }
}
