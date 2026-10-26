package goatChess.classification;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.PieceType;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.PuzzleType;
import goatChess.data.PuzzleTypeStatistic;
import goatChess.engine.StockfishClient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class ChessMotifTester {
    private final String testDatasetPath = System.getenv("TEST_DATASET_PATH");

    public static void main(String[] args) throws IOException {
        new ChessMotifTester().loadData();
    }

    // Pomocnicza klasa mutowalna do zbierania statystyk przed utworzeniem rekordu
    private static class StatCounter {
        int properlyClassified = 0;
        int allOccurrences = 0;
        int falsePositives = 0;
        String fenOfFirstOccurrence = null;
    }

    public void loadData() throws IOException {
        if (testDatasetPath == null || testDatasetPath.isBlank()) {
            System.out.println("TEST_DATASET_PATH environment variable is not set.");
            return;
        }

        Path path = Paths.get(testDatasetPath);
        List<String> lines = Files.readAllLines(path);
        if (lines.isEmpty()) {
            System.out.println("The test dataset is empty.");
            return;
        }

        Map<PuzzleType, StatCounter> statisticsMap = new HashMap<>();
        int testedPuzzles = 0;
        int skippedRows = 0;
        int unknownTags = 0;

        StockfishClient stockfishClient = new StockfishClient();
        stockfishClient.startEngine();

        for (int i = 1; i < lines.size(); i++) {
            if (i % 1000 == 0) {
                System.out.println("Processing line: " + i);
            }

            if (i > 15000) {
                System.out.println("Reached 100,000 lines, stopping processing.");
                break;
            }
            String line = lines.get(i);
            String[] parts = line.split(",", -1);

            if (parts.length < 8 || parts[1].isBlank() || parts[2].isBlank()) {
                skippedRows++;
                continue;
            }

            String fen = parts[1];
            String moveSequence = parts[2];
            String puzzleMotifs = parts[7];

            List<String> moveStrings = Arrays.stream(moveSequence.trim().split("\\s+"))
                    .filter(move -> !move.isBlank())
                    .toList();
            if (moveStrings.size() < 2) {
                skippedRows++;
                continue;
            }
            List<String> motifs = List.of(puzzleMotifs.split(" "));

            Set<PuzzleType> expectedPuzzleTypes = EnumSet.noneOf(PuzzleType.class);
            for (String motif : motifs) {
                PuzzleType pt = PuzzleTypeAdapter.fromDatasetTag(motif);
                if (pt != null) {
                    expectedPuzzleTypes.add(pt);
                } else if (!motif.isBlank()) {
                    unknownTags++;
                }
            }

            List<Move> moves = new ArrayList<>();
            try {
                Board parsingBoard = new Board();
                parsingBoard.loadFromFen(fen);
                for (String move : moveStrings) {
                    if (move.length() < 4) {
                        throw new IllegalArgumentException("Invalid UCI move");
                    }
                    Square from = Square.fromValue(move.substring(0, 2).toUpperCase());
                    Square to = Square.fromValue(move.substring(2, 4).toUpperCase());
                    Piece promotion = Piece.NONE;
                    if (move.length() >= 5) {
                        PieceType promotionType = switch (Character.toLowerCase(move.charAt(4))) {
                            case 'q' -> PieceType.QUEEN;
                            case 'r' -> PieceType.ROOK;
                            case 'b' -> PieceType.BISHOP;
                            case 'n' -> PieceType.KNIGHT;
                            default -> throw new IllegalArgumentException("Invalid promotion piece");
                        };
                        Side side = parsingBoard.getSideToMove();
                        promotion = Piece.make(side, promotionType);
                    }
                    Move parsedMove = new Move(from, to, promotion);
                    if (!parsingBoard.isMoveLegal(parsedMove, true)) {
                        throw new IllegalArgumentException("Illegal UCI move");
                    }
                    moves.add(parsedMove);
                    parsingBoard.doMove(parsedMove);
                }
            } catch (RuntimeException exception) {
                skippedRows++;
                continue;
            }

            Move opponentMove = moves.get(0);
            List<Move> playerMoves = moves.subList(1, moveStrings.size());

            Board board = new Board();
            try {
                board.loadFromFen(fen);
                board.doMove(opponentMove);
            } catch (RuntimeException exception) {
                skippedRows++;
                continue;
            }

            int evaluation = stockfishClient.getCentipawnAdvantage(board.getFen(), 15);
            List<PuzzleType> classifiedPuzzles;
            try {
                classifiedPuzzles = PuzzleClassifier.classifyPuzzleTypes(board, playerMoves, evaluation);
            } catch (RuntimeException exception) {
                skippedRows++;
                continue;
            }
            testedPuzzles++;
            Set<PuzzleType> classifiedSet = new HashSet<>(classifiedPuzzles);

            for (PuzzleType expected : expectedPuzzleTypes) {
                StatCounter counter = statisticsMap.computeIfAbsent(expected, k -> new StatCounter());
                counter.allOccurrences++;
                if (counter.fenOfFirstOccurrence == null) {
                    counter.fenOfFirstOccurrence = fen;
                }
                if (classifiedSet.contains(expected)) {
                    counter.properlyClassified++;
                }
            }

            for (PuzzleType classified : classifiedSet) {
                if (!expectedPuzzleTypes.contains(classified)) {
                    StatCounter counter = statisticsMap.computeIfAbsent(classified, k -> new StatCounter());
                    counter.falsePositives++;
                }
            }

        }

        List<PuzzleTypeStatistic> finalStatistics = new ArrayList<>();
        for (Map.Entry<PuzzleType, StatCounter> entry : statisticsMap.entrySet()) {
            StatCounter sc = entry.getValue();
            finalStatistics.add(new PuzzleTypeStatistic(
                    entry.getKey(),
                    sc.properlyClassified,
                    sc.allOccurrences,
                    sc.falsePositives,
                    sc.fenOfFirstOccurrence
            ));
        }

        finalStatistics.sort(Comparator.comparing(stat -> stat.puzzleType().name()));
        System.out.println("\nResults for dataset: " + testDatasetPath);
        System.out.println("Przetestowano: " + testedPuzzles + " | Pominięto: " + skippedRows
                + " | Nieznane tagi: " + unknownTags);
        for (PuzzleTypeStatistic stat : finalStatistics) {
            System.out.println(stat);
            System.out.println("Skuteczność: " + stat.getPercentageString() + " | Błędnie pominięte: " + stat.getMisclassified());
        }
    }
}