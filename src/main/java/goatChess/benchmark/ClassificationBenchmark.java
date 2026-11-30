package goatChess.benchmark;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.classification.ChessUtils;
import goatChess.classification.PuzzleClassifier;
import goatChess.data.PuzzleType;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Mierzy czas {@link PuzzleClassifier#classifyPuzzleTypes} na zbiorze Lichess.
 * Nie wymaga Stockfisha ani Maii. Pierwsze zadania to rozgrzewka JIT i nie trafiają do pliku.
 *
 * <p>Argumenty: {@code --input src/main/resources/lichess_db_puzzle.csv --limit 10000
 * --warmup 500 --out benchmark/results}.</p>
 *
 * <p>Wynik: {@code classification_metrics.csv}.</p>
 */
public class ClassificationBenchmark {
    private static final String[] HEADER = {"puzzle_id", "lichess_rating", "solution_length",
            "total_us", "mate_us", "positional_us", "other_us", "motif_count"};
    /** Taka sama ocena pozycji jak w {@code ChessMotifTester}. */
    private static final int POSITION_EVALUATION = 100;

    public static void main(String[] args) throws IOException {
        BenchmarkEnvironment.useUtf8Console();
        Map<String, String> params = BenchmarkConfig.parseArgs(args);
        String defaultInput = System.getenv("TEST_DATASET_PATH") != null
                ? System.getenv("TEST_DATASET_PATH")
                : "src/main/resources/lichess_db_puzzle.csv";
        Path input = Path.of(params.getOrDefault("input", defaultInput));
        int limit = Integer.parseInt(params.getOrDefault("limit", "10000"));
        int warmup = Integer.parseInt(params.getOrDefault("warmup", "500"));
        Path outDir = Path.of(params.getOrDefault("out", "benchmark/results"));

        MetricsContext.enable();
        int measured = 0;
        int seen = 0;
        int skipped = 0;

        try (BufferedReader reader = Files.newBufferedReader(input, StandardCharsets.UTF_8);
             MetricsCsvWriter writer = new MetricsCsvWriter(
                     outDir.resolve(MetricsCsvWriter.CLASSIFICATION_FILE), HEADER)) {
            reader.readLine(); // nagłówek
            String line;
            while ((line = reader.readLine()) != null && measured < limit) {
                ParsedPuzzle parsed = parse(line);
                if (parsed == null) {
                    skipped++;
                    continue;
                }

                PuzzleMetrics m = MetricsContext.begin("classification", 1, 0, 0, seen);
                List<PuzzleType> types;
                try {
                    types = PuzzleClassifier.classifyPuzzleTypes(parsed.board(), parsed.solution(), POSITION_EVALUATION);
                } catch (RuntimeException e) {
                    MetricsContext.end();
                    skipped++;
                    continue;
                }
                MetricsContext.end();
                seen++;

                if (seen <= warmup) {
                    continue;
                }
                writer.writeRow(
                        parsed.id(),
                        parsed.rating(),
                        String.valueOf(parsed.solution().size()),
                        us(m.getDurationNs(PipelineStage.CLASSIFICATION)),
                        us(m.getDurationNs(PipelineStage.CLASSIFICATION_MATE)),
                        us(m.getDurationNs(PipelineStage.CLASSIFICATION_POSITIONAL)),
                        us(m.getDurationNs(PipelineStage.CLASSIFICATION_OTHER)),
                        String.valueOf(types.size())
                );
                measured++;
                if (measured % 1000 == 0) {
                    System.out.println("Zmierzono " + measured + " zadań");
                }
            }
        } finally {
            MetricsContext.disable();
        }
        System.out.printf("Gotowe: %d zmierzonych, %d rozgrzewkowych, %d pominiętych%n",
                measured, Math.min(seen, warmup), skipped);
    }

    private static String us(long ns) {
        return String.format(Locale.ROOT, "%.3f", ns / 1_000.0);
    }

    /**
     * Wiersz Lichess → plansza po ruchu przeciwnika i rozwiązanie {@code moves.subList(1, …)},
     * tak jak w {@code ChessMotifTester}.
     */
    private static ParsedPuzzle parse(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length < 8 || parts[1].isBlank() || parts[2].isBlank()) {
            return null;
        }
        String[] moveStrings = parts[2].trim().split("\\s+");
        if (moveStrings.length < 2) {
            return null;
        }
        try {
            Board board = new Board();
            board.loadFromFen(parts[1]);
            List<Move> moves = new ArrayList<>();
            for (String moveString : moveStrings) {
                Move move = ChessUtils.getMoveFromString(moveString, board.getFen());
                if (!board.isMoveLegal(move, true)) {
                    return null;
                }
                moves.add(move);
                board.doMove(move);
            }
            Board start = new Board();
            start.loadFromFen(parts[1]);
            start.doMove(moves.get(0));
            return new ParsedPuzzle(parts[0], parts[3], start, moves.subList(1, moves.size()));
        } catch (RuntimeException e) {
            return null;
        }
    }

    private record ParsedPuzzle(String id, String rating, Board board, List<Move> solution) {
    }
}
