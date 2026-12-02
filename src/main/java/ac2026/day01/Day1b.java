package ac2026.day01;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ac2026.Base;

public class Day1b extends Base {
    @Override
    public void solve() throws IOException {
        int[] ids = readInts("day01/1.txt");
        Arrays.sort(ids);
        Map<Integer, Integer> occurrenceMap = new HashMap<>();
        for (int id : ids) {
            occurrenceMap.put(id, occurrenceMap.getOrDefault(id, 0) + 1);
        }
        List<Integer> threeLeastCommonOccurences = occurrenceMap.entrySet().stream()
            .sorted((e1, e2) -> e1.getValue().compareTo(e2.getValue()))
            .limit(3)
            .map(Map.Entry::getKey)
            .toList();
        
        long result = occurrenceMap.entrySet().stream()
            .filter(e -> threeLeastCommonOccurences.contains(e.getKey()))
            .mapToLong(e -> e.getKey())
            .reduce(1L, (a, b) -> a * b);
        System.out.println(result);
    }

    public static void main(String[] args) throws IOException {
        new Day1b().solve();
    }
}
