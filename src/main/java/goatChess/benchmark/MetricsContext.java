package goatChess.benchmark;

/**
 * Przechowuje {@link PuzzleMetrics} bieżącego wątku. {@code ThreadLocal} jest konieczny,
 * bo każdy wątek generatora ma własnego Stockfisha i własne zadanie.
 */
public final class MetricsContext {
    private static volatile boolean enabled = false;
    private static final ThreadLocal<PuzzleMetrics> CURRENT = new ThreadLocal<>();

    private MetricsContext() {
    }

    public static void enable() {
        enabled = true;
    }

    public static void disable() {
        enabled = false;
        CURRENT.remove();
    }

    public static boolean isEnabled() {
        return enabled;
    }

    /**
     * Rozpoczyna pomiar nowego zadania w bieżącym wątku.
     */
    public static PuzzleMetrics begin(String runId, int threads, int threadIdx, int repeat, int puzzleIdx) {
        if (!enabled) {
            return PuzzleMetrics.NOOP;
        }
        PuzzleMetrics metrics = new PuzzleMetrics(runId, threads, threadIdx, repeat, puzzleIdx);
        CURRENT.set(metrics);
        return metrics;
    }

    /**
     * @return metryki bieżącego wątku albo pusty obiekt, gdy pomiar jest wyłączony lub brak kontekstu
     */
    public static PuzzleMetrics current() {
        if (!enabled) {
            return PuzzleMetrics.NOOP;
        }
        PuzzleMetrics metrics = CURRENT.get();
        return metrics != null ? metrics : PuzzleMetrics.NOOP;
    }

    /**
     * Zwraca metryki bieżącego wątku i czyści {@code ThreadLocal}.
     */
    public static PuzzleMetrics end() {
        PuzzleMetrics metrics = current();
        CURRENT.remove();
        return metrics;
    }
}
