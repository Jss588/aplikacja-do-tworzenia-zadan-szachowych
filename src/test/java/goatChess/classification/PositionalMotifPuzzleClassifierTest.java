package goatChess.classification;
import goatChess.data.Puzzle;
import goatChess.data.PuzzleSequence;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static goatChess.classification.ChessUtils.*;
import static goatChess.classification.PositionalMotifPuzzleClassifier.*;
import static org.junit.jupiter.api.Assertions.*;

class PositionalMotifPuzzleClassifierTest {

    @Test
    public void shouldDetectKingAttractionPuzzle() {
        String fen = "r3k2r/pp3pp1/2ppq3/3Np3/3bP3/P2P1QP1/1PP3PN/2R2R1K b kq - 0 22";
        List<String> movesStringList = List.of("h8h2", "h1h2", "e6h6", "f3h5", "h6h5");

        Puzzle attractionPuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                new ArrayList<>(),
                1200
        );

        PuzzleSequence sequence = createSequence(attractionPuzzle.FEN(), attractionPuzzle.moveSequence());
        boolean isAttraction = isAttractionPuzzle(sequence);

        assertTrue(isAttraction);
    }

    @Test
    public void shouldDetectPieceAttractionPuzzle() {
        String fen = "1K3R2/P1PP2QP/1P6/4n3/3pP3/8/ppp4p/1k3q2 b - - 0 1";
        List<String> movesStringList = List.of("f1f8", "g7f8", "e5d7", "b8a8", "d7f8");

        Puzzle attractionPuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                new ArrayList<>(),
                800
        );

        PuzzleSequence sequence = createSequence(attractionPuzzle.FEN(), attractionPuzzle.moveSequence());
        boolean isAttraction = isAttractionPuzzle(sequence);

        assertTrue(isAttraction);
    }

    @Test
    public void shouldDetectDeflectionPuzzle() {
        String fen = "r1q3k1/3nbppp/pp2p3/4B3/8/2N2Q2/PPPR1PPP/6K1 w - - 1 19";
        List<String> movesStringList = List.of("d2d7", "c8d7", "f3a8", "d7d8", "a8d8");

        Puzzle deflectionPuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                new ArrayList<>(),
                800
        );

        PuzzleSequence sequence = createSequence(deflectionPuzzle.FEN(), deflectionPuzzle.moveSequence());
        boolean isAttraction = isDeflectionPuzzle(sequence);

        assertTrue(isAttraction);
    }

    @Test
    public void shouldDetectQuietMovePuzzle() {
        String fen = "6k1/4p1bp/6p1/1p1pP3/qPpPp3/2P1P3/Q2B1KPP/8 w - - 3 24";
        List<String> movesStringList = List.of("a2a4", "b5a4", "b4b5", "g8f7", "b5b6");

        Puzzle quietMovePuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                new ArrayList<>(),
                800
        );

        PuzzleSequence sequence = createSequence(quietMovePuzzle.FEN(), quietMovePuzzle.moveSequence());
        assertTrue(isQuietMovePuzzle(sequence));
    }

    @Test
    public void shouldDetectQuietMovePuzzle2() {
        String fen = "5r1k/B1p3pp/2Qb1p2/3Pq3/P6P/8/2P2K2/3R1R2 b - - 2 36";
        List<String> movesStringList = List.of("f8e8", "c6e8", "e5e8");

        Puzzle quietMovePuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                new ArrayList<>(),
                800
        );

        PuzzleSequence sequence = createSequence(quietMovePuzzle.FEN(), quietMovePuzzle.moveSequence());
        assertTrue(isQuietMovePuzzle(sequence));
    }

    @Test
    public void shouldDetectDefensiveMovePuzzle() {
        String fen = "8/8/1p6/k7/P7/1KR4r/8/8 b - - 27 64";
        List<String> movesStringList = List.of("h3c3", "b3c3", "a5a4", "c3b2", "a4b4");

        Puzzle defensiveMovePuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                new ArrayList<>(),
                800
        );

        PuzzleSequence sequence = createSequence(defensiveMovePuzzle.FEN(), defensiveMovePuzzle.moveSequence());
        assertTrue(isDefensiveMovePuzzle(sequence));
    }

    @Test
    public void shouldDetectDefensiveMovePuzzle2() {
        String fen = "8/7R/5p2/p7/7P/2p5/3k2N1/1K6 b - - 0 48";
        List<String> movesStringList = List.of("c3c2", "b1a2", "c2c1q", "h7d7", "d2e2");

        Puzzle defensiveMovePuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                new ArrayList<>(),
                800
        );

        PuzzleSequence sequence = createSequence(defensiveMovePuzzle.FEN(), defensiveMovePuzzle.moveSequence());
        assertTrue(isDefensiveMovePuzzle(sequence));
    }

    @Test
    public void shouldDetectCheckEscapePuzzle() {
        String fen = "2r4k/8/8/2bb4/n6n/8/8/1K6 b - - 0 1";
        List<String> movesStringList = List.of("c8b8", "b1c1", "c5a1", "c1d1", "a4b2", "d1e1", "h4g1", "e1f1");

        Puzzle checkEscapeMovePuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                new ArrayList<>(),
                800
        );

        PuzzleSequence sequence = createSequence(checkEscapeMovePuzzle.FEN(), checkEscapeMovePuzzle.moveSequence());
        assertTrue(isCheckEscapePuzzle(sequence));
    }

    @Test
    public void shouldDetectAdvancedPawnPuzzle() {
        String fen = "1rb3k1/q4rP1/4p2p/3p3p/3P1P2/2P5/2QK3P/3R2R1 w - - 1 30";
        List<String> movesStringList = List.of("c2h7", "g8h7", "g7g8q");

        Puzzle advancedPawnPuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                new ArrayList<>(),
                800
        );

        PuzzleSequence sequence = createSequence(advancedPawnPuzzle.FEN(), advancedPawnPuzzle.moveSequence());
        assertTrue(isAdvancedPawnPuzzle(sequence));
    }

    @Test
    public void shouldDetectAdvancedPawnPuzzle2() {
        String fen = "8/5R2/P7/2p2r2/2Pp2k1/3K4/5p2/8 w - - 2 55";
        List<String> movesStringList = List.of("f7f5", "g4f5", "d3e2", "f2f1q", "e2f1");

        Puzzle checkEscapeMovePuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                new ArrayList<>(),
                800
        );

        PuzzleSequence sequence = createSequence(checkEscapeMovePuzzle.FEN(), checkEscapeMovePuzzle.moveSequence());
        assertTrue(isAdvancedPawnPuzzle(sequence));
    }

    @Test
    public void shouldDetectPinPuzzle() {
        String fen = "2kr3r/p4p2/1p2p2p/1N1p2p1/3Q4/1P1P4/2q2PPP/5RK1 w - - 0 21";
        List<String> movesStringList = List.of("d4a1", "a7a5", "f1c1");

        Puzzle pinPuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                new ArrayList<>(),
                800
        );

        PuzzleSequence sequence = createSequence(pinPuzzle.FEN(), pinPuzzle.moveSequence());
        assertTrue(isPinPreventsEscape(sequence));
    }

    @Test
    public void shouldDetectSkewerPuzzle() {
        String fen = "8/7R/8/5p2/4bk1P/8/2r5/5KR1 b - - 8 51";
        List<String> movesStringList = List.of("f4f3", "f1e1", "c2c1", "e1d2", "c1g1");

        Puzzle skewerPuzzle = new Puzzle(
                fen,
                getListOfMovesFromListOfStrings(movesStringList, fen),
                new ArrayList<>(),
                800
        );

        PuzzleSequence sequence = createSequence(skewerPuzzle.FEN(), skewerPuzzle.moveSequence());
        assertTrue(isSkewerPuzzle(sequence));
    }
}