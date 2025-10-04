/** Logging management using the Logging library
  * @author Lamia BOUFALA
  */
import java.util.logging.*;
import java.io.*;
import java.util.Date;

public class LoggingSetup {
    private static final Logger LOGGER = Logger.getLogger(LoggingSetup.class.getName());

    static {
        configureLogger();
    }

    private static void configureLogger() {
        LogManager.getLogManager().reset();
        LOGGER.setLevel(Level.ALL);

        try {
            
            FileHandler fileHandler = new FileHandler("SystemLog.log", 0, 1, true);
            fileHandler.setLevel(Level.ALL);
            fileHandler.setFormatter(new CustomFormatter());

            LOGGER.addHandler(fileHandler);
            
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize file handler for logger.", e);
        }
    }

    public static Logger getLogger() {
        return LOGGER;
    }

    // Custom Formatter for logs
    private static class CustomFormatter extends Formatter {
        @Override
        public String format(LogRecord record) {
            return String.format("%1$tF %1$tT [%2$s] [%3$s] %4$s %5$s%n",
                    new Date(record.getMillis()),
                    record.getSourceClassName(),
                    record.getLevel().getLocalizedName(),
                    record.getSourceMethodName(),
                    formatMessage(record));
        }
    }

    public static void main(String[] args) {
        LOGGER.info("Testing the LoggingSetup configuration.");
    }
}
