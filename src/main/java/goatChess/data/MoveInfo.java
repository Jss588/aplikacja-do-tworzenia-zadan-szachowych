package goatChess.data;

import com.github.bhlangonijr.chesslib.move.Move;

/**
 * Ruch szachowy wraz z oceną silnika wyrażoną w centypionach.
 *
 * <p>Rekord tworzą {@code StockfishClient} i {@code MaiaClient} podczas
 * parsowania odpowiedzi silnika. Jest używany przez {@code Gra} do
 * wyświetlania wariantów, przez {@code BestMovesWorker} do asynchronicznego
 * pobierania najlepszych ruchów oraz przez {@code GeneticAlghoritm} i
 * {@code RandomFenGenerator} do oceny pozycji.</p>
 */
public record MoveInfo(Move move, Integer score) {
        @Override
        public String toString() {
            return move + " (" + (float)(score)  / 100 + ")"; // Podawane w centypionach, więc dzielimy na 100
        }
}
