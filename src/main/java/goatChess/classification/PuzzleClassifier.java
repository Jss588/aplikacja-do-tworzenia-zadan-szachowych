package goatChess.classification;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.PuzzleType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PuzzleClassifier {
    public static List<PuzzleType> classifyPuzzleTypes(Board board, List<Move> bestMoveSequence) {
        List<PuzzleType> puzzleTypeList = new ArrayList<>();

        if (ChessUtils.isMateMove(board, bestMoveSequence)) {
            MatePuzzleClassifier.classifyMatePuzzle(board, bestMoveSequence, puzzleTypeList);
        }

        Random random = new Random();
        for (int i = 1; i < random.nextInt(5) + 1; i++) {
            puzzleTypeList.add(PuzzleType.randomPuzzleType());
        }

        return puzzleTypeList;
    }

}
