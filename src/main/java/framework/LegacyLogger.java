package framework;

/** Adaptee: pre-existing class with an incompatible API. */
public class LegacyLogger {
    public void logEntry(String level, String text) {
        System.out.println("[" + level + "] " + text);
    }
}
