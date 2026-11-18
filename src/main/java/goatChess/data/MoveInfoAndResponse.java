package goatChess.data;

import com.github.bhlangonijr.chesslib.move.Move;

/**
 * Informacja o ruchu silnika i bezpośredniej odpowiedzi przeciwnika wraz z
 * ocenami obu wariantów.
 *
 * <p>Tablice tych rekordów zwraca {@code StockfishClient} z analizy MultiPV.
 * {@code RandomFenGenerator} wykorzystuje je do budowania sekwencji poprawnych
 * ruchów oraz wykrywania różnicy między najlepszym i drugim wariantem podczas
 * generowania zadań.</p>
 */
public record MoveInfoAndResponse(Move move, Integer score, Move responseMove, Integer responseScore) {
    @Override
    public String toString() {
        return move + " (" + (float)(score)  / 100 + ") -> " + responseMove + " (" + (float)(responseScore)  / 100 + ")";
    }
}
