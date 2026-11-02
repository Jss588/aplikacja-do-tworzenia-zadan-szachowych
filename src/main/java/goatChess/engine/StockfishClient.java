package goatChess.engine;

import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.MoveInfo;
import goatChess.data.MoveInfoAndResponse;
import lombok.Getter;
import lombok.Setter;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class StockfishClient {
    private Process engineProcess;
    private BufferedReader reader;
    private BufferedWriter writer;
    private String enginePath = System.getenv("STOCKFISH_PATH");
    private static final int MAX_RETRIES = 3;

    public void startEngine() {
        startEngine(enginePath);
    }

    public synchronized void startEngine(String path) {
        stopEngine();

        try {
            if (path == null || path.isBlank()) {
                System.err.println("STOCKFISH_PATH environment variable is not set.");
                return;
            }

            ProcessBuilder pb = new ProcessBuilder(path);
            engineProcess = pb.start();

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
        } catch (Exception e) {
            System.err.println("Błąd startu silnika Stockfish: " + e.getMessage());
            stopEngine();
        }
    }

    public synchronized void stopEngine() {
        try {
            if (writer != null) {
                writer.close();
                writer = null;
            }
            if (reader != null) {
                reader.close();
                reader = null;
            }
        } catch (IOException ignored) {}

        if (engineProcess != null) {
            engineProcess.destroyForcibly();
            engineProcess = null;
        }
    }

    private synchronized void ensureEngineRunning() throws IOException {
        if (engineProcess == null || !engineProcess.isAlive() || writer == null || reader == null) {
            startEngine();
            if (engineProcess == null || !engineProcess.isAlive()) {
                throw new IOException("Nie udało się zrestartować procesu Stockfish.");
            }
        }
    }

    public void stopSearch() {
        try {
            if (writer != null) {
                writer.write("stop");
                writer.newLine();
                writer.flush();
            }
        } catch (IOException ignored) {}
    }

    public synchronized MoveInfo[] getBestMoves(String fen, int depth, int numberOfMoves) {
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                ensureEngineRunning();

                sendCommand("ucinewgame");
                sendCommand("setoption name MultiPV value " + numberOfMoves);
                sendCommand("position fen " + fen);
                sendCommand("go depth " + depth);

                MoveInfo[] moves = new MoveInfo[numberOfMoves];
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("multipv")) {
                        MoveInfo move = parseLine(line);
                        if (move != null) {
                            int mpv = parseMultiPVIndex(line);
                            if (mpv >= 1 && mpv <= numberOfMoves) {
                                moves[mpv - 1] = move;
                            }
                        }
                    }
                    if (line.startsWith("bestmove")) break;
                }

                List<MoveInfo> validMoves = new ArrayList<>();
                for (MoveInfo m : moves) {
                    if (m != null) validMoves.add(m);
                }

                if (!validMoves.isEmpty()) {
                    return validMoves.toArray(new MoveInfo[0]);
                }
            } catch (IOException e) {
                System.err.println("Error communicating with Stockfish engine (próba " + attempt + "): " + e.getMessage());
                stopEngine();
            }
        }
        return new MoveInfo[0];
    }

    public synchronized MoveInfoAndResponse[] getTwoBestMovesWithResponses(String fen, int depth) {
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                ensureEngineRunning();

                sendCommand("ucinewgame");
                sendCommand("setoption name MultiPV value 2");
                sendCommand("position fen " + fen);
                sendCommand("go depth " + depth);

                MoveInfoAndResponse[] results = new MoveInfoAndResponse[2];
                String line;

                while ((line = reader.readLine()) != null) {
                    if (line.contains("multipv") && line.contains(" pv ")) {
                        int mpv = parseMultiPVIndex(line);

                        if (mpv >= 1 && mpv <= 2) {
                            Integer score = null;
                            if (line.contains(" cp ")) {
                                score = extractScoreCp(line);
                            } else if (line.contains(" mate ")) {
                                score = line.contains("mate -") ? Integer.MIN_VALUE : Integer.MAX_VALUE;
                            }

                            String pvPart = line.split(" pv ")[1];
                            String[] moves = pvPart.trim().split("\\s+");
                            Move move = moves.length > 0 ? new Move(moves[0], null) : null;
                            Move response = moves.length > 1 ? new Move(moves[1], null) : null;

                            if (move != null) {
                                results[mpv - 1] = new MoveInfoAndResponse(move, score, response, null);
                            }
                        }
                    }
                    if (line.startsWith("bestmove")) break;
                }
                return results;
            } catch (IOException e) {
                System.err.println("Error communicating with Stockfish engine (próba " + attempt + "): " + e.getMessage());
                stopEngine();
            }
        }
        return new MoveInfoAndResponse[0];
    }

    public Integer getCentipawnAdvantage(String fen, int depth) {
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                ensureEngineRunning();

                sendCommand("ucinewgame");
                sendCommand("position fen " + fen);
                sendCommand("go depth " + depth);

                Integer evaluation = null;
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains(" score cp ")) {
                        evaluation = extractScoreCp(line);
                    } else if (line.contains(" score mate ")) {
                        try {
                            String mateStr = line.split(" score mate ")[1].split(" ")[0];
                            int mateIn = Integer.parseInt(mateStr);
                            evaluation = mateIn > 0 ? Integer.MAX_VALUE : Integer.MIN_VALUE;
                        } catch (Exception ignored) {}
                    }
                    if (line.startsWith("bestmove")) break;
                }

                if (evaluation != null) {
                    return Math.abs(evaluation);
                }
            } catch (IOException e) {
                System.err.println("Error communicating with Stockfish engine (próba " + attempt + "): " + e.getMessage());
                stopEngine();
            }
        }
        return null;
    }

    private MoveInfo parseLine(String line) {
        try {
            int pvIndex = line.lastIndexOf(" pv ");
            if (pvIndex == -1) return null;

            String movesPart = line.substring(pvIndex + 4).trim();
            String moveStr = movesPart.split("\\s+")[0];

            if (moveStr.length() < 4) return null;

            Square from = Square.fromValue(moveStr.substring(0, 2).toUpperCase());
            Square to = Square.fromValue(moveStr.substring(2, 4).toUpperCase());

            Move move = new Move(from, to);

            int score = 0;
            if (line.contains(" score cp ") || line.contains("score cp ")) {
                Integer extracted = extractScoreCp(line);
                if (extracted != null) score = extracted;
            } else if (line.contains("score mate ")) {
                score = line.contains("score mate -") ? Integer.MIN_VALUE : Integer.MAX_VALUE;
            }
            return new MoveInfo(move, score);
        } catch (Exception e) {
            return null;
        }
    }

    private int parseMultiPVIndex(String line) {
        try {
            String[] parts = line.split("multipv ");
            if (parts.length > 1) {
                return Integer.parseInt(parts[1].split("\\s+")[0]);
            }
        } catch (NumberFormatException ignored) {}
        return 1;
    }

    private Integer extractScoreCp(String line) {
        try {
            String token = line.contains(" score cp ") ? " score cp " : "score cp ";
            String scoreStr = line.split(token)[1].trim().split("\\s+")[0];
            return Integer.parseInt(scoreStr);
        } catch (Exception e) {
            return null;
        }
    }

    private void sendCommand(String command) throws IOException {
        if (writer != null) {
            writer.write(command);
            writer.newLine();
            writer.flush();
        } else {
            throw new IOException("Writer jest null – proces nie jest uruchomiony.");
        }
    }
}