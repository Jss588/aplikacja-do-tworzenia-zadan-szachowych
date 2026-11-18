package goatChess.data;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;

import java.util.List;

/**
 * Wynik przygotowania sekwencji ruchów wraz ze stanami szachownicy.
 *
 * <p>Instancje tworzy {@code ChessUtils} na podstawie pozycji FEN i listy
 * ruchów. Są przekazywane do klasyfikatorów motywów, między innymi
 * {@code MatePuzzleClassifier}, {@code CheckAndAttackMotifClassifier},
 * {@code MoveMotifClassifier} i {@code TacticalMotifClassifier}, które
 * analizują ruchy oraz odpowiadające im pozycje.</p>
 */
public record PuzzleSequence(List<Board> boardStates, List<Move> moveSequence) {
    @Override
    public String toString() {
        return "boardStates=" + boardStates + "\n" +
                "moveSequence=" + moveSequence;
    }
}
