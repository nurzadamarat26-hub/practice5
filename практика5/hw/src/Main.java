public class Main {

    public static void main(String[] args) {

        Logger logger = Logger.getInstance();

        logger.loadConfig("config.json");

        Runnable task1 = () -> {
            logger.log("Информационное сообщение", LogLevel.INFO);
            logger.log("Предупреждение", LogLevel.WARNING);
            logger.log("Ошибка в системе", LogLevel.ERROR);
        };

        Runnable task2 = () -> {
            logger.log("Второй поток INFO", LogLevel.INFO);
            logger.log("Второй поток ERROR", LogLevel.ERROR);
        };

        Thread t1 = new Thread(task1);
        Thread t2 = new Thread(task2);
        Thread t3 = new Thread(task1);

        t1.start();
        t2.start();
        t3.start();

        System.out.println("Один объект? " +
                (Logger.getInstance() == logger));

        System.out.println("\nТолько ERROR:");
        LogReader.readLogs("app.log", LogLevel.ERROR);
    }
}