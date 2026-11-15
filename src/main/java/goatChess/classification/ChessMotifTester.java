package goatChess.classification;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.PieceType;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.PuzzleType;
import goatChess.data.PuzzleTypeStatistic;
import goatChess.engine.StockfishClient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Loads a tagged puzzle dataset, classifies its positions, and reports classification statistics.
 */
public class ChessMotifTester {
    private final String testDatasetPath = System.getenv("TEST_DATASET_PATH");

    @SuppressWarnings("MismatchedQueryAndUpdateOfCollection")
    private final Map<PuzzleType, String> firstFalsePositiveFenMap = new HashMap<>();

    /**
     * Starts dataset loading and classification for the configured test dataset.
     */
    public static void main(String[] args) throws IOException {
        new ChessMotifTester().loadData();
    }

    /**
     * Validates the dataset configuration, runs classification, and prints aggregate results.
     */
    public void loadData() throws IOException {
        if (testDatasetPath == null || testDatasetPath.isBlank()) {
            System.out.println("TEST_DATASET_PATH environment variable is not set.");
            return;
        }

        List<String> lines = readDataset();
        if (lines.isEmpty()) {
            System.out.println("The test dataset is empty.");
            return;
        }

        Map<PuzzleType, PuzzleTypeStatistic> statistics = new HashMap<>();
        startStockfish();
        ProcessingSummary summary = processDataset(lines, statistics);

        printResults(statistics, summary);
    }

    /**
     * Reads all dataset rows from the path supplied through the environment.
     */
    private List<String> readDataset() throws IOException {
        Path path = Paths.get(testDatasetPath);
        return Files.readAllLines(path);
    }

    /**
     * Starts the Stockfish client used during puzzle classification.
     */
    private void startStockfish() {
        StockfishClient stockfishClient = new StockfishClient();
        stockfishClient.startEngine();
    }

    /**
     * Processes up to the configured dataset limit and aggregates row-level outcomes.
     */
    private ProcessingSummary processDataset(List<String> lines, Map<PuzzleType, PuzzleTypeStatistic> statistics) {
        int testedPuzzles = 0;
        int skippedRows = 0;
        int unknownTags = 0;

        for (int lineNumber = 1; lineNumber < lines.size() && lineNumber <= 100000; lineNumber++) {
            if (lineNumber % 1000 == 0) {
                System.out.println("Processing line: " + lineNumber);
            }

            LineResult result = processLine(lines.get(lineNumber), statistics);
            testedPuzzles += result.testedPuzzles();
            skippedRows += result.skippedRows();
            unknownTags += result.unknownTags();
        }

        return new ProcessingSummary(testedPuzzles, skippedRows, unknownTags);
    }

    /**
     * Parses one dataset row, builds its position, classifies it, and updates statistics.
     */
    private LineResult processLine(String line, Map<PuzzleType, PuzzleTypeStatistic> statistics) {
        String[] parts = line.split(",", -1);
        if (parts.length < 8 || parts[1].isBlank() || parts[2].isBlank()) {
            return LineResult.skipped();
        }

        String fen = parts[1];
        List<String> moveStrings = splitMoves(parts[2]);
        if (moveStrings.size() < 2) {
            return LineResult.skipped();
        }

        TagResult tagResult = parseExpectedPuzzleTypes(parts[7]);
        List<Move> moves;
        try {
            moves = parseMoves(fen, moveStrings);
        } catch (RuntimeException exception) {
            return new LineResult(0, 1, tagResult.unknownTags());
        }

        Board board;
        try {
            board = createBoardAfterOpponentMove(fen, moves.get(0));
        } catch (RuntimeException exception) {
            return new LineResult(0, 1, tagResult.unknownTags());
        }

        List<PuzzleType> classifiedPuzzles;
        try {
            int evaluation = 100;
            classifiedPuzzles = PuzzleClassifier.classifyPuzzleTypes(board, moves.subList(1, moves.size()), evaluation);
        } catch (RuntimeException exception) {
            return new LineResult(0, 1, tagResult.unknownTags());
        }

        updateStatistics(statistics, tagResult.expectedPuzzleTypes(), new HashSet<>(classifiedPuzzles), fen);
        return new LineResult(1, 0, tagResult.unknownTags());
    }

    /**
     * Splits a whitespace-separated move sequence into non-empty move strings.
     */
    private List<String> splitMoves(String moveSequence) {
        return Arrays.stream(moveSequence.trim().split("\\s+")).filter(move -> !move.isBlank()).toList();
    }

    /**
     * Converts dataset motif tags into expected puzzle types and counts unknown tags.
     */
    private TagResult parseExpectedPuzzleTypes(String puzzleMotifs) {
        Set<PuzzleType> expectedPuzzleTypes = EnumSet.noneOf(PuzzleType.class);
        int unknownTags = 0;

        for (String motif : puzzleMotifs.split(" ")) {
            PuzzleType puzzleType = PuzzleTypeAdapter.fromDatasetTag(motif);
            if (puzzleType != null) {
                expectedPuzzleTypes.add(puzzleType);
            } else if (!motif.isBlank()) {
                unknownTags++;
            }
        }

        return new TagResult(expectedPuzzleTypes, unknownTags);
    }

    /**
     * Parses and validates a complete legal move sequence from a FEN position.
     */
    private List<Move> parseMoves(String fen, List<String> moveStrings) {
        Board board = new Board();
        board.loadFromFen(fen);
        List<Move> moves = new ArrayList<>();

        for (String moveString : moveStrings) {
            Move move = parseMove(board, moveString);
            if (!board.isMoveLegal(move, true)) {
                throw new IllegalArgumentException("Illegal UCI move");
            }
            moves.add(move);
            board.doMove(move);
        }

        return moves;
    }

    /**
     * Builds a chess move from UCI coordinates, including an optional promotion piece.
     */
    private Move parseMove(Board board, String moveString) {
        if (moveString.length() < 4) {
            throw new IllegalArgumentException("Invalid UCI move");
        }

        return ChessUtils.getMoveFromString(moveString, board.getFen());
    }

    /**
     * Loads a position and applies the first opponent move before classification.
     */
    private Board createBoardAfterOpponentMove(String fen, Move opponentMove) {
        Board board = new Board();
        board.loadFromFen(fen);
        board.doMove(opponentMove);
        return board;
    }

    /**
     * Updates occurrence, correct classification, and false-positive counters for one puzzle.
     */
    private void updateStatistics(
            Map<PuzzleType, PuzzleTypeStatistic> statistics,
            Set<PuzzleType> expectedPuzzleTypes,
            Set<PuzzleType> classifiedPuzzleTypes,
            String fen
    ) {
        for (PuzzleType expected : expectedPuzzleTypes) {
            boolean classifiedCorrectly = classifiedPuzzleTypes.contains(expected);
            PuzzleTypeStatistic current = getStatistic(statistics, expected);

            // Ustawiamy pierwszy FEN błędnego pominięcia, jeśli go jeszcze nie ma, a motyw pominięto
            String firstMisclass = current.fenOfFirstMisclassification();
            if (!classifiedCorrectly && firstMisclass == null) {
                firstMisclass = fen;
            }

            statistics.put(expected, new PuzzleTypeStatistic(
                    expected,
                    current.properlyClassified() + (classifiedCorrectly ? 1 : 0),
                    current.allOccurrences() + 1,
                    current.falsePositives(),
                    firstFen(current.fenOfFirstOccurrence(), fen),
                    firstMisclass
            ));
        }

        for (PuzzleType classified : classifiedPuzzleTypes) {
            if (!expectedPuzzleTypes.contains(classified)) {
                PuzzleTypeStatistic current = getStatistic(statistics, classified);
                statistics.put(classified, new PuzzleTypeStatistic(
                        classified,
                        current.properlyClassified(),
                        current.allOccurrences(),
                        current.falsePositives() + 1,
                        current.fenOfFirstOccurrence(),
                        current.fenOfFirstMisclassification()
                ));

                firstFalsePositiveFenMap.putIfAbsent(classified, fen);
            }
        }
    }

    /**
     * Returns the existing statistic for a type or creates an empty one.
     */
    private PuzzleTypeStatistic getStatistic(Map<PuzzleType, PuzzleTypeStatistic> statistics, PuzzleType puzzleType) {
        return statistics.computeIfAbsent(puzzleType, type -> new PuzzleTypeStatistic(type, 0, 0, 0, null, null));
    }

    /**
     * Keeps the first observed FEN while ignoring later occurrences.
     */
    private String firstFen(String currentFen, String fen) {
        return currentFen == null ? fen : currentFen;
    }

    /**
     * Prints sorted classification percentages for puzzle types found in the dataset.
     */
    private void printResults(Map<PuzzleType, PuzzleTypeStatistic> statistics, ProcessingSummary summary) {
        List<PuzzleTypeStatistic> sortedStatistics = statistics.values().stream().sorted(Comparator.comparing(statistic -> statistic.puzzleType().name())).toList();

        System.out.println("\nResults for dataset: " + testDatasetPath);
        System.out.println("Przetestowano: " + summary.testedPuzzles() + " | Pominięto: " + summary.skippedRows() + " | Nieznane tagi: " + summary.unknownTags());

        for (PuzzleTypeStatistic statistic : sortedStatistics) {
            if (statistic.allOccurrences() == 0) continue;
            //if (statistic.getPercentageString().equals("100,00%")) continue; // W celu sprawdzania jakie nie działają

//            System.out.println(statistic);
//            System.out.println("Skuteczność: " + statistic.getPercentageString() + " | Błędnie pominięte: " + statistic.getMisclassified());
//
//            if (firstFalsePositiveFenMap.containsKey(statistic.puzzleType())) {
//                System.out.println("Pierwszy FEN fałszywego pozytywu: " + firstFalsePositiveFenMap.get(statistic.puzzleType()));
//            }

            System.out.println(statistic.puzzleType() + ": " + statistic.getPercentageString());
        }
    }

    /** Holds the parsed expected puzzle types and the number of unrecognized dataset tags. */
    private record TagResult(Set<PuzzleType> expectedPuzzleTypes, int unknownTags) {
    }

    /** Summarizes the classification outcome for one processed dataset row. */
    private record LineResult(int testedPuzzles, int skippedRows, int unknownTags) {
        /**
         * Creates a line result representing one skipped dataset row.
         */
        private static LineResult skipped() {
            return new LineResult(0, 1, 0);
        }
    }

    /** Aggregates processed, skipped, and unknown-tag counts for the dataset run. */
    private record ProcessingSummary(int testedPuzzles, int skippedRows, int unknownTags) {
    }
}