package goatChess.benchmark;

import goatChess.data.Puzzle;
import goatChess.data.PuzzleType;

import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Mutowalny kolektor pomiarów jednego zadania. Jedna instancja na wątek (przez {@link MetricsContext}).
 */
public class PuzzleMetrics {
    /** Pusty obiekt używany, gdy pomiar jest wyłączony (wzorzec Null Object). */
    static final PuzzleMetrics NOOP = new NoopPuzzleMetrics();

    // identyfikacja
    private final String runId;
    private final int threadCount;
    private final int threadIndex;
    private final int repeat;
    private final int puzzleIndex;
    private final String timestamp = Instant.now().toString();

    // czasy w nanosekundach
    private final EnumMap<PipelineStage, Long> durationsNs = new EnumMap<>(PipelineStage.class);

    // liczniki
    private int gaRuns;
    private int gaGenerationsTotal;
    private int gaGenerationsLast;
    private int fitnessEvaluations;
    private final EnumMap<RejectReason, Integer> rejects = new EnumMap<>(RejectReason.class);
    private int isAPuzzleEngineCalls;
    private int maiaQueries;
    private boolean maiaColdStart;

    // wynik
    private int solutionLength;
    private int estimatedElo;
    private int motifCount;
    private String motifs = "";
    private String status = "ok";

    // limit czasu (0 = brak)
    private long deadlineNs;

    public PuzzleMetrics(String runId, int threadCount, int threadIndex, int repeat, int puzzleIndex) {
        this.runId = runId;
        this.threadCount = threadCount;
        this.threadIndex = threadIndex;
        this.repeat = repeat;
        this.puzzleIndex = puzzleIndex;
        for (PipelineStage stage : PipelineStage.values()) {
            durationsNs.put(stage, 0L);
        }
        for (RejectReason reason : RejectReason.values()) {
            rejects.put(reason, 0);
        }
    }

    /** Sumuje czas, bo GA i IS_A_PUZZLE powtarzają się w ramach jednego zadania. */
    public void addDuration(PipelineStage stage, long ns) {
        durationsNs.merge(stage, ns, Long::sum);
    }

    public long getDurationNs(PipelineStage stage) {
        return durationsNs.get(stage);
    }

    public void incrementGaRuns() {
        gaRuns++;
    }

    /** Wywoływane przy zakończeniu {@code StartAlgorithm}. */
    public void recordGaGenerations(int generations) {
        gaGenerationsTotal += generations;
        gaGenerationsLast = generations;
    }

    public void incrementFitnessEvaluations() {
        fitnessEvaluations++;
    }

    public void reject(RejectReason reason) {
        rejects.merge(reason, 1, Integer::sum);
    }

    public void incrementIsAPuzzleEngineCalls() {
        isAPuzzleEngineCalls++;
    }

    public void setMaiaQueries(int maiaQueries) {
        this.maiaQueries = maiaQueries;
    }

    public void markMaiaColdStart() {
        this.maiaColdStart = true;
    }

    public void setDeadlineNs(long deadlineNs) {
        this.deadlineNs = deadlineNs;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Rzuca {@link BenchmarkTimeoutException}, gdy minął limit czasu zadania.
     */
    public void checkDeadline() {
        if (deadlineNs != 0 && System.nanoTime() > deadlineNs) {
            throw new BenchmarkTimeoutException();
        }
    }

    /** Zapisuje atrybuty wygenerowanego zadania. */
    public void recordPuzzle(Puzzle puzzle) {
        if (puzzle == null) {
            return;
        }
        solutionLength = puzzle.moveSequence() == null ? 0 : puzzle.moveSequence().size();
        estimatedElo = puzzle.estimatedELORating() == null ? 0 : puzzle.estimatedELORating();
        List<PuzzleType> types = puzzle.puzzleTypes() == null ? List.of() : puzzle.puzzleTypes();
        motifCount = types.size();
        motifs = types.stream().map(Enum::name).collect(Collectors.joining("|"));
    }

    public static String[] csvHeader() {
        List<String> header = new ArrayList<>(List.of(
                "run_id", "timestamp", "thread_count", "thread_index", "repeat", "puzzle_index"));
        for (PipelineStage stage : PipelineStage.values()) {
            header.add(stage.csvColumn());
        }
        header.addAll(List.of("ga_runs", "ga_generations_total", "ga_generations_last", "fitness_evaluations"));
        for (RejectReason reason : RejectReason.values()) {
            header.add(reason.csvColumn());
        }
        header.addAll(List.of("is_a_puzzle_engine_calls", "maia_queries", "maia_cold_start",
                "solution_length", "estimated_elo", "motif_count", "motifs", "status"));
        return header.toArray(String[]::new);
    }

    /** Czasy w ms z dokładnością 0.001. */
    public String[] toCsvRow() {
        List<String> row = new ArrayList<>(List.of(
                runId, timestamp, String.valueOf(threadCount), String.valueOf(threadIndex),
                String.valueOf(repeat), String.valueOf(puzzleIndex)));
        for (PipelineStage stage : PipelineStage.values()) {
            row.add(formatMs(durationsNs.get(stage)));
        }
        row.add(String.valueOf(gaRuns));
        row.add(String.valueOf(gaGenerationsTotal));
        row.add(String.valueOf(gaGenerationsLast));
        row.add(String.valueOf(fitnessEvaluations));
        for (RejectReason reason : RejectReason.values()) {
            row.add(String.valueOf(rejects.get(reason)));
        }
        row.add(String.valueOf(isAPuzzleEngineCalls));
        row.add(String.valueOf(maiaQueries));
        row.add(String.valueOf(maiaColdStart));
        row.add(String.valueOf(solutionLength));
        row.add(String.valueOf(estimatedElo));
        row.add(String.valueOf(motifCount));
        row.add(motifs);
        row.add(status);
        return row.toArray(String[]::new);
    }

    static String formatMs(long ns) {
        return String.format(Locale.ROOT, "%.3f", ns / 1_000_000.0);
    }

    public String getStatus() {
        return status;
    }

    public int getMotifCount() {
        return motifCount;
    }

    /**
     * Implementacja, która niczego nie zapisuje. Zwracana przez {@link MetricsContext#current()},
     * gdy benchmark jest wyłączony, więc instrumentacja nie zmienia zachowania aplikacji.
     */
    private static final class NoopPuzzleMetrics extends PuzzleMetrics {
        private NoopPuzzleMetrics() {
            super("noop", 0, 0, 0, 0);
        }

        @Override public void addDuration(PipelineStage stage, long ns) { }
        @Override public void incrementGaRuns() { }
        @Override public void recordGaGenerations(int generations) { }
        @Override public void incrementFitnessEvaluations() { }
        @Override public void reject(RejectReason reason) { }
        @Override public void incrementIsAPuzzleEngineCalls() { }
        @Override public void setMaiaQueries(int maiaQueries) { }
        @Override public void markMaiaColdStart() { }
        @Override public void setDeadlineNs(long deadlineNs) { }
        @Override public void setStatus(String status) { }
        @Override public void checkDeadline() { }
        @Override public void recordPuzzle(Puzzle puzzle) { }
    }
}
