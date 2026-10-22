package goatChess.classification;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.PuzzleType;
import goatChess.data.PuzzleTypeStatistic;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ChessMotifTester {
//    private final List<PuzzleTypeStatistic> puzzleTypes;
    private final String testDatasetPath = System.getenv("TEST_DATASET_PATH");

    public ChessMotifTester() {
//        puzzleTypes = PuzzleType.getAllPuzzleTypes();
    }

    public void loadData() throws IOException {
        Path path = Paths.get(testDatasetPath);
        List<String> lines = Files.readAllLines(path);
        if (lines.isEmpty()) {
            System.out.println("The test dataset is empty.");
            return;
        }
        for (int i = 1; i < lines.size();i++) {
            String line = lines.get(i);
            String[] parts = line.split(",");

            String fen = parts[1];
            String moveSequence = parts[2];
            int rating = Integer.parseInt(parts[3]);
            String puzzleMotifs = parts[7];

            List<String> moveStrings = List.of(moveSequence.split(" "));
            List<String> motifs = List.of(puzzleMotifs.split(" "));

            List<Move> moves = new ArrayList<>();
            for (String move: moveStrings) {
                Square from = Square.fromValue(move.substring(0, 2).toUpperCase());
                Square to = Square.fromValue(move.substring(2, 4).toUpperCase());

                 moves.add(new Move(from, to));
            }

            Move opponentMove = moves.get(0); // Get the first move (the opponent's move)
            moves = moves.subList(1, moveStrings.size()); // Skip the first move (the opponent's move)

            Board board = new Board();
            board.loadFromFen(fen);

            board.doMove(opponentMove);
//dupa
            try {
                List<PuzzleType> classifiedPuzzles = PuzzleClassifier.classifyPuzzleTypes(board, moves, rating);
                System.out.println(i);
                System.out.println(classifiedPuzzles);
                System.out.println(motifs);
            } catch (Exception e) {
                System.out.println("Error classifying puzzle at line " + (i + 1) + ": " + e.getMessage());
                continue; // Skip to the next puzzle
            }
        }

    }

}
