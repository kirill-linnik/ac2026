package ac2026;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public abstract class Base {

    protected List<String> readLines(String filename) throws IOException {
        return Files.readAllLines(Path.of("src", "main", "java", "ac2026", filename));
    }

    protected int[] readInts(String filename) throws IOException {
        List<String> lines = readLines(filename);
        int[] result = new int[lines.size()];
        for (int i = 0; i < lines.size(); i++) {
            result[i] = Integer.parseInt(lines.get(i));
        }
        return result;
    }

    protected char[][] readCharMatrix(String filename) throws IOException {
        List<String> lines = readLines(filename);
        char[][] result = new char[lines.size()][];
        for (int i = 0; i < lines.size(); i++) {
            result[i] = lines.get(i).toCharArray();
        }
        return result;
    }

    protected <T> List<List<T>> getAllPermutationsWithRepetition(List<T> items, int k) {
        List<List<T>> result = new ArrayList<>();
        generatePermutationsWithRepetition(new ArrayList<>(), items, k, result);
        return result;
    }

    private <T> void generatePermutationsWithRepetition(List<T> current, List<T> items, int k, List<List<T>> result) {
        if (current.size() == k) {
            result.add(new ArrayList<>(current));
            return;
        }
        for (T item : items) {
            current.add(item);
            generatePermutationsWithRepetition(current, items, k, result);
            current.remove(current.size() - 1);
        }
    }

    public abstract void solve() throws IOException;
}
