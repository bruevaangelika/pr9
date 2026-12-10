
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    @TempDir
    Path tempDir;

    // ТЕСТ 1.
    // Проверка успешного копирования файла.
    @Test
    void testCopyFile() throws IOException {

        Path source = tempDir.resolve("source.txt");
        Path destination = tempDir.resolve("copy.txt");

        Files.writeString(source, "Hello Java",
                StandardCharsets.UTF_8);

        Main.copy(source, destination);

        assertTrue(Files.exists(destination));

        assertEquals(
                "Hello Java",
                Files.readString(destination)
        );
    }

    // ТЕСТ 2.
    // Проверка обработки ситуации,
    // когда исходный файл не существует.
    @Test
    void testCopyNonExistingFile() {

        Path source = tempDir.resolve("missing.txt");
        Path destination = tempDir.resolve("copy.txt");

        assertThrows(
                NoSuchFileException.class,
                () -> Main.copy(source, destination)
        );
    }

    // ТЕСТ 3.
    // Проверка правильности подсчёта строк файла.
    @Test
    void testCountLines() throws IOException {

        Path file = tempDir.resolve("lines.txt");

        Files.write(
                file,
                List.of("First line", "Second line", "Third line"),
                StandardCharsets.UTF_8
        );

        long result = Main.countLines(file);

        assertEquals(3, result);
    }

    // ТЕСТ 4.
    // Проверка фильтрации строк,
    // содержащих слово ERROR.
    @Test
    void testFilterErrorLines() throws IOException {

        Path file = tempDir.resolve("log.txt");

        Files.write(
                file,
                List.of(
                        "INFO Application started",
                        "ERROR Connection failed",
                        "WARNING Low memory",
                        "ERROR File not found"
                ),
                StandardCharsets.UTF_8
        );

        List<String> result = Main.filterErrorLines(file);

        assertEquals(2, result.size());

        assertTrue(result.get(0).contains("ERROR"));
        assertTrue(result.get(1).contains("ERROR"));
    }

    // ТЕСТ 5.
    // Проверка поиска файлов только с расширением .txt.
    @Test
    void testFindTxtFiles() throws IOException {

        Path directory = Files.createDirectory(
                tempDir.resolve("files"));

        Files.createFile(directory.resolve("one.txt"));
        Files.createFile(directory.resolve("two.txt"));
        Files.createFile(directory.resolve("three.java"));

        List<Path> result = Main.findTxtFiles(directory);

        assertEquals(2, result.size());

        assertTrue(result.stream()
                .allMatch(file -> file.toString().endsWith(".txt")));
    }
}
