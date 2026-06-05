package goatChess.engine;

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

    public MoveInfo[] getBestMoves(String fen, int depth) throws IOException {
        sendCommand("position fen " + fen);
        sendCommand("go depth " + depth);

        MoveInfo best = null;
        MoveInfo secondBest = null;

        String line;
        while ((line = reader.readLine()) != null) {
            if (line.contains("multipv")) {
                MoveInfo move = parseLine(line);
                if (line.contains("multipv 1")) best = move;
                if (line.contains("multipv 2")) secondBest = move;
            }

            if (line.startsWith("bestmove")) {
                return new MoveInfo[]{best, secondBest};
            }
        }
        return null;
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
                int mateIndex = line.indexOf("score mate ") + 11;
                score = "Mate " + line.substring(mateIndex).split(" ")[0];
            }

            return new MoveInfo(move, score);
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