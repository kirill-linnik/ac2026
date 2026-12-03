package ac2026;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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

    public abstract void solve() throws IOException;
}
