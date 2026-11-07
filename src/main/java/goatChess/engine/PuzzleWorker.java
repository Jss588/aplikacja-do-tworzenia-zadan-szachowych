package goatChess.engine;

import com.github.bhlangonijr.chesslib.Piece;
import goatChess.data.Puzzle;
import goatChess.io.CsvParser;

import javax.swing.SwingWorker;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PuzzleWorker extends SwingWorker<List<Puzzle>, String> {
    private final StockfishClient stockfish;
    private final int numberOfFens;
    public PuzzleWorker(StockfishClient stockfish, int numberOfFens) {
        this.stockfish = stockfish;
        this.numberOfFens = numberOfFens;
    }

    @Override
    protected List<Puzzle> doInBackground() {
        List<Puzzle> generatedFens = new ArrayList<>();

        for (int i = 0; i < numberOfFens; i++) {
            Puzzle puzzle = RandomFenGenerator.generateRandomValidCustomFen(stockfish);

            generatedFens.add(puzzle);
            CsvParser.saveToFile(puzzle);

            System.out.println("Wygenerowano " + (i + 1) + "/" + numberOfFens);
        }
        return generatedFens;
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