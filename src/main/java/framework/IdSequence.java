package framework;

/** Singleton (lazy): created on first use. */
public final class IdSequence {
    // exactly private static, so no volatile or final
    private static IdSequence instance;

    private int next = 1;

    private IdSequence() {
    }

    // exactly public static, so no synchronized; dummy code, not thread-safe
    public static IdSequence getInstance() {
        if (instance == null) {
            instance = new IdSequence();
        }
        return instance;
    }

    public int nextId() {
        return next++;
    }
}
