package goatChess.classification;

import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.Puzzle;
import goatChess.data.PuzzleType;
import goatChess.data.PuzzleSequence;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static goatChess.classification.ChessUtils.*;
import static goatChess.classification.MatePuzzleClassifier.*;
import static org.junit.jupiter.api.Assertions.*;

public class MatePuzzleClassifierTest {

    @Test
    public void assertEmptyListOfPuzzleTypesOnNewBoard(){
        String fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
        Puzzle startBoardPuzzle = new Puzzle(
                fen,
                List.of(new Move(Square.D2, Square.D4)),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(startBoardPuzzle.FEN(), startBoardPuzzle.moveSequence());
        classifyMatePuzzle(sequence, startBoardPuzzle.puzzleTypes());
        assertTrue(startBoardPuzzle.puzzleTypes().isEmpty());
    }

    @Test
    public void shouldAssertAListOfPuzzleTypesOnMatePuzzle() {
        String fen = "5r1k/6pp/3NQ3/8/8/8/8/K7 w - - 0 1";
        List<String> movesStringList = List.of("d6f7", "h8g8", "f7h6", "g8h8", "e6g8", "f8g8", "h6f7");
        Puzzle matePuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                new ArrayList<>(),
                800
        );
        PuzzleSequence sequence = createSequence(matePuzzle.FEN(), matePuzzle.moveSequence());
        classifyMatePuzzle(sequence, matePuzzle.puzzleTypes());
        assertEquals(matePuzzle.puzzleTypes(), List.of(PuzzleType.MATE, PuzzleType.MATE_IN_4, PuzzleType.SMOTHERED_MATE));
    }

    @Test
    public void shouldDetectSmotheredMatePuzzle() {
        String fen = "kr6/pp6/8/3N4/8/8/8/1K6 w - - 0 1";
        Puzzle isSmotheredMatePuzzle = new Puzzle(
                fen,
                List.of(new Move(Square.D5, Square.C7)),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isSmotheredMatePuzzle.FEN(), isSmotheredMatePuzzle.moveSequence());
        assertTrue(isSmotheredMate(sequence));
    }

    @Test
    public void shouldDetectComplexSmotheredMatePuzzle() {
        String fen = "5r1k/6pp/3NQ3/8/8/8/8/K7 w - - 0 1";
        List<String> movesStringList = List.of("d6f7", "h8g8", "f7h6", "g8h8", "e6g8", "f8g8", "h6f7");
        Puzzle isSmotheredMatePuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isSmotheredMatePuzzle.FEN(), isSmotheredMatePuzzle.moveSequence());
        assertTrue(isSmotheredMate(sequence));
    }

    @Test
    public void shouldDetectBackRankMatePuzzle(){
        String fen = "1k6/ppp5/8/8/8/8/8/K2R4 w - - 0 1";
        Puzzle isBackRankMatePuzzle = new Puzzle(
                fen,
                List.of(new Move(Square.D1, Square.D8)),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isBackRankMatePuzzle.FEN(), isBackRankMatePuzzle.moveSequence());
        assertTrue(isBackRankMate(sequence));
    }

    @Test
    public void shouldDetectComplexBackRankMatePuzzle(){
        String fen = "7k/1r3ppp/2r5/R7/3r4/b3r3/8/K7 w - - 0 1";
        List<String> movesStringList = List.of("a5a8", "b7b8", "a8b8", "c6c8", "b8c8", "d4d8", "c8d8", "e3e8", "d8e8", "a3f8", "e8f8");
        Puzzle isBackRankMatePuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isBackRankMatePuzzle.FEN(), isBackRankMatePuzzle.moveSequence());
        assertTrue(isBackRankMate(sequence));
    }

    @Test
    public void shouldDetectAnastasiaMatePuzzle(){
        String fen = "5r2/6p1/kp1Np2r/4Pp1p/1P1n1P2/8/6PP/5RK1 w - - 0 32";
        Puzzle isAnastasiaMatePuzzle = new Puzzle(
                fen,
                List.of(new Move(Square.F1, Square.A1)),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isAnastasiaMatePuzzle.FEN(), isAnastasiaMatePuzzle.moveSequence());
        assertTrue(isAnastasiaMate(sequence));
    }

    @Test
    public void shouldDetectFlippedAnastasiaMatePuzzle(){
        String fen = "5r2/6p1/kp1Np2r/4Pp1p/1P1n1P2/8/6PP/5RK1 w - - 0 32";
        Puzzle isAnastasiaMatePuzzle = new Puzzle(
                fen,
                List.of(new Move(Square.F1, Square.A1)),
                List.of(),
                800
        );

        PuzzleSequence sequence = createFlippedSequence(isAnastasiaMatePuzzle.FEN(), isAnastasiaMatePuzzle.moveSequence());
        assertTrue(isAnastasiaMate(sequence));
    }

    @Test
    public void shouldDetectComplexAnastasiaMatePuzzle(){
        String fen = "1kr5/ppp5/5N2/8/1r6/2R1Q3/PP6/K7 w - - 0 1";
        List<String> movesStringList = List.of("f6d7", "b8a8", "e3a7", "a8a7", "c3a3", "b4a4", "a3a4");
        Puzzle isAnastasiaMatePuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isAnastasiaMatePuzzle.FEN(), isAnastasiaMatePuzzle.moveSequence());
        assertTrue(isAnastasiaMate(sequence));
    }

    @Test
    public void shouldDetectHookMatePuzzle(){
        String fen = "2R5/5kp1/6N1/5P2/8/8/PPP5/1K6 w - - 2 2";
        Puzzle isHookMatePuzzle = new Puzzle(
                fen,
                List.of(new Move(Square.C8, Square.F8)),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isHookMatePuzzle.FEN(), isHookMatePuzzle.moveSequence());
        assertTrue(isHookMate(sequence));
    }

    @Test
    public void shouldDetectComplexHookMatePuzzle(){
        String fen = "6kb/1rrr2pp/6N1/5P2/8/R7/PPP5/1K6 w - - 0 1";
        List<String> movesStringList = List.of("a3a8", "b7b8", "a8b8", "c7c8", "b8c8", "d7d8", "c8d8", "g8f7", "d8f8");
        Puzzle isHookMatePuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isHookMatePuzzle.FEN(), isHookMatePuzzle.moveSequence());
        assertTrue(isHookMate(sequence));
    }

    @Test
    public void shouldDetectArabianMatePuzzle(){
        String fen = "7k/1R6/5N2/8/8/8/8/1K6 w - - 0 1";
        Puzzle isArabianMatePuzzle = new Puzzle(
                fen,
                List.of(new Move(Square.B7, Square.H7)),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isArabianMatePuzzle.FEN(), isArabianMatePuzzle.moveSequence());
        assertTrue(isArabianMate(sequence));
    }

    @Test
    public void shouldDetectComplexArabianMatePuzzle(){
        String fen = "6R1/pppppp1p/7B/6Bp/8/5NB1/8/K3N2k w - - 0 1";
        List<String> movesStringList = List.of("g5e7", "c7c6", "g3e5", "h5h4", "g8g1");
        Puzzle isArabianMatePuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isArabianMatePuzzle.FEN(), isArabianMatePuzzle.moveSequence());
        assertTrue(isArabianMate(sequence));
    }

    @Test
    public void shouldDetectArabianMatePuzzle2(){
        String fen = "5bk1/2R4p/6p1/3b4/4NP1P/4P1K1/r7/8 w - - 3 46";
        List<String> movesStringList = List.of("e4f6", "g8h8", "c7h7");
        Puzzle isArabianMatePuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isArabianMatePuzzle.FEN(), isArabianMatePuzzle.moveSequence());
        assertTrue(isArabianMate(sequence));
    }

    @Test
    public void shouldDetectArabianMatePuzzle3(){
        String fen = "Q7/8/3B4/2p5/1rkn4/K7/8/8 b - - 2 54";
        List<String> movesStringList = List.of("d4b5", "a3a2", "b5c3", "a2a1", "b4b1");
        Puzzle isArabianMatePuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isArabianMatePuzzle.FEN(), isArabianMatePuzzle.moveSequence());
        assertTrue(isArabianMate(sequence));
    }

    @Test
    public void shouldDetectBodenMatePuzzle(){
        String fen = "5kr1/6p1/6B1/4B3/8/8/8/1K6 w - - 0 1";
        Puzzle isBodenMatePuzzle = new Puzzle(
                fen,
                List.of(new Move(Square.E5, Square.D6)),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isBodenMatePuzzle.FEN(), isBodenMatePuzzle.moveSequence());
        assertTrue(isBodenMate(sequence, false));
    }

    @Test
    public void shouldDetectComplexBodenMatePuzzle(){
        String fen = "1rk5/pp2p3/5p2/B5p1/8/8/8/K4B2 w - - 0 1";
        List<String> movesStringList = List.of("f1h3", "g5g4", "h3g4", "f6f5", "g4f5", "e7e6", "f5e6");
        Puzzle isBodenMatePuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isBodenMatePuzzle.FEN(), isBodenMatePuzzle.moveSequence());
        assertTrue(isBodenMate(sequence, false));
    }

    @Test
    public void shouldAssertFalseOnBodenMatePuzzleWhenCheckingForTwoBishopsMate() {
        String fen = "5kr1/6p1/6B1/4B3/8/8/8/1K6 w - - 0 1";
        Puzzle isBodenMatePuzzle = new Puzzle(
                fen,
                List.of(new Move(Square.E5, Square.D6)),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isBodenMatePuzzle.FEN(), isBodenMatePuzzle.moveSequence());
        assertFalse(isBodenMate(sequence, true));
    }

    @Test
    public void shouldDetectTwoBishopsMatePuzzle(){
        String fen = "7k/5K2/6BB/8/8/8/8/8 w - - 0 1";
        Puzzle isBodenMatePuzzle = new Puzzle(
                fen,
                List.of(new Move(Square.H6, Square.G7)),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isBodenMatePuzzle.FEN(), isBodenMatePuzzle.moveSequence());
        assertTrue(isBodenMate(sequence, true));
    }

    @Test
    public void shouldAssertTruOnComplexTwoBishopMate() {
        String fen = "8/5K1k/8/8/6BB/8/8/8 w - - 0 1";
        List<String> movesStringList = List.of("h4g5", "h7h8", "g5c1", "h8h7", "g4f5", "h7h8", "c1b2");
        Puzzle isBodenMatePuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isBodenMatePuzzle.FEN(), isBodenMatePuzzle.moveSequence());
        assertTrue(isBodenMate(sequence, true));
    }

    @Test
    public void shouldAssertFalseOnTwoBishopsMatePuzzleWhenCheckingForBodenMate() {
        String fen = "7k/5K2/6BB/8/8/8/8/8 w - - 0 1";
        Puzzle isBodenMatePuzzle = new Puzzle(
                fen,
                List.of(new Move(Square.H6, Square.G7)),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isBodenMatePuzzle.FEN(), isBodenMatePuzzle.moveSequence());
        assertFalse(isBodenMate(sequence, false));
    }

    @Test
    public void shouldDetectDoveTailMatePuzzle(){
        String fen = "8/8/3r4/3kr3/8/2Q5/8/K1R5 w - - 0 1";
        Puzzle isDoveTailMatePuzzle = new Puzzle(
                fen,
                List.of(new Move(Square.C3, Square.C4)),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isDoveTailMatePuzzle.FEN(), isDoveTailMatePuzzle.moveSequence());
        assertTrue(isDoveTailMate(sequence));
    }

    @Test
    public void shouldDetectComplexDoveTailMatePuzzle(){
        String fen = "4r3/3r1r2/2r2kr1/R7/8/1Q6/8/K3R3 w - - 0 1";
        List<String> movesStringList = List.of("b3b2", "c6c3", "b2c3", "d7d4", "c3d4", "e8e5", "d4e5");
        Puzzle isDoveTailMatePuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                List.of(),
                800
        );
        PuzzleSequence sequence = createSequence(isDoveTailMatePuzzle.FEN(), isDoveTailMatePuzzle.moveSequence());
        assertTrue(isDoveTailMate(sequence));
    }
}