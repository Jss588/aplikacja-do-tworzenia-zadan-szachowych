package goatChess.benchmark;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Parametry uruchomienia {@link PipelineBenchmark}.
 *
 * <p>Argumenty: {@code --puzzles 100 --threads 4 --repeats 5 --warmup 2 --maia true
 * --out benchmark/results --quiet-ga true --timeout-min 10}.</p>
 *
 * @param puzzles        liczba zadań w jednej serii
 * @param threads        liczba wątków generatora
 * @param repeats        liczba powtórzeń serii
 * @param warmupPuzzles  zadania rozgrzewkowe (nie trafiają do CSV)
 * @param maiaEnabled    czy szacować Elo przez Maię
 * @param outputDir      katalog wyników
 * @param quietGa        wyłącza {@code println} w algorytmie genetycznym
 * @param timeoutMinutes limit czasu na jedno zadanie (0 = brak)
 */
public record BenchmarkConfig(
        int puzzles,
        int threads,
        int repeats,
        int warmupPuzzles,
        boolean maiaEnabled,
        Path outputDir,
        boolean quietGa,
        double timeoutMinutes
) {
    public static BenchmarkConfig defaults() {
        return new BenchmarkConfig(100, 1, 5, 2, true, Path.of("benchmark", "results"), true, 10);
    }

    public static BenchmarkConfig fromArgs(String[] args) {
        Map<String, String> map = parseArgs(args);
        BenchmarkConfig d = defaults();
        return new BenchmarkConfig(
                Integer.parseInt(map.getOrDefault("puzzles", String.valueOf(d.puzzles()))),
                Integer.parseInt(map.getOrDefault("threads", String.valueOf(d.threads()))),
                Integer.parseInt(map.getOrDefault("repeats", String.valueOf(d.repeats()))),
                Integer.parseInt(map.getOrDefault("warmup", String.valueOf(d.warmupPuzzles()))),
                Boolean.parseBoolean(map.getOrDefault("maia", String.valueOf(d.maiaEnabled()))),
                Path.of(map.getOrDefault("out", d.outputDir().toString())),
                Boolean.parseBoolean(map.getOrDefault("quiet-ga", String.valueOf(d.quietGa()))),
                Double.parseDouble(map.getOrDefault("timeout-min", String.valueOf(d.timeoutMinutes())))
        );
    }

    /** @return limit czasu zadania w nanosekundach (0 = brak) */
    public long timeoutNs() {
        return (long) (timeoutMinutes * 60_000_000_000L);
    }

    /**
     * Zamienia {@code --klucz wartość} na mapę. Wspólne dla wszystkich klas {@code main} benchmarku.
     */
    static Map<String, String> parseArgs(String[] args) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (!arg.startsWith("--")) {
                throw new IllegalArgumentException("Nieoczekiwany argument: " + arg);
            }
            String key = arg.substring(2);
            if (i + 1 >= args.length || args[i + 1].startsWith("--")) {
                map.put(key, "true");
            } else {
                map.put(key, args[++i]);
            }
        }
        return map;
    }
}
