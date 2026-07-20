package goatChess.classification;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.Puzzle;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MatePuzzleClassifierTest {

    @Test
    public void assertEmptyListOfPuzzleTypesOnNewBoard(){
        Puzzle startBoardPuzzle = new Puzzle(
                "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
                List.of(new Move(Square.D2, Square.D4)),
                List.of(),
                800
        );
        Board board = new Board();
        board.loadFromFen(startBoardPuzzle.FEN());
        MatePuzzleClassifier.classifyMatePuzzle(board, startBoardPuzzle.moveSequence(), startBoardPuzzle.puzzleTypes());
        assertTrue(startBoardPuzzle.puzzleTypes().isEmpty());
    }

    @Test
    public void shouldAssertTrueOnScholarsMatePuzzle() {
        Puzzle isScholarsMatePuzzle = new Puzzle(
                "r1bqkbnr/ppp2ppp/2np4/4p3/2B1P3/5Q2/PPPP1PPP/RNB1K1NR w KQkq - 0 4",
                List.of(new Move(Square.F3, Square.F7)),
                List.of(),
                800
        );
        Board board = new Board();
        board.loadFromFen(isScholarsMatePuzzle.FEN());

        assertTrue(MatePuzzleClassifier.isScholarsMate(board, isScholarsMatePuzzle.moveSequence()));
    }


    @Test
    public void shouldAssertTrueOnSmotheredMatePuzzle() {
        Puzzle isSmotheredMatePuzzle = new Puzzle(
                "kr6/pp6/8/3N4/8/8/8/1K6 w - - 0 1",
                List.of(new Move(Square.D5, Square.C7)),
                List.of(),
                800
        );
        Board board = new Board();
        board.loadFromFen(isSmotheredMatePuzzle.FEN());

        assertTrue(MatePuzzleClassifier.isSmotheredMate(board, isSmotheredMatePuzzle.moveSequence()));
    }


    @Test
    public void shouldAssertTrueOnBackRankMatePuzzle(){
        Puzzle isBackRankMatePuzzle = new Puzzle(
                "1k6/ppp5/8/8/8/8/8/K2R4 w - - 0 1",
                List.of(new Move(Square.D1, Square.D8)),
                List.of(),
                800
        );

        Board board = new Board();
        board.loadFromFen(isBackRankMatePuzzle.FEN());

        assertTrue(MatePuzzleClassifier.isBackRankMate(board, isBackRankMatePuzzle.moveSequence()));
    }

}