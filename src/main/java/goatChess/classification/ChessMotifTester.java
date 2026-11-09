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

public class ChessMotifTester {
    private final String testDatasetPath = System.getenv("TEST_DATASET_PATH");

    // Mapa dla fałszywych pozytywów (opcjonalnie można zostawić)
    private final Map<PuzzleType, String> firstFalsePositiveFenMap = new HashMap<>();

    public static void main(String[] args) throws IOException {
        new ChessMotifTester().loadData();
    }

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

    private List<String> readDataset() throws IOException {
        Path path = Paths.get(testDatasetPath);
        return Files.readAllLines(path);
    }

    private StockfishClient startStockfish() {
        StockfishClient stockfishClient = new StockfishClient();
        stockfishClient.startEngine();
        return stockfishClient;
    }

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

    private List<String> splitMoves(String moveSequence) {
        return Arrays.stream(moveSequence.trim().split("\\s+")).filter(move -> !move.isBlank()).toList();
    }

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

    private Move parseMove(Board board, String moveString) {
        if (moveString.length() < 4) {
            throw new IllegalArgumentException("Invalid UCI move");
        }

        Square from = Square.fromValue(moveString.substring(0, 2).toUpperCase());
        Square to = Square.fromValue(moveString.substring(2, 4).toUpperCase());
        Piece promotion = Piece.NONE;

        if (moveString.length() >= 5) {
            PieceType promotionType = switch (Character.toLowerCase(moveString.charAt(4))) {
                case 'q' -> PieceType.QUEEN;
                case 'r' -> PieceType.ROOK;
                case 'b' -> PieceType.BISHOP;
                case 'n' -> PieceType.KNIGHT;
                default -> throw new IllegalArgumentException("Invalid promotion piece");
            };
            promotion = Piece.make(board.getSideToMove(), promotionType);
        }

        return new Move(from, to, promotion);
    }

    private Board createBoardAfterOpponentMove(String fen, Move opponentMove) {
        Board board = new Board();
        board.loadFromFen(fen);
        board.doMove(opponentMove);
        return board;
    }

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

    private PuzzleTypeStatistic getStatistic(Map<PuzzleType, PuzzleTypeStatistic> statistics, PuzzleType puzzleType) {
        return statistics.computeIfAbsent(puzzleType, type -> new PuzzleTypeStatistic(type, 0, 0, 0, null, null));
    }

    private String firstFen(String currentFen, String fen) {
        return currentFen == null ? fen : currentFen;
    }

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

    private record TagResult(Set<PuzzleType> expectedPuzzleTypes, int unknownTags) {
    }

    private record LineResult(int testedPuzzles, int skippedRows, int unknownTags) {
        private static LineResult skipped() {
            return new LineResult(0, 1, 0);
        }
    }

    private record ProcessingSummary(int testedPuzzles, int skippedRows, int unknownTags) {
    }
}