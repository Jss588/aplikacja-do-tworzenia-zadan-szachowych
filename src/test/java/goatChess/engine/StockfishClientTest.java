package goatChess.engine;

import com.github.bhlangonijr.chesslib.Board;
import goatChess.data.MoveInfoAndResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StockfishClientTest {
    @Test
    void shouldProperlyProcessPawnPromotion() {
        StockfishClient stockfishClient = new StockfishClient();
        stockfishClient.startEngine();

        String fen = "8/P2k4/8/8/8/8/4K3/1r6 w - - 0 1";
        String expectedFenAfterMove = "Q7/3k4/8/8/8/8/4K3/1r6 b - - 0 1";

        MoveInfoAndResponse moveInfoAndResponse = stockfishClient.getTwoBestMovesWithResponses(fen, 10)[0];

        Board board = new Board();
        board.loadFromFen(fen);

        board.doMove(moveInfoAndResponse.move());

        String actualFenAfterMove = board.getFen();

        assertEquals(expectedFenAfterMove, actualFenAfterMove);
    }
}