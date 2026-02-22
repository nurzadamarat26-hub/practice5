import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;



public class Logger {

    private static volatile Logger instance;

    private LogLevel currentLevel;
    private String logFilePath;
    private long maxFileSize = 1024 * 1024; // 1 MB
    private boolean logToConsole = true;

    private final Object lock = new Object();

    private Logger() {
        currentLevel = LogLevel.INFO;
        logFilePath = "app.log";
    }

    public static Logger getInstance() {
        if (instance == null) {
            synchronized (Logger.class) {
                if (instance == null) {
                    instance = new Logger();
                }
            }
        }
        return instance;
    }

    public void setLogLevel(LogLevel level) {
        this.currentLevel = level;
    }

    public void setLogToConsole(boolean enabled) {
        this.logToConsole = enabled;
    }

    public void log(String message, LogLevel level) {

        if (level.ordinal() < currentLevel.ordinal()) {
            return;
        }

        String time = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        String formattedMessage = time + " [" + level + "] " + message;

        synchronized (lock) {
            try {

                rotateIfNeeded();

                FileWriter writer = new FileWriter(logFilePath, true);
                writer.write(formattedMessage + System.lineSeparator());
                writer.close();

                if (logToConsole) {
                    System.out.println(formattedMessage);
                }

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void rotateIfNeeded() throws IOException {
        File file = new File(logFilePath);

        if (file.exists() && file.length() >= maxFileSize) {
            String newName = "app_" + System.currentTimeMillis() + ".log";
            file.renameTo(new File(newName));
        }
    }

    public void loadConfig(String configPath) {
        try {
            String content = new String(Files.readAllBytes(Paths.get(configPath)));

            if (content.contains("\"level\": \"ERROR\""))
                currentLevel = LogLevel.ERROR;
            else if (content.contains("\"level\": \"WARNING\""))
                currentLevel = LogLevel.WARNING;
            else
                currentLevel = LogLevel.INFO;

            if (content.contains("\"file\":")) {
                int start = content.indexOf("\"file\":") + 8;
                int end = content.indexOf("\"", start + 2);
                logFilePath = content.substring(start + 2, end);
            }

        } catch (IOException e) {
            System.out.println("Ошибка загрузки конфигурации");
        }
    }
}
