package goatChess.engine;

import com.github.bhlangonijr.chesslib.Piece;
import goatChess.benchmark.PipelineStage;
import goatChess.benchmark.StageTimer;
import goatChess.data.Puzzle;
import goatChess.engine.CustomPositionGenerator.EndgamePreset;
import goatChess.io.CsvParser;

import javax.swing.SwingWorker;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Wykonuje w tle generowanie zadań szachowych i zapisuje je do pliku CSV.
 */
public class PuzzleWorker extends SwingWorker<List<Puzzle>, String> {
    private final StockfishClient stockfish;
    private final int numberOfFens;
    private final Map<Piece, Integer> customConfig;
    private final EndgamePreset preset;

    /**
     * Tworzy worker generujący zadania z w pełni losowych pozycji.
     *
     * @param stockfish klient silnika używany do analizy pozycji
     * @param numberOfFens liczba zadań do wygenerowania
     */
    public PuzzleWorker(StockfishClient stockfish, int numberOfFens) {
        this(stockfish, numberOfFens, null, EndgamePreset.NONE);
    }

    /**
     * Tworzy worker generujący zadania z zadanym zestawem figur lub presetem końcówki.
     * Preset ma pierwszeństwo przed własnym zestawem figur.
     *
     * @param stockfish klient silnika używany do analizy pozycji
     * @param numberOfFens liczba zadań do wygenerowania
     * @param customConfig własny zestaw figur albo {@code null}, gdy pozycje mają być losowe
     * @param preset preset końcówki; {@code null} lub {@link EndgamePreset#NONE} oznacza brak presetu
     */
    public PuzzleWorker(StockfishClient stockfish, int numberOfFens, Map<Piece, Integer> customConfig, EndgamePreset preset) {
        this.stockfish = stockfish;
        this.numberOfFens = numberOfFens;
        this.customConfig = customConfig;
        this.preset = preset != null ? preset : EndgamePreset.NONE;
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
            // preset losuje nowy zestaw figur dla każdego zadania, żeby zadania się różniły
            Map<Piece, Integer> pieceConfig = preset != EndgamePreset.NONE
                    ? CustomPositionGenerator.generatePresetConfig(preset)
                    : customConfig;
            Puzzle puzzle = RandomFenGenerator.generateRandomValidFen(stockfish, pieceConfig);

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