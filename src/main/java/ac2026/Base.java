package ac2026;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public abstract class Base {
    protected List<String> readLines(String filename) throws IOException {
        return Files.readAllLines(Path.of("src", "main", "java", "ac2026", filename));
    }

    public abstract void solve() throws IOException;
}
