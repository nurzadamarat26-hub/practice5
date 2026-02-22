import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class LogReader {

    public static void readLogs(String filePath, LogLevel filterLevel) {

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.contains("[" + filterLevel + "]")) {
                    System.out.println(line);
                }
            }

        } catch (IOException e) {
            System.out.println("Ошибка чтения логов");
        }
    }
}