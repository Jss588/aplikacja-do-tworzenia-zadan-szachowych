package goatChess.classification;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.PuzzleType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PuzzleClassifier {
    public static List<PuzzleType> classifyPuzzleTypes(Board board, List<Move> bestMoveSequence, int positionEstimation) {
        List<PuzzleType> puzzleTypeList = new ArrayList<>();

        MatePuzzleClassifier.classifyMatePuzzle(board, bestMoveSequence, puzzleTypeList);
        classifyAdvantage(puzzleTypeList, positionEstimation);

        Random random = new Random();
        for (int i = 1; i < random.nextInt(5) + 2; i++) {
            puzzleTypeList.add(PuzzleType.randomPuzzleType());
        }

        return puzzleTypeList;
    }

    public static void classifyAdvantage(List<PuzzleType> puzzleTypeList, int positionEstimation) {
        if (positionEstimation > 600) {
            puzzleTypeList.add(PuzzleType.CRUSHING);
        } else if (positionEstimation > 200) {
            puzzleTypeList.add(PuzzleType.ADVANTAGE);
        }
        else {
            puzzleTypeList.add(PuzzleType.EQUALITY);
        }
    }

}
