package goatChess.benchmark;

import goatChess.Gra;
import goatChess.data.Puzzle;
import goatChess.engine.GeneticAlgorithm;
import goatChess.engine.MaiaClient;
import goatChess.engine.MaiaClientProxy;
import goatChess.engine.MaiaInterface;
import goatChess.engine.RandomFenGenerator;
import goatChess.engine.StockfishClient;
import goatChess.io.CsvParser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Benchmark całego pipeline'u bez GUI: seria N zadań × liczba wątków × powtórzenia.
 *
 * <p>Wynik: {@code pipeline_metrics.csv} (wiersz = zadanie), {@code batch_metrics.csv}
 * (wiersz = seria), {@code environment.json} i {@code benchmark_puzzles.csv}.</p>
 *
 * <p>Uruchomienie: {@code java -cp ... goatChess.benchmark.PipelineBenchmark --threads 4 --puzzles 100}.</p>
 */
public class PipelineBenchmark {
    private static final String BENCHMARK_PUZZLES_FILE = "benchmark_puzzles.csv";
    private static final String WARMUP_FEN = "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3";

    private final BenchmarkConfig config;
    private final String runId;
    private final Path puzzlesFile;

    public PipelineBenchmark(BenchmarkConfig config) {
        this.config = config;
        this.runId = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))
                + "-t" + config.threads();
        this.puzzlesFile = config.outputDir().resolve(BENCHMARK_PUZZLES_FILE);
    }

    public static void main(String[] args) throws Exception {
        BenchmarkEnvironment.useUtf8Console();
        System.setProperty("java.awt.headless", "true");
        BenchmarkConfig config = BenchmarkConfig.fromArgs(args);
        System.out.println("Konfiguracja benchmarku: " + config);
        try {
            new PipelineBenchmark(config).run();
        } catch (IllegalStateException e) {
            System.err.println("BŁĄD: " + e.getMessage());
            System.exit(2);
        }
        System.exit(0);
    }

    public void run() throws Exception {
        if (config.maiaEnabled()) {
            // bez działającej Maii każde zadanie dostałoby Elo 2700, a pomiary byłyby bezwartościowe
            BenchmarkEnvironment.verifyMaiaPython();
        }
        Files.createDirectories(config.outputDir());
        BenchmarkEnvironment.writeEnvironmentJson(config.outputDir(), config);
        GeneticAlgorithm.setQuiet(config.quietGa());

        startMaia();

        try (MetricsCsvWriter pipelineWriter = MetricsCsvWriter.forPipeline(config.outputDir());
             MetricsCsvWriter batchWriter = new MetricsCsvWriter(
                     config.outputDir().resolve(MetricsCsvWriter.BATCH_FILE), batchHeader())) {

            warmup();
            MetricsContext.enable();
            String gitCommit = BenchmarkEnvironment.gitCommit();

            for (int repeat = 0; repeat < config.repeats(); repeat++) {
                System.out.printf("=== Powtórzenie %d/%d, wątki: %d ===%n", repeat + 1, config.repeats(), config.threads());
                BatchResult result = runSeries(repeat, pipelineWriter);
                double minutes = result.wallTimeNs() / 60_000_000_000.0;
                double throughput = minutes > 0 ? result.accepted() / minutes : 0;
                batchWriter.writeRow(
                        runId,
                        Instant.now().toString(),
                        String.valueOf(config.threads()),
                        String.valueOf(repeat),
                        String.valueOf(result.accepted()),
                        String.valueOf(result.timeouts()),
                        String.valueOf(result.errors()),
                        PuzzleMetrics.formatMs(result.wallTimeNs()),
                        String.format(Locale.ROOT, "%.4f", throughput),
                        String.valueOf(config.maiaEnabled()),
                        gitCommit
                );
                System.out.printf(Locale.ROOT, "Seria zakończona: %d zadań, %d timeoutów, %d błędów, %.2f min%n",
                        result.accepted(), result.timeouts(), result.errors(), minutes);
            }
        } finally {
            MetricsContext.disable();
            stopMaia();
        }
    }

    private static String[] batchHeader() {
        return new String[]{"run_id", "timestamp", "thread_count", "repeat", "puzzle_count", "timeout_count",
                "error_count", "wall_time_ms", "throughput_per_min", "maia_enabled", "git_commit"};
    }

    /**
     * Uruchamia jedną serię {@code config.puzzles()} zadań na {@code config.threads()} wątkach.
     * Zamiast {@code SwingWorker} (pula 10 wątków, wymaga EDT) używany jest {@link ExecutorService}.
     */
    private BatchResult runSeries(int repeat, MetricsCsvWriter writer) throws Exception {
        int threads = config.threads();
        List<StockfishClient> engines = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            StockfishClient sf = new StockfishClient();
            sf.startEngine();
            engines.add(sf);
        }

        AtomicInteger nextPuzzle = new AtomicInteger();
        AtomicInteger accepted = new AtomicInteger();
        AtomicInteger timeouts = new AtomicInteger();
        AtomicInteger errors = new AtomicInteger();
        ExecutorService executor = Executors.newFixedThreadPool(threads);

        long wallStart = System.nanoTime();
        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int t = 0; t < threads; t++) {
                int threadIndex = t;
                StockfishClient sf = engines.get(t);
                futures.add(executor.submit(() -> {
                    int puzzleIndex;
                    while ((puzzleIndex = nextPuzzle.getAndIncrement()) < config.puzzles()) {
                        PuzzleMetrics m = generateOne(sf, repeat, threadIndex, puzzleIndex);
                        writer.write(m);
                        switch (m.getStatus()) {
                            case "ok" -> accepted.incrementAndGet();
                            case "timeout" -> timeouts.incrementAndGet();
                            default -> errors.incrementAndGet();
                        }
                    }
                }));
            }
            for (Future<?> f : futures) {
                f.get();
            }
        } finally {
            executor.shutdownNow();
            for (StockfishClient sf : engines) {
                stopStockfish(sf);
            }
        }
        long wallTime = System.nanoTime() - wallStart;
        return new BatchResult(accepted.get(), timeouts.get(), errors.get(), wallTime);
    }

    private PuzzleMetrics generateOne(StockfishClient sf, int repeat, int threadIndex, int puzzleIndex) {
        PuzzleMetrics metrics = MetricsContext.begin(runId, config.threads(), threadIndex, repeat, puzzleIndex);
        if (config.timeoutNs() > 0) {
            metrics.setDeadlineNs(System.nanoTime() + config.timeoutNs());
        }
        try {
            Puzzle puzzle = RandomFenGenerator.generateRandomValidFen(sf);
            StageTimer.time(PipelineStage.CSV_SAVE, () -> CsvParser.saveToFile(puzzle, puzzlesFile.toString()));
        } catch (BenchmarkTimeoutException e) {
            metrics.setStatus("timeout");
            System.out.printf("Timeout zadania %d (wątek %d)%n", puzzleIndex, threadIndex);
        } catch (RuntimeException e) {
            metrics.setStatus("error");
            System.err.println("Błąd generowania zadania " + puzzleIndex + ": " + e);
        }
        return MetricsContext.end();
    }

    /** Zadania rozgrzewkowe (JIT, start procesów) przy wyłączonym pomiarze. */
    private void warmup() {
        if (config.warmupPuzzles() <= 0) {
            return;
        }
        System.out.println("Rozgrzewka: " + config.warmupPuzzles() + " zadań");
        StockfishClient sf = new StockfishClient();
        sf.startEngine();
        try {
            for (int i = 0; i < config.warmupPuzzles(); i++) {
                RandomFenGenerator.generateRandomValidFen(sf);
            }
        } finally {
            stopStockfish(sf);
        }
    }

    /**
     * Tworzy 21 klientów Maia w {@code Gra.maiaClients} i rozgrzewa każdy jedną pozycją,
     * żeby zimny start procesu Pythona nie trafił do wyników.
     */
    private void startMaia() {
        if (!config.maiaEnabled()) {
            Gra.maiaClients = new MaiaInterface[0];
            return;
        }
        MaiaInterface[] clients = new MaiaInterface[MaiaClient.NUM_MAIA_ENGINES];
        for (int i = 0; i < clients.length; i++) {
            clients[i] = new MaiaClientProxy(MaiaClient.MIN_MAIA_ELO + i * MaiaClient.ELO_STEP);
        }
        Gra.maiaClients = clients;
        System.out.println("Rozgrzewanie " + clients.length + " procesów Maia...");
        for (int i = 0; i < clients.length; i++) {
            try {
                if (clients[i].getTopMove(WARMUP_FEN) == null) {
                    throw new IOException("brak odpowiedzi bestmove");
                }
            } catch (Exception e) {
                stopMaia();
                throw new IllegalStateException("Nie udało się uruchomić Maii "
                        + (MaiaClient.MIN_MAIA_ELO + i * MaiaClient.ELO_STEP) + ": " + e.getMessage(), e);
            }
        }
        System.out.println("Wszystkie procesy Maia działają.");
    }

    private void stopMaia() {
        if (Gra.maiaClients == null) {
            return;
        }
        for (MaiaInterface client : Gra.maiaClients) {
            if (client != null) {
                try {
                    client.stopEngine();
                } catch (RuntimeException ignored) {
                }
            }
        }
    }

    static void stopStockfish(StockfishClient sf) {
        if (sf.getEngineProcess() != null) {
            sf.getEngineProcess().destroy();
        }
    }

    private record BatchResult(int accepted, int timeouts, int errors, long wallTimeNs) {
    }
}
