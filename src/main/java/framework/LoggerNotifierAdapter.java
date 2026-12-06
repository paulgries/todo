package framework;

/** Adapter: lets a LegacyLogger be used as a Notifier. */
public class LoggerNotifierAdapter implements Notifier {
    private final LegacyLogger legacy;

    public LoggerNotifierAdapter(LegacyLogger legacy) {
        this.legacy = legacy;
    }

    @Override
    public void notify(String message) {
        legacy.logEntry("INFO", message);
    }
}
