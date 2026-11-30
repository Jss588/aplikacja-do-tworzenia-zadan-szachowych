package goatChess.engine;

import com.github.bhlangonijr.chesslib.Piece;
import goatChess.data.Puzzle;
import goatChess.engine.CustomPositionGenerator.EndgamePreset;
import goatChess.io.CsvParser;

import javax.swing.SwingWorker;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PuzzleWorker extends SwingWorker<List<Puzzle>, String> {
    private final StockfishClient stockfish;
    private final int numberOfFens;
    private final Map<Piece, Integer> customConfig;
    private final EndgamePreset preset;

    public PuzzleWorker(StockfishClient stockfish, int numberOfFens) {
        this(stockfish, numberOfFens, null, EndgamePreset.NONE);
    }

    public PuzzleWorker(StockfishClient stockfish, int numberOfFens, Map<Piece, Integer> customConfig, EndgamePreset preset) {
        this.stockfish = stockfish;
        this.numberOfFens = numberOfFens;
        this.customConfig = customConfig;
        this.preset = preset != null ? preset : EndgamePreset.NONE;
    }

    @Override
    protected List<Puzzle> doInBackground() {
        List<Puzzle> generatedFens = new ArrayList<>();

        for (int i = 0; i < numberOfFens; i++) {
            Puzzle puzzle;

            if (preset != EndgamePreset.NONE) {
                Map<Piece, Integer> presetConfig = CustomPositionGenerator.generatePresetConfig(preset);
                puzzle = RandomFenGenerator.generateRandomValidCustomFen(stockfish, presetConfig);
            } else if (customConfig != null) {
                puzzle = RandomFenGenerator.generateRandomValidCustomFen(stockfish, customConfig);
            } else {
                puzzle = RandomFenGenerator.generateRandomValidFen(stockfish);
            }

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