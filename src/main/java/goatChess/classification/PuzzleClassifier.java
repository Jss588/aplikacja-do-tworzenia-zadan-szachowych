package goatChess.classification;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.benchmark.PipelineStage;
import goatChess.benchmark.StageTimer;
import goatChess.data.PuzzleSequence;
import goatChess.data.PuzzleType;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds board states and combines mate, motif, advantage, and length classifications.
 */
public class PuzzleClassifier {
    /**
     * Builds the sequence context and combines mate, positional, advantage, and length labels.
     */
    public static List<PuzzleType> classifyPuzzleTypes(Board board, List<Move> bestMoveSequence, int positionEstimation) {
        long totalStart = StageTimer.start();
        List<PuzzleType> puzzleTypeList = new ArrayList<>();

        long otherStart = StageTimer.start();
        List<Board> boardStates = generateBoardStates(board, bestMoveSequence);
        PuzzleSequence puzzleSequence = new PuzzleSequence(boardStates, bestMoveSequence);
        StageTimer.stop(PipelineStage.CLASSIFICATION_OTHER, otherStart);

        long mateStart = StageTimer.start();
        MatePuzzleClassifier.classifyMatePuzzle(puzzleSequence, puzzleTypeList);
        StageTimer.stop(PipelineStage.CLASSIFICATION_MATE, mateStart);

        long positionalStart = StageTimer.start();
        PositionalMotifPuzzleClassifier.classifyPositionalMotifPuzzle(puzzleSequence, puzzleTypeList);
        StageTimer.stop(PipelineStage.CLASSIFICATION_POSITIONAL, positionalStart);

        otherStart = StageTimer.start();
        classifyAdvantage(puzzleTypeList, positionEstimation);
        classifyPuzzleLength(bestMoveSequence, puzzleTypeList);
        StageTimer.stop(PipelineStage.CLASSIFICATION_OTHER, otherStart);

        StageTimer.stop(PipelineStage.CLASSIFICATION, totalStart);
        return puzzleTypeList;
    }

    /**
     * Adds a result label based on the length of the mainline sequence.
     */
    private static void classifyPuzzleLength(List<Move> bestMoveSequence, List<PuzzleType> puzzleTypeList) {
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
    }

    /**
     * Adds a result label based on the numeric position evaluation thresholds.
     */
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

    /**
     * Builds cloned board states before each move except the final move in the supplied sequence.
     */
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
