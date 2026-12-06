package framework;

/** Singleton (eager): created once when the class loads. */
public final class AppConfig {
    // the instance field must be exactly private static, so no final here
    private static AppConfig instance = new AppConfig();

    private final String appName = "Todo";

    // private so nobody else can build one
    private AppConfig() {
    }

    public static AppConfig getInstance() {
        return instance;
    }

    public String getAppName() {
        return appName;
    }
}
