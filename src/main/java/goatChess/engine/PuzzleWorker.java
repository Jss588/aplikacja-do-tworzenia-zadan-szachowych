package goatChess.engine;

import goatChess.benchmark.PipelineStage;
import goatChess.benchmark.StageTimer;
import goatChess.data.Puzzle;
import goatChess.io.CsvParser;

import javax.swing.SwingWorker;
import java.util.ArrayList;
import java.util.List;

/**
 * Wykonuje w tle generowanie zadań szachowych i zapisuje je do pliku CSV.
 */
public class PuzzleWorker extends SwingWorker<List<Puzzle>, String> {
    private final StockfishClient stockfish;
    private final int numberOfFens;

    /**
     * Tworzy worker korzystający z podanego klienta Stockfish.
     *
     * @param stockfish klient silnika używany do analizy pozycji
     * @param numberOfFens liczba zadań do wygenerowania
     */
    public PuzzleWorker(StockfishClient stockfish, int numberOfFens) {
        this.stockfish = stockfish;
        this.numberOfFens = numberOfFens;
    }

    /**
     * Generuje zadania, zapisuje każde z nich do CSV i zwraca listę wyników.
     *
     * @return wygenerowane zadania szachowe
     */
    @Override
    protected List<Puzzle> doInBackground() {
        List<Puzzle> generatedFens = new ArrayList<>();

        for (int i = 0; i < numberOfFens; i++) {
            Puzzle puzzle = RandomFenGenerator.generateRandomValidFen(stockfish);

            generatedFens.add(puzzle);
            StageTimer.time(PipelineStage.CSV_SAVE, () -> CsvParser.saveToFile(puzzle));

            System.out.println("Wygenerowano " + (i + 1) + "/" + numberOfFens);
        }
        return generatedFens;
    }

    /**
     * Obsługuje zakończenie pracy workera i wypisuje podsumowanie.
     */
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