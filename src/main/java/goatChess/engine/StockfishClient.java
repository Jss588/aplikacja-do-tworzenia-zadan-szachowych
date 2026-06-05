package goatChess.engine;

import java.io.*;
import java.util.Arrays;

public class StockfishClient {
    private Process engineProcess;
    private BufferedReader reader;
    private BufferedWriter writer;

    public void startEngine() throws IOException {
        startEngine("C:/Users/milos/Downloads/stockfish-windows-x86-64-avx2/stockfish/stockfish-windows-x86-64-avx2.exe");
    }

    public void startEngine(String path) throws IOException {
        ProcessBuilder pb = new ProcessBuilder(path);
        engineProcess = pb.start();
        reader = new BufferedReader(new InputStreamReader(engineProcess.getInputStream()));
        writer = new BufferedWriter(new OutputStreamWriter(engineProcess.getOutputStream()));

        sendCommand("uci");
        sendCommand("isready");
    }

    public String[] getBestMoves(String fen, int depth) throws IOException {
        sendCommand("position fen " + fen);
        sendCommand("go depth " + depth);

        String best = null;
        String secondBest = null;

        String line;
        while ((line = reader.readLine()) != null) {
            if (line.contains("multipv")) {
                String move = extractMove(line);
                if (line.contains("multipv 1")) best = move;
                if (line.contains("multipv 2")) secondBest = move;
            }

            if (line.startsWith("bestmove")) {
                return new String[]{best, secondBest};
            }
        }
        return null;
    }

    private String extractMove(String line) {
        try {
            int pvIndex = line.lastIndexOf(" pv ");

            if (pvIndex != -1) {
                String movesPart = line.substring(pvIndex + 4).trim();

                String[] parts = movesPart.split(" ");
                return parts[0];
            }
        } catch (Exception e) {
            return null;
        }
        return null;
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