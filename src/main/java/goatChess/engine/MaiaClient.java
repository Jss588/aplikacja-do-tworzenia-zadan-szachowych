package goatChess.engine;

import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.MoveInfo;

import lombok.Getter;
import lombok.Setter;

import java.io.*;
import java.nio.charset.StandardCharsets;

@Getter
@Setter

/**
 * Klient uruchamiający silnik Maia3 i komunikujący się z nim przez UCI.
 */
public class MaiaClient implements MaiaInterface{
    private Process engineProcess;
    private BufferedReader reader;
    private BufferedWriter writer;

    private String pythonPath = System.getenv("PYTHON_PATH");

    public final static Integer MIN_MAIA_ELO = 600;
    public final static Integer MAX_MAIA_ELO = 2600;
    public final static Integer COMPUTER_PUZZLE_ELO = 2700; // Elo for puzzles that are not solvable by Maia
    public final static Integer ELO_STEP = 100;
    public final static Integer NUM_MAIA_ENGINES = (MAX_MAIA_ELO - MIN_MAIA_ELO) / ELO_STEP + 1; //21 maia engines

    /**
     * Uruchamia silnik Maia z wybranym poziomem Elo.
     *
     * @param elo poziom Elo silnika
     */
    public MaiaClient(int elo){
        startEngine(elo);
    }

    /**
     * Uruchamia proces Maia3 i czeka na odpowiedź {@code readyok}.
     *
     * @param elo poziom Elo używany przez silnik
     */
    public void startEngine(int elo) {
        try {
            ProcessBuilder pb = new ProcessBuilder(pythonPath, "-m", "maia3.uci", "--model", "maia3-5m");
            pb.redirectErrorStream(true);

            // proces Pythona ma pisać w UTF-8 niezależnie od strony kodowej konsoli Windows
            pb.environment().put("PYTHONUTF8", "1");
            pb.environment().put("PYTHONIOENCODING", "utf-8");

            engineProcess = pb.start();
            reader = new BufferedReader(new InputStreamReader(engineProcess.getInputStream(), StandardCharsets.UTF_8));
            writer = new BufferedWriter(new OutputStreamWriter(engineProcess.getOutputStream(), StandardCharsets.UTF_8));

            sendCommand("uci");
            sendCommand("setoption name Elo value " + elo);
            sendCommand("setoption name Temperature value 0");
            sendCommand("setoption name MultiPV value 1");
            sendCommand("isready");

            String line;
            boolean isReady = false;

            while ((line = reader.readLine()) != null) {
                System.out.println("[Maia-" + elo + " STARTUP]: " + line);

                if (line.equals("readyok")) {
                    isReady = true;
                    break;
                }
            }

            if (!isReady) {
                throw new IOException("Maia engine did not respond with 'readyok' during startup.");
            }
        }
        catch (IOException | RuntimeException e){
            System.out.println("Error starting Maia engine (PYTHON_PATH=" + pythonPath + "): " + e.getMessage());
            reader = null;
        }
    }

    /**
     * @return {@code true}, jeśli proces Maia wystartował i odpowiedział {@code readyok}
     */
    public boolean isRunning() {
        return reader != null && engineProcess != null && engineProcess.isAlive();
    }



    /**
     * Prosi silnik o najlepszy ruch dla pozycji FEN.
     *
     * @param fen pozycja szachowa w formacie FEN
     * @return najlepszy znaleziony ruch albo {@code null}, jeśli silnik nie zwrócił ruchu
     * @throws IOException gdy odczyt lub zapis komunikacji z silnikiem się nie powiedzie
     */
    public MoveInfo getTopMove(String fen) throws IOException {
        if (reader == null) {
            throw new IOException("Silnik Maia nie został uruchomiony (sprawdź zmienną PYTHON_PATH)");
        }
        while (reader.ready()) {
            reader.readLine();
        }

        sendCommand("ucinewgame");
        sendCommand("position fen " + fen);
        sendCommand("go nodes 1");

        MoveInfo bestMoveInfo = null;
        String line;
        while ((line = reader.readLine()) != null) {
//            System.out.println("ENGINE: " + line);
//            if (line.contains("info") && line.contains(" pv ")) {
//                bestMoveInfo = parseLine(line);
//            }

            if (line.startsWith("bestmove")) {
                String[] parts = line.split(" ");
                if (parts.length > 1) {
                    bestMoveInfo = createMoveInfoFromUci(parts[1], 0);
                }
                break;
            }
        }
        return bestMoveInfo;
    }


//    private MoveInfo parseLine(String line) {
//        try {
//            int pvIndex = line.lastIndexOf(" pv ");
//            if (pvIndex == -1) return null;
//
//            String movesPart = line.substring(pvIndex + 4).trim();
//            String moveStr = movesPart.split(" ")[0];
//
//            int scoreValue = 0;
//
//            if (line.contains("score cp ")) {
//                int scoreIndex = line.indexOf("score cp ") + 9;
//                scoreValue = Integer.parseInt(line.substring(scoreIndex).split(" ")[0]);
//            }
//            return createMoveInfoFromUci(moveStr, scoreValue);
//        } catch (Exception e) {
//            return null;
//        }
//    }

    /**
     * Tworzy obiekt ruchu na podstawie czteroznakowej notacji UCI.
     *
     * @param moveStr ruch w notacji UCI, np. {@code e2e4}
     * @param score ocena ruchu
     * @return obiekt zawierający ruch i ocenę
     */
    public MoveInfo createMoveInfoFromUci(String moveStr, int score) {
        Square from = Square.fromValue(moveStr.substring(0, 2).toUpperCase());
        Square to = Square.fromValue(moveStr.substring(2, 4).toUpperCase());
        Move move = new Move(from, to);
        return new MoveInfo(move, score);
    }

    /**
     * Wysyła pojedyncze polecenie do procesu silnika.
     *
     * @param command polecenie zgodne z protokołem UCI
     * @throws IOException gdy zapis do procesu się nie powiedzie
     */
    public void sendCommand(String command) throws IOException {
        if (writer != null) {
            writer.write(command);
            writer.newLine();
            writer.flush();
        }
    }

    /**
     * Zatrzymuje silnik Maia i zamyka strumienie wejścia oraz wyjścia.
     */
    public void stopEngine() {
        try {
            if (writer != null) {
                sendCommand("quit");
                writer.close();
            }
            if (reader != null) {
                reader.close();
            }
            if (engineProcess != null) {
                engineProcess.destroy();
            }
        } catch (IOException e) {
            System.err.println("Error while stopping Maia engine: " + e.getMessage());
        }
    }
}