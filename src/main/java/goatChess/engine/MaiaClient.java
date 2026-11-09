package goatChess.engine;

import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.MoveInfo;

import lombok.Getter;
import lombok.Setter;

import java.io.*;

@Getter
@Setter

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

    public MaiaClient(int elo){
        startEngine(elo);
    }

    public void startEngine(int elo) {
        try {
            ProcessBuilder pb = new ProcessBuilder(pythonPath, "-m", "maia3.uci", "--model", "maia3-5m");
            pb.redirectErrorStream(true);

            engineProcess = pb.start();
            reader = new BufferedReader(new InputStreamReader(engineProcess.getInputStream()));
            writer = new BufferedWriter(new OutputStreamWriter(engineProcess.getOutputStream()));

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
        catch (IOException e){
            System.out.println("Error starting Maia engine: " + e.getMessage());
        }
    }



    public MoveInfo getTopMove(String fen) throws IOException {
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

    public MoveInfo createMoveInfoFromUci(String moveStr, int score) {
        Square from = Square.fromValue(moveStr.substring(0, 2).toUpperCase());
        Square to = Square.fromValue(moveStr.substring(2, 4).toUpperCase());
        Move move = new Move(from, to);
        return new MoveInfo(move, score);
    }

    public void sendCommand(String command) throws IOException {
        if (writer != null) {
            writer.write(command);
            writer.newLine();
            writer.flush();
        }
    }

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