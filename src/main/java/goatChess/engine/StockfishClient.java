package goatChess.engine;

import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.MoveInfo;
import goatChess.data.MoveInfoAndResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.*;

@Getter
@Setter
public class StockfishClient {
    private Process engineProcess;
    private BufferedReader reader;
    private BufferedWriter writer;
    private String enginePath = System.getenv("STOCKFISH_PATH");

    public void startEngine() {
        startEngine(enginePath);
    }

    public synchronized void startEngine(String path) {
        try {
            if (engineProcess != null && engineProcess.isAlive()) {
                engineProcess.destroyForcibly();
            }

            ProcessBuilder pb = new ProcessBuilder(path);
            engineProcess = pb.start();
            reader = new BufferedReader(new InputStreamReader(engineProcess.getInputStream()));
            writer = new BufferedWriter(new OutputStreamWriter(engineProcess.getOutputStream()));

            // Zabezpieczenie przed osieroconymi procesami po zamknięciu aplikacji
            Runtime.getRuntime().addShutdownHook(new Thread(this::stopEngine));

            // Czekamy na powitanie i potwierdzenie gotowości UCI
            sendCommand("uci");
            waitForResponse("uciok");

            sendCommand("isready");
            waitForResponse("readyok");
        } catch (IOException e) {
            System.err.println("Error starting Stockfish engine: " + e.getMessage());
        }
    }

    public synchronized MoveInfo[] getBestMoves(String fen, int depth, int numberOfMoves) {
        if (engineProcess == null || !engineProcess.isAlive()) {
            restartEngine();
        }

        try {
            sendCommand("setoption name MultiPV value " + numberOfMoves);
            sendCommand("position fen " + fen);
            sendCommand("go depth " + depth);

            MoveInfo[] moves = new MoveInfo[numberOfMoves];
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("multipv")) {
                    MoveInfo move = parseLine(line);
                    if (move != null) {
                        int mpv = Integer.parseInt(line.split("multipv ")[1].split(" ")[0]);
                        if (mpv >= 1 && mpv <= numberOfMoves) {
                            moves[mpv - 1] = move;
                        }
                    }
                }
                if (line.startsWith("bestmove")) break; // Wszystkie linie odczytane, bufor czysty
            }

            // Jeśli ruchów brak (np. mat/pat), zwracamy tablicę (zawierającą null-e) bez restartowania silnika!
            return moves;

        } catch (IOException e) {
            System.err.println("Prawdziwy błąd I/O Stockfisha: " + e.getMessage() + ". Restartowanie silnika...");
            restartEngine();
            return getBestMoves(fen, depth, numberOfMoves); // Ponawiamy zapytanie na świeżym procesie
        }
    }

    public synchronized MoveInfoAndResponse[] getTwoBestMovesWithResponses(String fen, int depth) {
        if (engineProcess == null || !engineProcess.isAlive()) {
            restartEngine();
        }

        try {
            sendCommand("setoption name MultiPV value 2");
            sendCommand("position fen " + fen);
            sendCommand("go depth " + depth);

            MoveInfoAndResponse[] results = new MoveInfoAndResponse[2];
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.contains("multipv") && line.contains("pv")) {
                    int mpv = Integer.parseInt(line.split("multipv ")[1].split(" ")[0]);

                    if (mpv >= 1 && mpv <= 2) {
                        Integer score = null;
                        if (line.contains(" cp ")) {
                            score = Integer.parseInt(line.split(" cp ")[1].split(" ")[0]);
                        } else if (line.contains(" mate ")) {
                            int mateIn = Integer.parseInt(line.split(" mate ")[1].split(" ")[0]);
                            score = mateIn > 0 ? (30000 - mateIn) : (-30000 - mateIn);
                        }

                        String pvPart = line.split(" pv ")[1];
                        String[] moves = pvPart.split(" ");

                        Move move = new Move(moves[0], null);
                        Move response = (moves.length > 1) ? new Move(moves[1], null) : null;

                        results[mpv - 1] = new MoveInfoAndResponse(move, score, response, null);
                    }
                }
                if (line.startsWith("bestmove")) break;
            }

            return results;

        } catch (IOException e) {
            System.err.println("Prawdziwy błąd I/O Stockfisha: " + e.getMessage() + ". Restartowanie silnika...");
            restartEngine();
            return getTwoBestMovesWithResponses(fen, depth);
        }
    }

    private MoveInfo parseLine(String line) {
        try {
            int pvIndex = line.lastIndexOf(" pv ");
            if (pvIndex == -1) return null;

            String movesPart = line.substring(pvIndex + 4).trim();
            String moveStr = movesPart.split(" ")[0];

            Square from = Square.fromValue(moveStr.substring(0, 2).toUpperCase());
            Square to = Square.fromValue(moveStr.substring(2, 4).toUpperCase());

            Move move = new Move(from, to);

            int score = 0;
            if (line.contains("score cp ")) {
                int scoreIndex = line.indexOf("score cp ") + 9;
                score = Integer.parseInt(line.substring(scoreIndex).split(" ")[0]);
            } else if (line.contains("score mate ")) {
                int scoreIndex = line.indexOf("score mate ") + 11;
                int mateIn = Integer.parseInt(line.substring(scoreIndex).split(" ")[0]);
                score = mateIn > 0 ? (30000 - mateIn) : (-30000 - mateIn);
            }
            return new MoveInfo(move, score);
        } catch (Exception e) {
            return null;
        }
    }

    private void waitForResponse(String expectedResponse) throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.contains(expectedResponse)) {
                break;
            }
        }
    }

    private synchronized void restartEngine() {
        stopEngine();
        startEngine();
    }

    public synchronized void stopEngine() {
        try {
            if (engineProcess != null && engineProcess.isAlive()) {
                engineProcess.destroyForcibly();
            }
            if (reader != null) reader.close();
            if (writer != null) writer.close();
        } catch (IOException ignored) {}
    }

    private void sendCommand(String command) throws IOException {
        if (writer != null) {
            writer.write(command);
            writer.newLine();
            writer.flush();
        }
    }
}