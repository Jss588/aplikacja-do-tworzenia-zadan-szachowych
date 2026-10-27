package goatChess.engine;

import goatChess.data.MoveInfo;

import java.io.IOException;

public interface MaiaInterface {
    void startEngine(int elo);
    MoveInfo getTopMove(String fen) throws IOException;
    MoveInfo createMoveInfoFromUci(String moveStr, int score);
    void sendCommand(String command) throws IOException;
    void stopEngine();
}
