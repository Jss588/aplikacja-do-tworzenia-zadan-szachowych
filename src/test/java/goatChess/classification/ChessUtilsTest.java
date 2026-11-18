package goatChess.classification;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.Square;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChessUtilsTest {

    @Test
    void flipHorizontalBoardTest() {
        Board board = new Board();
        board.loadFromFen("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 0");
        Board flippedBoard = ChessUtils.flipHorizontalBoard(board);
        assertEquals("rnbkqbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBKQBNR w KQkq - 0 0", flippedBoard.getFen());

        board.loadFromFen("1kr5/npp5/p7/8/8/2N5/1PP5/1KR5 w - - 0 0");
        flippedBoard = ChessUtils.flipHorizontalBoard(board);
        assertEquals("5rk1/5ppn/7p/8/8/5N2/5PP1/5RK1 w - - 0 0", flippedBoard.getFen());
    }

    @Test
    void opponentSquareAttacksTest() {
        Board board = new Board();
        board.loadFromFen("6k1/8/8/3n1n2/4Q3/3N1N2/8/K7 w - - 0 1");
        Square square = Square.E4;
        List<Square> attackedSquares = ChessUtils.squareAttacks(board, square);
        assertTrue(attackedSquares.contains(Square.D5));
        assertTrue(attackedSquares.contains(Square.F5));
        assertTrue(attackedSquares.contains(Square.D3));
        assertTrue(attackedSquares.contains(Square.F3));

        List<Square> opponentAttackedSquares = ChessUtils.opponentPiecesSquareAttacks(board, square);
        assertTrue(opponentAttackedSquares.contains(Square.D5));
        assertTrue(opponentAttackedSquares.contains(Square.F5));
        assertFalse(opponentAttackedSquares.contains(Square.D3));
        assertFalse(opponentAttackedSquares.contains(Square.F3));
    }

    @Test
    void testGetSideFromFen() {
        String fenWhite = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
        String fenBlack = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR b KQkq - 0 1";

        assertEquals(Side.WHITE, ChessUtils.getSideFromFen(fenWhite));
        assertEquals(Side.BLACK, ChessUtils.getSideFromFen(fenBlack));
    }
}