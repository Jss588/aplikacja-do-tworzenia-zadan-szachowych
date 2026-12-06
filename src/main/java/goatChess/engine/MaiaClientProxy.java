package goatChess.engine;

import goatChess.benchmark.MetricsContext;
import goatChess.data.MoveInfo;

import java.io.IOException;

/**
 * Opóźniony proxy klienta Maia, tworzący właściwy klient dopiero przy pierwszym użyciu.
 */
public class MaiaClientProxy implements MaiaInterface{
    private MaiaClient maiaClient;
    private final int elo;

    /**
     * Tworzy proxy dla określonego poziomu Elo.
     *
     * @param elo poziom Elo przekazywany do właściwego klienta Maia
     */
    public MaiaClientProxy(int elo){
        this.elo=elo;
    }

    /**
     * Tworzy właściwego klienta Maia, jeśli nie został jeszcze utworzony.
     */
    private void initialization(){
        if(maiaClient == null){
            MetricsContext.current().markMaiaColdStart();
            maiaClient = new MaiaClient(elo);
        }
    }
    /**
     * Uruchamia klienta Maia z podanym poziomem Elo.
     *
     * @param elo poziom Elo silnika
     */
    @Override
    public void startEngine(int elo) {
        initialization();
        maiaClient.startEngine(elo);
    }

    /**
     * Pobiera najlepszy ruch dla pozycji FEN.
     *
     * @param fen pozycja szachowa w formacie FEN
     * @return najlepszy ruch i jego ocena
     * @throws IOException gdy komunikacja z silnikiem się nie powiedzie
     */
    @Override
    public MoveInfo getTopMove(String fen) throws IOException {
        initialization();
        return maiaClient.getTopMove(fen);
    }

    /**
     * Tworzy opis ruchu na podstawie notacji UCI.
     *
     * @param moveStr ruch w notacji UCI
     * @param score ocena ruchu
     * @return obiekt opisujący ruch
     */
    @Override
    public MoveInfo createMoveInfoFromUci(String moveStr,String fen, int score) {
        initialization();
        return maiaClient.createMoveInfoFromUci(moveStr, fen, score);
    }

    /**
     * Wysyła polecenie UCI do silnika Maia.
     *
     * @param command polecenie tekstowe
     * @throws IOException gdy zapis polecenia się nie powiedzie
     */
    @Override
    public void sendCommand(String command) throws IOException {
        initialization();
        maiaClient.sendCommand(command);
    }

    /**
     * Zatrzymuje silnik Maia.
     */
    @Override
    public void stopEngine() {
        initialization();
        maiaClient.stopEngine();
    }
}
