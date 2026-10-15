package goatChess.classification;

import com.github.bhlangonijr.chesslib.Board;
import goatChess.data.Puzzle;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static goatChess.classification.ChessUtils.getListOfMovesFromListOfStrings;
import static goatChess.classification.PositionalMotifPuzzleClassifier.isAttractionPuzzle;
import static goatChess.classification.PositionalMotifPuzzleClassifier.isDeflectionPuzzle;
import static org.junit.jupiter.api.Assertions.*;

class PositionalMotifPuzzleClassifierTest {

    @Test
    public void shouldDetectKingAttractionPuzzle() {
        List<String> movesStringList = List.of("h8h2", "h1h2", "e6h6", "f3h5", "h6h5");

        Puzzle attractionPuzzle = new Puzzle(
                "r3k2r/pp3pp1/2ppq3/3Np3/3bP3/P2P1QP1/1PP3PN/2R2R1K b kq - 0 22",
                getListOfMovesFromListOfStrings(movesStringList),
                new ArrayList<>(),
                1200
        );

        Board board = new Board();
        board.loadFromFen(attractionPuzzle.FEN());

        boolean isAttraction = isAttractionPuzzle(board, attractionPuzzle.moveSequence());

        assertTrue(isAttraction);
    }

    @Test
    public void shouldDetectPieceAttractionPuzzle() {
        List<String> movesStringList = List.of("f1f8", "g7f8", "e5d7", "b8a8", "d7f8");

        Puzzle attractionPuzzle = new Puzzle(
                "1K3R2/P1PP2QP/1P6/4n3/3pP3/8/ppp4p/1k3q2 b - - 0 1",
                getListOfMovesFromListOfStrings(movesStringList),
                new ArrayList<>(),
                800
        );

        Board board = new Board();
        board.loadFromFen(attractionPuzzle.FEN());

        boolean isAttraction = isAttractionPuzzle(board, attractionPuzzle.moveSequence());

        assertTrue(isAttraction);
    }

    @Test
    public void shouldDetectDeflectionPuzzle() {
        List<String> movesStringList = List.of("d2d7", "c8d7", "f3a8", "d7d8", "a8d8");

        Puzzle deflectionPuzzle = new Puzzle(
                "r1q3k1/3nbppp/pp2p3/4B3/8/2N2Q2/PPPR1PPP/6K1 w - - 1 19",
                getListOfMovesFromListOfStrings(movesStringList),
                new ArrayList<>(),
                800
        );

        Board board = new Board();
        board.loadFromFen(deflectionPuzzle.FEN());

        boolean isAttraction = isDeflectionPuzzle(board, deflectionPuzzle.moveSequence());

        assertTrue(isAttraction);
    }

    @Test
    public void shouldDetectQuietMovePuzzle() {
        List<String> movesStringList = List.of("a2a4", "b5a4", "b4b5", "g8f7", "b5b6");

        Puzzle quietMovePuzzle = new Puzzle(
                "6k1/4p1bp/6p1/1p1pP3/qPpPp3/2P1P3/Q2B1KPP/8 w - - 3 24",
                getListOfMovesFromListOfStrings(movesStringList),
                new ArrayList<>(),
                800
        );

        Board board = new Board();
        board.loadFromFen(quietMovePuzzle.FEN());

        assertTrue(PositionalMotifPuzzleClassifier.isQuietMovePuzzle(board, quietMovePuzzle.moveSequence()));
    }

    @Test
    public void shouldDetectQuietMovePuzzle2() {
        List<String> movesStringList = List.of("f8e8", "c6e8", "e5e8");

        Puzzle quietMovePuzzle = new Puzzle(
                "5r1k/B1p3pp/2Qb1p2/3Pq3/P6P/8/2P2K2/3R1R2 b - - 2 36",
                getListOfMovesFromListOfStrings(movesStringList),
                new ArrayList<>(),
                800
        );

        Board board = new Board();
        board.loadFromFen(quietMovePuzzle.FEN());

        assertTrue(PositionalMotifPuzzleClassifier.isQuietMovePuzzle(board, quietMovePuzzle.moveSequence()));
    }

    @Test
    public void shouldDetectDefensiveMovePuzzle() {
        List<String> movesStringList = List.of("h3c3", "b3c3", "a5a4", "c3b2", "a4b4");

        Puzzle defensiveMovePuzzle = new Puzzle(
                "8/8/1p6/k7/P7/1KR4r/8/8 b - - 27 64",
                getListOfMovesFromListOfStrings(movesStringList),
                new ArrayList<>(),
                800
        );

        Board board = new Board();
        board.loadFromFen(defensiveMovePuzzle.FEN());

        assertTrue(PositionalMotifPuzzleClassifier.isDefensiveMovePuzzle(board, defensiveMovePuzzle.moveSequence()));
    }

    @Test
    public void shouldDetectDefensiveMovePuzzle2() {
        List<String> movesStringList = List.of("c3c2", "b1a2", "c2c1q", "h7d7", "d2e2");

        Puzzle defensiveMovePuzzle = new Puzzle(
                "8/7R/5p2/p7/7P/2p5/3k2N1/1K6 b - - 0 48",
                getListOfMovesFromListOfStrings(movesStringList),
                new ArrayList<>(),
                800
        );

        Board board = new Board();
        board.loadFromFen(defensiveMovePuzzle.FEN());

        assertTrue(PositionalMotifPuzzleClassifier.isDefensiveMovePuzzle(board, defensiveMovePuzzle.moveSequence()));
    }

    @Test
    public void shouldDetectCheckEscapePuzzle() {
        List<String> movesStringList = List.of("f8e8", "f7e7", "e8d8");

        Puzzle checkEscapeMovePuzzle = new Puzzle(
                "5k2/5R2/3b3N/3B2B1/8/8/8/7K b - - 1 1",
                getListOfMovesFromListOfStrings(movesStringList),
                new ArrayList<>(),
                800
        );

        Board board = new Board();
        board.loadFromFen(checkEscapeMovePuzzle.FEN());

        assertTrue(PositionalMotifPuzzleClassifier.isCheckEscapePuzzle(board, checkEscapeMovePuzzle.moveSequence()));
    }
}