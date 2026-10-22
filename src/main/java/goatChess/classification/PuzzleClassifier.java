package goatChess.classification;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.PuzzleSequence;
import goatChess.data.PuzzleType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PuzzleClassifier {
    public static List<PuzzleType> classifyPuzzleTypes(Board board, List<Move> bestMoveSequence, int positionEstimation) {
        List<PuzzleType> puzzleTypeList = new ArrayList<>();
        List<Board> boardStates = generateBoardStates(board, bestMoveSequence);
        PuzzleSequence puzzleSequence = new PuzzleSequence(boardStates, bestMoveSequence);

        MatePuzzleClassifier.classifyMatePuzzle(puzzleSequence, puzzleTypeList);
        PositionalMotifPuzzleClassifier.classifyPositionalMotifPuzzle(puzzleSequence, puzzleTypeList);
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

    public static List<Board> generateBoardStates(Board board, List<Move> bestMoveSequence) {
        List<Board> boardStates = new ArrayList<>();
        Board currentBoard = board.clone();
        boardStates.add(currentBoard.clone());

        for (int i = 0; i < bestMoveSequence.size() - 1; i++) {
            Move move = bestMoveSequence.get(i);
            currentBoard.doMove(move);
            boardStates.add(currentBoard.clone());
        }



        return boardStates;
    }

}
