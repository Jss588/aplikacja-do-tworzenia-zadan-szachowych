package goatChess.engine;

import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.MoveInfo;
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

    public void startEngine() throws IOException {
        startEngine(enginePath);
    }

    public void startEngine(String path) throws IOException {
        ProcessBuilder pb = new ProcessBuilder(path);
        engineProcess = pb.start();
        reader = new BufferedReader(new InputStreamReader(engineProcess.getInputStream()));
        writer = new BufferedWriter(new OutputStreamWriter(engineProcess.getOutputStream()));

        sendCommand("uci");
        sendCommand("isready");
    }

    public MoveInfo[] getBestMoves(String fen, int depth, int numberOfMoves) throws IOException {
        sendCommand("ucinewgame");
        String multiPVCommand = "setoption name MultiPV value " + numberOfMoves;
        sendCommand(multiPVCommand);
        sendCommand("position fen " + fen);
        sendCommand("go depth " + depth);

        MoveInfo[] moves = new MoveInfo[5];
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.contains("multipv")) {
                MoveInfo move = parseLine(line);
                int mpv = Integer.parseInt(line.split("multipv ")[1].split(" ")[0]);
                if (mpv >= 1 && mpv <= 5) moves[mpv - 1] = move;
            }
            if (line.startsWith("bestmove")) break;
        }
        return moves;
    }

    public MoveInfo getBestMove(String fen, int depth) throws IOException {
        sendCommand("position fen " + fen);
        sendCommand("go depth " + depth);

        String line;
        while ((line = reader.readLine()) != null) {
            if (line.startsWith("bestmove")) {
                String moveStr = line.split(" ")[1];
                if (moveStr.equals("(none)")) {
                    System.err.println("Stockfish nie znalazł ruchu dla FEN: " + fen);
                    return null;
                }
                return new MoveInfo(moveStr, 0);
            }
        }
        return null;
    }

    public Move getBestMoveSquare(String fen, int depth) {
        MoveInfo bestMove = null;
        try {
            bestMove = getBestMove(fen, depth);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        if (bestMove == null || bestMove.move() == null || bestMove.move().length() < 4) {
            return null;
        }

        String from = bestMove.move().substring(0, 2).toUpperCase();
        String to = bestMove.move().substring(2, 4).toUpperCase();

        return new Move(Square.fromValue(from), Square.fromValue(to));
    }

    private MoveInfo parseLine(String line) {
        try {
            int pvIndex = line.lastIndexOf(" pv ");
            if (pvIndex == -1) return null;

            String movesPart = line.substring(pvIndex + 4).trim();
            String move = movesPart.split(" ")[0];

            String score = "0";
            if (line.contains("score cp ")) {
                int scoreIndex = line.indexOf("score cp ") + 9;
                score = line.substring(scoreIndex).split(" ")[0];
            } else if (line.contains("score mate ")) {
                return new MoveInfo(move, Integer.MAX_VALUE);
            }
            return new MoveInfo(move, Integer.parseInt(score));


        } catch (Exception e) {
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

    public void setMultiPV(int n) throws IOException {
        sendCommand("setoption name MultiPV value " + n);
    }

    public void close() throws IOException {
        sendCommand("quit");
        engineProcess.destroy();
    }

    public void stopEngine() {
        if (engineProcess != null) {
            engineProcess.destroy();
        }
    }
}