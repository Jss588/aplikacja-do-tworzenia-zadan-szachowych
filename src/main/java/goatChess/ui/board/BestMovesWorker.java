package goatChess.ui.board;

import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.Gra;
import goatChess.data.MoveInfo;

import javax.swing.*;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class BestMovesWorker extends SwingWorker<List<Move>, Void> {
    private final String fenToAnalyze;
    private final int numberOfBestMoves;
    private final int engineDepth;
    private final Consumer<List<Move>> onDoneCallback;

    public BestMovesWorker(String fenToAnalyze, int numberOfBestMoves, int engineDepth, Consumer<List<Move>> onDoneCallback) {
        this.fenToAnalyze = fenToAnalyze;
        this.numberOfBestMoves = numberOfBestMoves;
        this.engineDepth = engineDepth;
        this.onDoneCallback = onDoneCallback;
    }

    @Override
    protected List<Move> doInBackground() {
        MoveInfo[] infos = null;
        try {
            infos = Gra.stockfish.getBestMoves(fenToAnalyze, engineDepth, numberOfBestMoves);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        if (infos == null) {
            return Collections.emptyList();
        }

        return Arrays.stream(infos)
                .filter(Objects::nonNull)
                .map(m -> new Move(
                        Square.fromValue(m.move().substring(0, 2).toUpperCase()),
                        Square.fromValue(m.move().substring(2, 4).toUpperCase())
                ))
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    protected void done() {
        try {
            if (!isCancelled()) {
                List<Move> results = get();
                if (onDoneCallback != null) {
                    onDoneCallback.accept(results);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}