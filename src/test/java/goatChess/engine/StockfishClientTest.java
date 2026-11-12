package goatChess.engine;

import com.github.bhlangonijr.chesslib.Board;
import goatChess.data.MoveInfo;
import goatChess.data.MoveInfoAndResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StockfishClientTest {
    private StockfishClient stockfishClient;
    private Board board;

    @BeforeEach
    void setUp() {
        this.stockfishClient = new StockfishClient();
        stockfishClient.startEngine();

        this.board = new Board();
    }

    @Test
    void shouldProperlyProcessPawnPromotion() {
        String fen = "8/P2k4/8/8/8/8/4K3/1r6 w - - 0 1";
        String expectedFenAfterMove = "Q7/3k4/8/8/8/8/4K3/1r6 b - - 0 1";

        MoveInfoAndResponse moveInfoAndResponse = stockfishClient.getTwoBestMovesWithResponses(fen, 10)[0];

        board.loadFromFen(fen);
        board.doMove(moveInfoAndResponse.move());

        String actualFenAfterMove = board.getFen();

        assertEquals(expectedFenAfterMove, actualFenAfterMove);
    }

    @Test
    void shouldProperlyProcessPawnPromotion2() {
        String fen = "8/P2k4/8/8/8/8/4K3/1r6 w - - 0 1";
        String expectedFenAfterMove = "Q7/3k4/8/8/8/8/4K3/1r6 b - - 0 1";

        MoveInfo moveInfo = stockfishClient.getBestMoves(fen, 10, 1)[0];

        board.loadFromFen(fen);
        board.doMove(moveInfo.move());

        String actualFenAfterMove = board.getFen();

        assertEquals(expectedFenAfterMove, actualFenAfterMove);
    }
}