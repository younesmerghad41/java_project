package common;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Singleton Logger — logs every critical event to console and file.
 * Design Pattern: Singleton
 */
public class Logger {
    private static Logger instance;
    private static final String LOG_FILE = "platform.log";
    private final PrintWriter writer;
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Logger() {
        PrintWriter pw = null;
        try {
            pw = new PrintWriter(new FileWriter(LOG_FILE, true), true);
        } catch (IOException e) {
            System.err.println("[Logger] Could not open log file: " + e.getMessage());
        }
        this.writer = pw;
    }

    public static synchronized Logger getInstance() {
        if (instance == null) instance = new Logger();
        return instance;
    }

    public synchronized void log(String source, String message) {
        String entry = String.format("[%s] [%s] %s", LocalDateTime.now().format(fmt), source, message);
        System.out.println(entry);
        if (writer != null) writer.println(entry);
    }

    public synchronized void error(String source, String message) {
        log(source, "ERROR: " + message);
    }
}
