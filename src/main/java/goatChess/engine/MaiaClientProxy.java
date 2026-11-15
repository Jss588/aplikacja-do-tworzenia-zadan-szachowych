package goatChess.engine;

import goatChess.data.MoveInfo;

import java.io.IOException;

public class MaiaClientProxy implements MaiaInterface{
    private MaiaClient maiaClient;
    private final int elo;

    public MaiaClientProxy(int elo){
        this.elo=elo;
    }

    private void initialization(){
        if(maiaClient == null){
            maiaClient = new MaiaClient(elo);
        }
    }
    @Override
    public void startEngine(int elo) {
        initialization();
        maiaClient.startEngine(elo);
    }

    @Override
    public MoveInfo getTopMove(String fen) throws IOException {
        initialization();
        return maiaClient.getTopMove(fen);
    }

    @Override
    public MoveInfo createMoveInfoFromUci(String moveStr, int score) {
        initialization();
        return maiaClient.createMoveInfoFromUci(moveStr, score);
    }

    @Override
    public void sendCommand(String command) throws IOException {
        initialization();
        maiaClient.sendCommand(command);
    }

    @Override
    public void stopEngine() {
        initialization();
        maiaClient.stopEngine();
    }
}
