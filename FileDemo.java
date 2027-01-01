import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class FileDemo {
    public static void main(String[] args) throws IOException {
        Path file = Path.of("demo.txt");                  // which file

        Files.write(file, List.of("apple", "mango"));     // save 2 lines

        List<String> lines = Files.readAllLines(file);    // read them back
        System.out.println(lines);                        // [apple, mango]
    }
}