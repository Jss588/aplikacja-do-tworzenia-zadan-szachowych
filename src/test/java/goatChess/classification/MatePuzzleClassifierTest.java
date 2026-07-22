package goatChess.classification;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.Puzzle;
import org.junit.jupiter.api.Test;
import java.util.List;

import static goatChess.classification.MatePuzzleClassifier.*;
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
        classifyMatePuzzle(board, startBoardPuzzle.moveSequence(), startBoardPuzzle.puzzleTypes());
        assertTrue(startBoardPuzzle.puzzleTypes().isEmpty());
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

        assertTrue(isSmotheredMate(board, isSmotheredMatePuzzle.moveSequence()));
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

        assertTrue(isBackRankMate(board, isBackRankMatePuzzle.moveSequence()));
    }

    @Test
    public void shouldAssertTrueOnAnastasiaMatePuzzle(){
        Puzzle isAnastasiaMatePuzzle = new Puzzle(
                "5r2/6p1/kp1Np2r/4Pp1p/1P1n1P2/8/6PP/5RK1 w - - 0 32",
                List.of(new Move(Square.F1, Square.A1)),
                List.of(),
                800
        );

        Board board = new Board();
        board.loadFromFen(isAnastasiaMatePuzzle.FEN());

        assertTrue(isAnastasiaMate(board, isAnastasiaMatePuzzle.moveSequence()));
    }
    //r4rk1/1p3pp1/8/2p1pNP1/4PnR1/P7/1q5N/3R3K w - - 0 33

    @Test
    public void shouldAssertTrueOnHookMatePuzzle(){
        Puzzle isHookMatePuzzle = new Puzzle(
                "2R5/5kp1/6N1/5P2/8/8/PPP5/1K6 w - - 2 2",
                List.of(new Move(Square.C8, Square.F8)),
                List.of(),
                800
        );

        Board board = new Board();
        board.loadFromFen(isHookMatePuzzle.FEN());

        assertTrue(isHookMate(board, isHookMatePuzzle.moveSequence()));
    }

    @Test
    public void shouldAssertTrueOnArabianMatePuzzle(){
        Puzzle isArabianMatePuzzle = new Puzzle(
                "7k/1R6/5N2/8/8/8/8/1K6 w - - 0 1",
                List.of(new Move(Square.B7, Square.H7)),
                List.of(),
                800
        );

        Board board = new Board();
        board.loadFromFen(isArabianMatePuzzle.FEN());

        assertTrue(isArabianMate(board, isArabianMatePuzzle.moveSequence()));
    }

    @Test
    public void shouldAssertTrueOnBodenMatePuzzle(){
        Puzzle isBodenMatePuzzle = new Puzzle(
                "5kr1/6p1/6B1/4B3/8/8/8/1K6 w - - 0 1",
                List.of(new Move(Square.E5, Square.D6)),
                List.of(),
                800
        );

        Board board = new Board();
        board.loadFromFen(isBodenMatePuzzle.FEN());

        assertTrue(isBodenMate(board, isBodenMatePuzzle.moveSequence(), false));
    }

    @Test
    public void shouldAssertFalseOnBodenMatePuzzleWhenCheckingForTwoBishopsMate() {
        Puzzle isBodenMatePuzzle = new Puzzle(
                "5kr1/6p1/6B1/4B3/8/8/8/1K6 w - - 0 1",
                List.of(new Move(Square.E5, Square.D6)),
                List.of(),
                800
        );

        Board board = new Board();
        board.loadFromFen(isBodenMatePuzzle.FEN());

        assertFalse(isBodenMate(board, isBodenMatePuzzle.moveSequence(), true));
    }

    @Test
    public void shouldAssertTrueTwoBishopsMatePuzzle(){
        Puzzle isBodenMatePuzzle = new Puzzle(
                "7k/5K2/6BB/8/8/8/8/8 w - - 0 1",
                List.of(new Move(Square.H6, Square.G7)),
                List.of(),
                800
        );

        Board board = new Board();
        board.loadFromFen(isBodenMatePuzzle.FEN());

        assertTrue(isBodenMate(board, isBodenMatePuzzle.moveSequence(), true));
    }

    @Test
    public void shouldAssertFalseOnTwoBishopsMatePuzzleWhenCheckingForBodenMate() {
        Puzzle isBodenMatePuzzle = new Puzzle(
                "7k/5K2/6BB/8/8/8/8/8 w - - 0 1",
                List.of(new Move(Square.H6, Square.G7)),
                List.of(),
                800
        );

        Board board = new Board();
        board.loadFromFen(isBodenMatePuzzle.FEN());

        assertFalse(isBodenMate(board, isBodenMatePuzzle.moveSequence(), false));
    }

    @Test
    public void shouldAssertTrueOnDoveTailMatePuzzle(){
        Puzzle isDoveTailMatePuzzle = new Puzzle(
                "8/8/3r4/3kr3/8/2Q5/8/K1R5 w - - 0 1",
                List.of(new Move(Square.C3, Square.C4)),
                List.of(),
                800
        );

        Board board = new Board();
        board.loadFromFen(isDoveTailMatePuzzle.FEN());

        assertTrue(isDoveTailMate(board, isDoveTailMatePuzzle.moveSequence()));
    }


}