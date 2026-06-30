package goatChess.engine;

import goatChess.data.Puzzle;
import goatChess.io.CsvParser;

import javax.swing.SwingWorker;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class PuzzleWorker extends SwingWorker<List<Puzzle>, String> {
    private final StockfishClient stockfish;
    private final int numberOfFens;

    public PuzzleWorker(StockfishClient stockfish, int numberOfFens) {
        this.stockfish = stockfish;
        this.numberOfFens = numberOfFens;
    }

    @Override
    protected List<Puzzle> doInBackground() throws Exception {
        List<Puzzle> generatedFens = new ArrayList<>();

        for (int i = 0; i < numberOfFens; i++) {
            Puzzle puzzle = RandomFenGenerator.generateRandomValidFen(stockfish);
            generatedFens.add(puzzle);

            CsvParser.saveToFile(puzzle);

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
            List<Puzzle> result = get();
            System.out.println("Zakończono generowanie " + result.size() + " FEN-ów.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}