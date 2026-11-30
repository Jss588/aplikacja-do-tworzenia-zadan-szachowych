package goatChess.benchmark;

import goatChess.engine.MaiaClient;
import goatChess.engine.MaiaClientProxy;
import goatChess.engine.RandomFenGenerator;
import goatChess.engine.StockfishClient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Mierzy czas pojedynczych wywołań silników.
 * <ul>
 *     <li>Stockfish: K pozycji × głębokości (domyślnie 8 i 18) × {@code getTwoBestMovesWithResponses}.</li>
 *     <li>Maia: dla każdego z 21 poziomów jeden pomiar zimny (pierwsze {@code getTopMove},
 *     czyli start procesu Pythona) i M ciepłych.</li>
 * </ul>
 *
 * <p>Argumenty: {@code --input generated_puzzles.csv --positions 50 --depths 8,18
 * --maia-warm 20 --maia true --stockfish true --out benchmark/results}.</p>
 *
 * <p>Wynik: {@code engine_calls.csv}.</p>
 */
public class EngineCallBenchmark {
    private static final String[] HEADER = {"engine", "parameter", "call_index", "cold_start", "duration_ms"};

    public static void main(String[] args) throws IOException {
        BenchmarkEnvironment.useUtf8Console();
        System.setProperty("java.awt.headless", "true");
        Map<String, String> params = BenchmarkConfig.parseArgs(args);
        Path input = Path.of(params.getOrDefault("input", "generated_puzzles.csv"));
        int positionsCount = Integer.parseInt(params.getOrDefault("positions", "50"));
        int[] depths = Arrays.stream(params.getOrDefault("depths", "8,18").split(","))
                .map(String::trim).mapToInt(Integer::parseInt).toArray();
        int maiaWarm = Integer.parseInt(params.getOrDefault("maia-warm", "20"));
        boolean runMaia = Boolean.parseBoolean(params.getOrDefault("maia", "true"));
        boolean runStockfish = Boolean.parseBoolean(params.getOrDefault("stockfish", "true"));
        Path outDir = Path.of(params.getOrDefault("out", "benchmark/results"));

        if (runMaia) {
            try {
                BenchmarkEnvironment.verifyMaiaPython();
            } catch (IllegalStateException e) {
                System.err.println("BŁĄD: " + e.getMessage());
                System.exit(2);
            }
        }

        List<String> positions = loadPositions(input, positionsCount);
        System.out.println("Pozycje testowe: " + positions.size());

        try (MetricsCsvWriter writer = new MetricsCsvWriter(
                outDir.resolve(MetricsCsvWriter.ENGINE_CALLS_FILE), HEADER)) {
            if (runStockfish) {
                benchmarkStockfish(writer, positions, depths);
            }
            if (runMaia) {
                benchmarkMaia(writer, positions, maiaWarm);
            }
        }
        System.exit(0);
    }

    private static void benchmarkStockfish(MetricsCsvWriter writer, List<String> positions, int[] depths) {
        StockfishClient sf = new StockfishClient();
        sf.startEngine();
        try {
            // rozgrzewka procesu i JIT, poza pomiarem
            sf.getTwoBestMovesWithResponses(positions.get(0), 8);
            for (int depth : depths) {
                System.out.println("Stockfish, głębokość " + depth);
                for (int i = 0; i < positions.size(); i++) {
                    long start = System.nanoTime();
                    sf.getTwoBestMovesWithResponses(positions.get(i), depth);
                    long elapsed = System.nanoTime() - start;
                    writer.writeRow("stockfish", String.valueOf(depth), String.valueOf(i), "false",
                            PuzzleMetrics.formatMs(elapsed));
                }
            }
        } finally {
            PipelineBenchmark.stopStockfish(sf);
        }
    }

    private static void benchmarkMaia(MetricsCsvWriter writer, List<String> positions, int warmCalls) {
        for (int level = 0; level < MaiaClient.NUM_MAIA_ENGINES; level++) {
            int elo = MaiaClient.MIN_MAIA_ELO + level * MaiaClient.ELO_STEP;
            System.out.println("Maia " + elo);
            MaiaClientProxy maia = new MaiaClientProxy(elo);
            try {
                // zimny start: pierwsze getTopMove tworzy proces Pythona
                long start = System.nanoTime();
                maia.getTopMove(positions.get(0));
                writer.writeRow("maia", String.valueOf(elo), "0", "true",
                        PuzzleMetrics.formatMs(System.nanoTime() - start));

                for (int i = 0; i < warmCalls; i++) {
                    String fen = positions.get(i % positions.size());
                    start = System.nanoTime();
                    maia.getTopMove(fen);
                    writer.writeRow("maia", String.valueOf(elo), String.valueOf(i + 1), "false",
                            PuzzleMetrics.formatMs(System.nanoTime() - start));
                }
            } catch (IOException e) {
                System.err.println("Błąd Maii " + elo + ": " + e.getMessage());
            } finally {
                maia.stopEngine();
            }
        }
    }

    /**
     * Wczytuje FEN-y z {@code generated_puzzles.csv} (pierwsza kolumna przed {@code ;}).
     * Plik nie jest modyfikowany. Gdy brakuje pozycji, uzupełnia je losowymi partiami.
     */
    private static List<String> loadPositions(Path input, int count) throws IOException {
        List<String> fens = new ArrayList<>();
        if (Files.exists(input)) {
            for (String line : Files.readAllLines(input, StandardCharsets.UTF_8)) {
                String fen = line.split(";", 2)[0].trim();
                if (!fen.isEmpty()) {
                    fens.add(fen);
                }
            }
        }
        Collections.shuffle(fens, new Random(42));
        if (fens.size() > count) {
            fens = new ArrayList<>(fens.subList(0, count));
        }
        while (fens.size() < count) {
            fens.add(RandomFenGenerator.generateFenListFromGame());
        }
        return fens;
    }
}
