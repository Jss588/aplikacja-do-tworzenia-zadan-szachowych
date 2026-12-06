package goatChess.engine;

import goatChess.data.MoveInfo;

import java.io.IOException;

/**
 * Definiuje operacje komunikacji z silnikiem Maia działającym przez protokół UCI.
 */
public interface MaiaInterface {
    /**
     * Uruchamia i konfiguruje silnik dla podanego poziomu Elo.
     *
     * @param elo poziom Elo używany przez silnik
     */
    void startEngine(int elo);

    /**
     * Pobiera najlepszy ruch silnika dla pozycji zapisanej w formacie FEN.
     *
     * @param fen pozycja szachowa w formacie FEN
     * @return najlepszy ruch wraz z jego oceną
     * @throws IOException gdy komunikacja z silnikiem zakończy się błędem
     */
    MoveInfo getTopMove(String fen) throws IOException;

    /**
     * Zamienia ruch zapisany w notacji UCI na obiekt używany przez aplikację.
     *
     * @param moveStr ruch w notacji UCI
     * @param score ocena ruchu
     * @return obiekt opisujący ruch i jego ocenę
     */
    MoveInfo createMoveInfoFromUci(String moveStr, String fen, int score);;

    /**
     * Wysyła polecenie tekstowe do silnika.
     *
     * @param command polecenie zgodne z protokołem UCI
     * @throws IOException gdy zapis do procesu silnika zakończy się błędem
     */
    void sendCommand(String command) throws IOException;

    /**
     * Kończy pracę silnika i zamyka zasoby komunikacji.
     */
    void stopEngine();
}
