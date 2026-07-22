package goatChess.classification;

import com.github.bhlangonijr.chesslib.Board;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChessUtilsTest {

    @Test
    void flipHorizontalBoard() {
        Board board = new Board();
        board.loadFromFen("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 0");
        Board flippedBoard = ChessUtils.flipHorizontalBoard(board);
        assertEquals("rnbkqbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBKQBNR w KQkq - 0 0", flippedBoard.getFen());

        board.loadFromFen("1kr5/npp5/p7/8/8/2N5/1PP5/1KR5 w - - 0 0");
        flippedBoard = ChessUtils.flipHorizontalBoard(board);
        assertEquals("5rk1/5ppn/7p/8/8/5N2/5PP1/5RK1 w - - 0 0", flippedBoard.getFen());
    }
}