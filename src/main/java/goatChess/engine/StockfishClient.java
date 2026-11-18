package goatChess.engine;

import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.classification.ChessUtils;
import goatChess.data.MoveInfo;
import goatChess.data.MoveInfoAndResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.*;

@Getter
@Setter

/**
 * Klient uruchamiający silnik Stockfish i obsługujący jego komunikację przez UCI.
 */
public class StockfishClient {
    public static final int STOCKFISH_ARROW_LIMIT = 5;
    private Process engineProcess;
    private BufferedReader reader;
    private BufferedWriter writer;
    private String enginePath = System.getenv("STOCKFISH_PATH");

    /**
     * Uruchamia Stockfish korzystając ze ścieżki zapisanej w zmiennej środowiskowej.
     */
    public void startEngine() {
        startEngine(enginePath);
    }

    /**
     * Uruchamia Stockfish z podanej ścieżki i czeka na gotowość silnika.
     *
     * @param path ścieżka do pliku wykonywalnego Stockfish
     */
    public void startEngine(String path) {
        try {
            if (engineProcess != null && engineProcess.isAlive()) {
                engineProcess.destroyForcibly();
            }

            ProcessBuilder pb = new ProcessBuilder(path);
            try {
                engineProcess = pb.start();
            } catch (NullPointerException e) {
                System.out.println("Set the STOCKFISH_PATH environment variable to the path of the Stockfish executable.");
            } catch (IOException e) {
                System.out.println("Error starting Stockfish engine: " + e.getMessage());
            }

            reader = new BufferedReader(new InputStreamReader(engineProcess.getInputStream()));
            writer = new BufferedWriter(new OutputStreamWriter(engineProcess.getOutputStream()));

            sendCommand("uci");
            sendCommand("isready");

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.equals("readyok")) {
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Błąd startu silnika Stockfish: " + e.getMessage());
        }
    }

    /**
     * Przerywa aktualnie wykonywane wyszukiwanie ruchu.
     */
    public void stopSearch() {
        try {
            if (writer != null) {
                writer.write("stop");
                writer.newLine();
                writer.flush();
            }
        } catch (IOException ignored) {}
    }


    /**
     * Pobiera najlepsze ruchy dla pozycji, korzystając z analizy MultiPV.
     *
     * @param fen pozycja szachowa w formacie FEN
     * @param depth maksymalna głębokość analizy
     * @param numberOfMoves liczba wariantów żądanych od silnika
     * @return tablica opisów ruchów, ograniczona do {@link #STOCKFISH_ARROW_LIMIT}
     */
    public synchronized MoveInfo[] getBestMoves(String fen, int depth, int numberOfMoves) {
        try {
            sendCommand("ucinewgame");
            sendCommand("setoption name MultiPV value " + numberOfMoves);
            sendCommand("position fen " + fen);
            sendCommand("go depth " + depth);

            MoveInfo[] moves = new MoveInfo[STOCKFISH_ARROW_LIMIT];
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("multipv")) {
                    MoveInfo move = parseLine(line, fen);
                    if (move != null) {
                        int mpv = Integer.parseInt(line.split("multipv ")[1].split(" ")[0]);
                        if (mpv >= 1 && mpv <= STOCKFISH_ARROW_LIMIT) moves[mpv - 1] = move;
                    }
                }
                if (line.startsWith("bestmove")) break;
            }
            return moves;
        }
        catch (IOException e){
            System.out.println("Error communicating with Stockfish engine: " + e.getMessage());
            return null;
        }
    }

    /**
     * Pobiera dwa najlepsze ruchy oraz pierwsze odpowiedzi przeciwnika.
     *
     * @param fen pozycja szachowa w formacie FEN
     * @param depth maksymalna głębokość analizy
     * @return dwa analizowane warianty lub {@code null} w przypadku błędu komunikacji
     */
    public synchronized MoveInfoAndResponse[] getTwoBestMovesWithResponses(String fen, int depth) {
        try {
            sendCommand("ucinewgame");
            sendCommand("setoption name MultiPV value 2");
            sendCommand("position fen " + fen);
            sendCommand("go depth " + depth);

            MoveInfoAndResponse[] results = new MoveInfoAndResponse[2];
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.contains("multipv") && line.contains(" pv ")) {
                    int mpv = Integer.parseInt(line.split("multipv ")[1].split(" ")[0]);

                    if (mpv >= 1 && mpv <= 2) {
                        Integer score = null;
                        if (line.contains(" cp ")) {
                            score = Integer.parseInt(line.split(" cp ")[1].split(" ")[0]);
                        } else if (line.contains(" mate ")) {
                            int mateVal = Integer.parseInt(line.split(" mate ")[1].split(" ")[0]);
                            score = (mateVal > 0) ? (Integer.MAX_VALUE - mateVal) : (Integer.MIN_VALUE + mateVal);
                        }

                        String pvPart = line.split(" pv ")[1];
                        String[] moves = pvPart.split(" ");

                        Side sideToMove = ChessUtils.getSideFromFen(fen);

                        Move move = new Move(moves[0], sideToMove);
                        Move response = (moves.length > 1) ? new Move(moves[1], sideToMove.flip()) : null;

                        results[mpv - 1] = new MoveInfoAndResponse(move, score, response, null);
                    }
                }
                if (line.startsWith("bestmove")) break;
            }
            return results;
        } catch (IOException e) {
            System.out.println("Error communicating with Stockfish engine: " + e.getMessage());
            return null;
        }
    }

    @SuppressWarnings("unused")
    /**
     * Odczytuje przewagę pozycji w centypionach albo koduje wynik mata jako skrajną
     * wartość typu {@code int}.
     *
     * @param fen pozycja szachowa w formacie FEN
     * @param depth maksymalna głębokość analizy
     * @return bezwzględna wartość oceny lub {@code null} po błędzie komunikacji
     */
    public Integer getCentipawnAdvantage(String fen, int depth) {
        try {
            sendCommand("ucinewgame");
            sendCommand("position fen " + fen);
            sendCommand("go depth " + depth);

            Integer evaluation = null;
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains(" score cp ")) {
                    String score = line.split(" score cp ", 2)[1].split(" ", 2)[0];
                    try {
                        evaluation = Integer.parseInt(score);
                    } catch (NumberFormatException ignored) {
                    }
                } else if (line.contains(" score mate ")) {
                    String mate = line.split(" score mate ", 2)[1].split(" ", 2)[0];
                    try {
                        int mateIn = Integer.parseInt(mate);
                        evaluation = mateIn > 0 ? Integer.MAX_VALUE : Integer.MIN_VALUE;
                    } catch (NumberFormatException ignored) {
                    }
                }
                if (line.startsWith("bestmove")) break;
            }
            assert evaluation != null : "Evaluation should not be null at this point.";
            return Math.abs(evaluation);
        } catch (IOException e) {
            System.out.println("Error communicating with Stockfish engine: " + e.getMessage());
            return null;
        }
    }

    /**
     * Parsuje linię informacyjną UCI i tworzy opis pierwszego ruchu wariantu głównego.
     *
     * @param line linia odpowiedzi silnika
     * @param fen pozycja, z której rozpoczyna się analizowany wariant
     * @return opis ruchu albo {@code null}, jeśli linia jest niepoprawna
     */
    private MoveInfo parseLine(String line, String fen) {
        try {
            int pvIndex = line.lastIndexOf(" pv ");
            if (pvIndex == -1) return null;

            String movesPart = line.substring(pvIndex + 4).trim();
            String moveStr = movesPart.split(" ")[0];

            Move move = ChessUtils.getMoveFromString(moveStr, fen);

            String score;
            if (line.contains("score cp ")) {
                int scoreIndex = line.indexOf("score cp ") + 9;
                score = line.substring(scoreIndex).split(" ")[0];
                return new MoveInfo(move, Integer.parseInt(score));
            } else if (line.contains("score mate ")) {
                int mateVal = Integer.parseInt(line.split("score mate ")[1].split(" ")[0]);
                int encodedScore = (mateVal > 0) ? (Integer.MAX_VALUE - mateVal) : (Integer.MIN_VALUE + mateVal);
                return new MoveInfo(move, encodedScore);
            }
            return new MoveInfo(move, 0);


        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Wysyła polecenie tekstowe do Stockfish.
     *
     * @param command polecenie zgodne z protokołem UCI
     * @throws IOException gdy zapis do procesu silnika się nie powiedzie
     */
    private void sendCommand(String command) throws IOException {
        if (writer != null) {
            writer.write(command);
            writer.newLine();
            writer.flush();
        }
    }
}