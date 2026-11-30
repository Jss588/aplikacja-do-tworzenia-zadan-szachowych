package goatChess.benchmark;

import java.util.function.Supplier;

/**
 * Pomiar czasu etapów przez {@link System#nanoTime()} (zegar monotoniczny).
 * Wynik trafia do {@link MetricsContext#current()}.
 */
public final class StageTimer {
    private StageTimer() {
    }

    public static <T> T time(PipelineStage stage, Supplier<T> body) {
        long start = System.nanoTime();
        try {
            return body.get();
        } finally {
            stop(stage, start);
        }
    }

    public static void time(PipelineStage stage, Runnable body) {
        long start = System.nanoTime();
        try {
            body.run();
        } finally {
            stop(stage, start);
        }
    }

    /** Dla kodu z {@code continue}/{@code return} w środku. */
    public static long start() {
        return System.nanoTime();
    }

    /**
     * Dodaje do etapu czas od {@code startNs} do teraz.
     *
     * @return zmierzony czas w nanosekundach
     */
    public static long stop(PipelineStage stage, long startNs) {
        long elapsed = System.nanoTime() - startNs;
        MetricsContext.current().addDuration(stage, elapsed);
        return elapsed;
    }
}
