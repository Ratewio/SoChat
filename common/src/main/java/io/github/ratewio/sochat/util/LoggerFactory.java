package io.github.ratewio.sochat.util;

import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.logging.*;

public class LoggerFactory {
    private LoggerFactory() {
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String name;
        private String filePath;
        private Formatter formatter;
        private Level loglevel;

        private Builder() {
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder name(Class<?> clazz) {
            return name(clazz.getName());
        }

        public Builder level(Level loglevel) {
            this.loglevel = loglevel;
            return this;
        }

        public Builder file(String filePath) {
            this.filePath = filePath;
            return this;
        }

        public Builder formatter(Formatter formatter) {
            this.formatter = formatter;
            return this;
        }

        public Builder prettyFormatter() {
            return formatter(
                    new Formatter() {
                        private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());

                        @Override
                        public String format(LogRecord logRecord) {
                            String time = TIME_FORMATTER.format(Instant.ofEpochMilli(logRecord.getMillis()));
                            return String.format("[%s] [%s] [%s] %s%n", time, logRecord.getLevel(), logRecord.getLoggerName(), logRecord.getMessage());
                        }
                    }
            );
        }

        public Logger create() {
            if (this.name == null) {
                throw new IllegalStateException("Logger name must be specified via .name()");
            }

            Logger logger = Logger.getLogger(this.name);
            logger.setUseParentHandlers(false);
            logger.setLevel(loglevel);


            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setFormatter(formatter);
            consoleHandler.setLevel(loglevel);
            logger.addHandler(consoleHandler);

            try {
                FileHandler fileHandler = new FileHandler(this.filePath, true);
                fileHandler.setFormatter(formatter);
                fileHandler.setLevel(loglevel);
                logger.addHandler(fileHandler);
            } catch (IOException e) {
                System.err.println("Failed to initialize FileHandler for path: " + this.filePath);
                e.printStackTrace();
            }

            return logger;
        }
    }
}
