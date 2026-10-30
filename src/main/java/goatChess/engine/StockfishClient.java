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

    private void restartEngine() {
        try {
            if (engineProcess != null) {
                engineProcess.destroyForcibly();
            }

            startEngine(enginePath);
            System.out.println("Stockfish restarted");

        } catch (Exception e) {
            System.out.println("Engine restart error: " + e.getMessage());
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
        try {
            sendCommand("ucinewgame");
            sendCommand("setoption name MultiPV value " + numberOfMoves);
            sendCommand("position fen " + fen);
            sendCommand("go depth " + depth);

            MoveInfo[] moves = new MoveInfo[5];
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("multipv")) {
                    MoveInfo move = parseLine(line);
                    if (move != null) {
                        int mpv = Integer.parseInt(line.split("multipv ")[1].split(" ")[0]);
                        if (mpv >= 1 && mpv <= 5) moves[mpv - 1] = move;
                    }
                }
                if (line.startsWith("bestmove")) break;
            }
            return moves;
        }
        catch (IOException e){
            System.out.println("Error communicating with Stockfish engine: " + e.getMessage());
            restartEngine();
            return getBestMoves(fen, depth, numberOfMoves);
        }
    }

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
                            if (line.contains("-")) {
                                score = Integer.MIN_VALUE;
                            } else {
                                score = Integer.MAX_VALUE;
                            }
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
            System.out.println("Error communicating with Stockfish engine: " + e.getMessage());
            restartEngine();
            return getTwoBestMovesWithResponses(fen, depth);
        }
    }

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
            restartEngine();
            return getCentipawnAdvantage(fen, depth);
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

            String score = "0";
            if (line.contains("score cp ")) {
                int scoreIndex = line.indexOf("score cp ") + 9;
                score = line.substring(scoreIndex).split(" ")[0];
            } else if (line.contains("score mate ")) {
                if (line.contains("-")) {
                    return new MoveInfo(move, Integer.MIN_VALUE);
                } else {
                    return new MoveInfo(move, Integer.MAX_VALUE);
                }
            }
            return new MoveInfo(move, Integer.parseInt(score));


        } catch (Exception e) {
            restartEngine();
            return null;
        }
    }

    private void sendCommand(String command) throws IOException {
        if (writer != null) {
            writer.write(command);
            writer.newLine();
            writer.flush();
        }
    }
}