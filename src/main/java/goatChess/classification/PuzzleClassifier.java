package goatChess.classification;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.PuzzleSequence;
import goatChess.data.PuzzleType;

import java.util.ArrayList;
import java.util.List;

public class PuzzleClassifier {
    public static List<PuzzleType> classifyPuzzleTypes(Board board, List<Move> bestMoveSequence, int positionEstimation) {
        List<PuzzleType> puzzleTypeList = new ArrayList<>();

        List<Board> boardStates = generatePuzzleBoardStates(board, bestMoveSequence);
        PuzzleSequence puzzleSequence = new PuzzleSequence(boardStates, bestMoveSequence);

        MatePuzzleClassifier.classifyMatePuzzle(puzzleSequence, puzzleTypeList);
        PositionalMotifPuzzleClassifier.classifyPositionalMotifPuzzle(puzzleSequence, puzzleTypeList);
        classifyAdvantage(puzzleTypeList, positionEstimation);

        int mainlineLength = bestMoveSequence.size() + 1;
        if (mainlineLength == 2) {
            puzzleTypeList.add(PuzzleType.ONE_MOVE);
        } else if (mainlineLength == 4) {
            puzzleTypeList.add(PuzzleType.SHORT);
        } else if (mainlineLength >= 8) {
            puzzleTypeList.add(PuzzleType.VERY_LONG);
        } else {
            puzzleTypeList.add(PuzzleType.LONG);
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

    @SuppressWarnings("unused")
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

    private static List<Board> generatePuzzleBoardStates(Board board, List<Move> moves) {
        List<Board> boardStates = new ArrayList<>();
        Board currentBoard = board.clone();
        boardStates.add(currentBoard.clone());
        for (int i = 0; i < moves.size() - 1; i++) {
            Move move = moves.get(i);
            currentBoard.doMove(move);
            boardStates.add(currentBoard.clone());
        }
        return boardStates;
    }
}
