package goatChess.ui.board;

import goatChess.Gra;
import goatChess.data.MoveInfo;

import javax.swing.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class BestMovesWorker extends SwingWorker<List<MoveInfo>, Void> {
    private final String fenToAnalyze;
    private final int numberOfBestMoves;
    private final int engineDepth;
    private final Consumer<List<MoveInfo>> onDoneCallback;

    public BestMovesWorker(String fenToAnalyze, int numberOfBestMoves, int engineDepth, Consumer<List<MoveInfo>> onDoneCallback) {
        this.fenToAnalyze = fenToAnalyze;
        this.numberOfBestMoves = numberOfBestMoves;
        this.engineDepth = engineDepth;
        this.onDoneCallback = onDoneCallback;
    }

    @Override
    protected List<MoveInfo> doInBackground() {
        MoveInfo[] infos = Gra.stockfish.getBestMoves(fenToAnalyze, engineDepth, numberOfBestMoves);
        if (infos == null) {
            return Collections.emptyList();
        }
        return Arrays.stream(infos)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    protected void done() {
        try {
            if (!isCancelled()) {
                List<MoveInfo> results = get();
                if (onDoneCallback != null) {
                    onDoneCallback.accept(results);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}