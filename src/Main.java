
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Stream;

public class Main {

    // 1. Копирование файла с проверкой существования
    public static void copy(Path src, Path dst) throws IOException {
        if (!Files.exists(src)) {
            throw new NoSuchFileException(src.toString());
        }

        Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING);
    }

    // 2. Подсчёт количества строк в файле
    public static long countLines(Path file) throws IOException {
        try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
            return lines.count();
        }
    }

    // 3. Фильтрация строк, содержащих ERROR
    public static List<String> filterErrorLines(Path file) throws IOException {

        List<String> lines = Files.readAllLines(
                file, StandardCharsets.UTF_8);

        return lines.stream()
                .filter(line -> line.contains("ERROR"))
                .toList();
    }

    // 4. Поиск файлов с расширением .txt (нерекурсивно)
    public static List<Path> findTxtFiles(Path directory) throws IOException {

        try (Stream<Path> files = Files.list(directory)) {
            return files
                    .filter(Files::isRegularFile)
                    .filter(file -> file.getFileName()
                            .toString().endsWith(".txt"))
                    .toList();
        }
    }

    // 5. Рекурсивный поиск файлов с расширением .txt
    public static List<Path> findTxtFilesRecursive(Path directory)
            throws IOException {

        try (Stream<Path> files = Files.walk(directory)) {
            return files
                    .filter(Files::isRegularFile)
                    .filter(file -> file.getFileName()
                            .toString().endsWith(".txt"))
                    .toList();
        }
    }

    // 6. Главный метод программы
    public static void main(String[] args) {

        Path input = Paths.get("data/v01/log.txt");
        Path output = Paths.get("data/v01/output.txt");
        Path directory = Paths.get("data/v01");

        try {
            // Проверка существования входного файла
            if (!Files.exists(input)) {
                System.out.println("Входной файл не найден!");
                return;
            }

            // Подсчёт статистики
            List<String> lines = Files.readAllLines(
                    input, StandardCharsets.UTF_8);

            long words = lines.stream()
                    .filter(line -> !line.isBlank())
                    .mapToLong(line -> line.trim().split("\\s+").length)
                    .sum();

            long characters = lines.stream()
                    .mapToLong(String::length)
                    .sum();

            System.out.println("Количество строк: " + countLines(input));
            System.out.println("Количество слов: " + words);
            System.out.println("Количество символов: " + characters);

            // Запись отфильтрованных строк в output.txt
            Files.write(output, filterErrorLines(input),
                    StandardCharsets.UTF_8);

            System.out.println("Фильтрация завершена!");

            // Копирование входного файла
            copy(input, Paths.get("data/v01/log_copy.txt"));

            System.out.println("Копирование завершено!");

            // Нерекурсивный поиск файлов .txt
            System.out.println("\nФайлы .txt (только в текущей папке):");

            for (Path file : findTxtFiles(directory)) {
                System.out.println(file);
            }

            // Рекурсивный поиск файлов .txt
            System.out.println("\nФайлы .txt (включая вложенные папки):");

            for (Path file : findTxtFilesRecursive(directory)) {
                System.out.println(file);
            }

        } catch (IOException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
