package goatChess.data;

import com.github.bhlangonijr.chesslib.move.Move;

import java.util.List;

/**
 * Najlepsza sekwencja ruchów znaleziona dla pozycji oraz ocena tej pozycji.
 *
 * <p>Rekord jest tworzony w {@code RandomFenGenerator} podczas ustalania,
 * czy wygenerowana pozycja spełnia kryteria zadania. Zawarte dane są następnie
 * używane do utworzenia {@link Puzzle}: sekwencja trafia do zadania, a ocena
 * jest przekazywana do klasyfikacji motywów.</p>
 */
public record MoveSequenceAndEstimation(List<Move> sequence, Integer positionEstimation) {
    @Override
    public String toString() {
        return "sequence=" + sequence + "\n" +
                "positionEstimation=" + positionEstimation;
    }
}
