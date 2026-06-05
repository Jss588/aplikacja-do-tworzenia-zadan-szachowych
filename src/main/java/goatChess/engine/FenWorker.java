package goatChess.engine;

import javax.swing.SwingWorker;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class FenWorker extends SwingWorker<List<String>, String> {
    private final StockfishClient stockfish;
    private final int numberOfFens;

    public FenWorker(StockfishClient stockfish, int numberOfFens) {
        this.stockfish = stockfish;
        this.numberOfFens = numberOfFens;
    }

    @Override
    protected List<String> doInBackground() throws Exception {
        List<String> generatedFens = new ArrayList<>();

        for (int i = 0; i < numberOfFens; i++) {
            String fen = RandomFenGenerator.generateRandomValidFen(stockfish);
            generatedFens.add(fen);

            saveToFile(fen, "generated_fens.txt");

            System.out.println("Wygenerowano " + (i + 1) + "/" + numberOfFens);
        }
        return generatedFens;
    }

    private void saveToFile(String fen, String filename) {
        try (PrintWriter out = new PrintWriter(new FileWriter(filename, true))) {
            out.println(fen);
            System.out.println("Wygenerowano FEN");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void done() {
        try {
            List<String> result = get();
            System.out.println("Zakończono generowanie " + result.size() + " FEN-ów.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}