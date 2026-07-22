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
    public void shouldAssertTrueOnScholarsMatePuzzle() {
        Puzzle isScholarsMatePuzzle = new Puzzle(
                "r1bqkbnr/ppp2ppp/2np4/4p3/2B1P3/5Q2/PPPP1PPP/RNB1K1NR w KQkq - 0 4",
                List.of(new Move(Square.F3, Square.F7)),
                List.of(),
                800
        );
        Board board = new Board();
        board.loadFromFen(isScholarsMatePuzzle.FEN());

        assertTrue(isScholarsMate(board, isScholarsMatePuzzle.moveSequence()));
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
                "6k1/5ppp/8/8/8/8/5PPP/6K1 w - - 0 1",
                List.of(new Move(Square.G1, Square.G7)),
                List.of(),
                800
        );

        Board board = new Board();
        board.loadFromFen(isArabianMatePuzzle.FEN());

        assertTrue(isArabianMate(board, isArabianMatePuzzle.moveSequence()));
    }
}