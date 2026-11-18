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

/**
 * Wykonuje w tle analizę pozycji przez silnik Stockfish i zwraca najlepsze ruchy.
 */
public class BestMovesWorker extends SwingWorker<List<MoveInfo>, Void> {
    private final String fenToAnalyze;
    private final int numberOfBestMoves;
    private final int engineDepth;
    private final Consumer<List<MoveInfo>> onDoneCallback;

    /**
     * Tworzy zadanie analizy pozycji szachowej.
     *
     * @param fenToAnalyze pozycja zapisana w notacji FEN
     * @param numberOfBestMoves liczba najlepszych ruchów oczekiwanych od silnika
     * @param engineDepth maksymalna głębokość analizy silnika
     * @param onDoneCallback działanie otrzymujące listę wyników po zakończeniu analizy;
     *                       może być {@code null}
     */
    public BestMovesWorker(String fenToAnalyze, int numberOfBestMoves, int engineDepth, Consumer<List<MoveInfo>> onDoneCallback) {
        this.fenToAnalyze = fenToAnalyze;
        this.numberOfBestMoves = numberOfBestMoves;
        this.engineDepth = engineDepth;
        this.onDoneCallback = onDoneCallback;
    }

    @Override
    /**
     * Wykonuje analizę poza wątkiem interfejsu użytkownika.
     *
     * @return lista niepustych wyników analizy albo pusta lista, gdy silnik nie zwrócił wyników
     */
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
    /**
     * Przekazuje wynik do callbacku po zakończeniu pracy wątku SwingWorker.
     */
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