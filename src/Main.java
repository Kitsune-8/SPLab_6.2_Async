import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.*;

class SimpleFileCopy {

    public static void main(String[] args) {
        try {
            createTestFiles();

            String[][] files = {
                    {"test1.txt", "backup/test1_copy.txt"},
                    {"test2.txt", "backup/test2_copy.txt"},
                    {"test3.txt", "backup/test3_copy.txt"}
            };

            System.out.println(">>> Синхронное копирование <<<");
            long syncTime = copyFilesSync(files);
            System.out.println("Синхронное время: " + syncTime + " мс");

            System.out.println("\n>>> Асинхронное копирование <<<");
            long asyncTime = copyFilesAsync(files);
            System.out.println("Асинхронное время: " + asyncTime + " мс");

        } catch (Exception e) {
            System.out.println("Ошибка при создании тестовых файлов: " + e.getMessage());
        }
    }

    // Синхронное копирование
    public static long copyFilesSync(String[][] filePairs) {
        long start = System.currentTimeMillis();

        for (String[] pair : filePairs) {
            try {
                Files.copy(
                        Paths.get(pair[0]),
                        Paths.get(pair[1]),
                        StandardCopyOption.REPLACE_EXISTING
                );
                System.out.println("Синхронно скопирован: " + pair[0]);
            } catch (IOException e) {
                System.out.println("Ошибка копирования: " + pair[0] + " - " + e.getMessage());
            }
        }

        return System.currentTimeMillis() - start;
    }

    // Асинхронное копирование
    public static long copyFilesAsync(String[][] filePairs) throws Exception {
        long start = System.currentTimeMillis();

        ExecutorService executor = Executors.newFixedThreadPool(2);

        // Запуск копирования в отдельных потоках
        Future<?>[] tasks = new Future[filePairs.length];
        for (int i = 0; i < filePairs.length; i++) {
            String[] pair = filePairs[i];
            tasks[i] = executor.submit(() -> {
                try {
                    Files.copy(
                            Paths.get(pair[0]),
                            Paths.get(pair[1]),
                            StandardCopyOption.REPLACE_EXISTING
                    );
                    System.out.println("Асинхронно скопирован: " + pair[0]);
                } catch (IOException e) {
                    System.out.println("Ошибка копирования: " + pair[0] + " - " + e.getMessage());
                }
            });
        }

        // Ожидание завершения всех задач
        for (Future<?> task : tasks) {
            task.get();
        }

        executor.shutdown();
        return System.currentTimeMillis() - start;
    }

    private static void createTestFiles() throws IOException {
        String[] files = {"test1.txt", "test2.txt", "test3.txt"};
        String content = "Простой текст для заполнения файла и увеличения его размера.\n".repeat(500);

        for (String file : files) {
            Files.write(Paths.get(file), content.getBytes());
        }
    }
}