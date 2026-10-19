package goatChess.classification;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.PuzzleType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static goatChess.data.PuzzleType.MATE_IN_1;

public class PuzzleClassifier {
    public static List<PuzzleType> classifyPuzzleTypes(Board board, List<Move> bestMoveSequence) {
        List<PuzzleType> puzzleTypeList = new ArrayList<>();
//
//        if (ChessUtils.isMateMove(board, bestMoveSequence)) {
//            MatePuzzleClassifier.classifyMatePuzzle(board, bestMoveSequence, puzzleTypeList);
//        }
//
//        Random random = new Random();
//        for (int i = 1; i < random.nextInt(5) + 2; i++) {
//            puzzleTypeList.add(PuzzleType.randomPuzzleType());
//        }
        puzzleTypeList.add(MATE_IN_1);
        return puzzleTypeList;
    }

}
