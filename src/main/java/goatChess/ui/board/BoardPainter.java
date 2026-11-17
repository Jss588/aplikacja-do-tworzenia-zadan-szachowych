package goatChess.ui.board;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.ui.ColorPalette;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.List;

import static goatChess.Gra.pieceImages;
import static goatChess.Gra.BOARD_SIZE;

/**
 * Rysuje planszę szachową, figury, zaznaczenia, możliwe ruchy oraz podpowiedzi.
 */
public class BoardPainter {
    private static final char[] FILE_LABELS = {'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'};
    private static final char[] RANK_LABELS = {'8', '7', '6', '5', '4', '3', '2', '1'};

    /**
     * Renderuje aktualny wygląd planszy w przekazanym kontekście graficznym.
     *
     * @param g kontekst graficzny komponentu, w którym ma zostać narysowana plansza
     * @param board obiekt zawierający aktualne położenie figur i stan partii
     * @param state stan interfejsu, w tym zaznaczenie, animację, obrót i podpowiedzi
     * @param panel panel używany jako obserwator przy rysowaniu obrazów figur
     * @param tileSize długość boku pojedynczego pola planszy w pikselach
     */
    public void paint(Graphics g, Board board, BoardState state, BoardPanel panel, int tileSize) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        List<Move> legalMoves = panel.getLegalMovesForSquare(state.getSelectedSquare());
        boolean flipped = state.isFlipped();

        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int f = 0; f < BOARD_SIZE; f++) {
                int renderX = (flipped ? 7 - f : f) * tileSize;
                int renderY = (flipped ? 7 - r : r) * tileSize;

                g2.setColor(ColorPalette.getSquareColor(f, r));
                g2.fillRect(renderX, renderY, tileSize, tileSize);

                Square sq = Square.squareAt((BOARD_SIZE - 1 - r) * BOARD_SIZE + f);
                Piece p = board.getPiece(sq);

                if (state.getCheckSquare() != null && sq == state.getCheckSquare()) {
                    g2.setColor(ColorPalette.CHECK_SQUARE_COLOR);
                    g2.fillRect(renderX, renderY, tileSize, tileSize);
                }

                if (state.getSelectedSquare() != null && sq == state.getSelectedSquare() && state.getSelectedSquare() != state.getCheckSquare()) {
                    g2.setColor(ColorPalette.SELECTED_SQUARE_COLOR);
                    g2.fillRect(renderX, renderY, tileSize, tileSize);
                }

                if (!legalMoves.isEmpty() && legalMoves.contains(new Move(state.getSelectedSquare(), sq))) {
                    g2.setColor(ColorPalette.MOVE_DOT_COLOR);
                    if (board.getPiece(sq) == Piece.NONE) {
                        int dotSize = tileSize / 4;
                        int offset = (tileSize - dotSize) / 2;
                        g2.fillOval(renderX + offset, renderY + offset, dotSize, dotSize);
                    } else {
                        int innerSize = tileSize * 6 / 8;
                        int innerOffset = (tileSize - innerSize) / 2;
                        g2.fillOval(renderX, renderY, tileSize, tileSize);
                        g2.setColor(ColorPalette.getSquareColor(f, r));
                        g2.fillOval(renderX + innerOffset, renderY + innerOffset, innerSize, innerSize);
                    }
                }

                boolean isDragged = (sq == state.getFromSquare() && state.getDragX() != -1);
                boolean isAnimated = (state.getAnimatingMove() != null && sq == state.getAnimatingMove().getFrom());

                if (p != Piece.NONE && !isDragged && !isAnimated) {
                    g2.drawImage(pieceImages.get(p), renderX, renderY, tileSize, tileSize, panel);
                }

                g2.setColor(ColorPalette.getReverseSquareColor(f, r));
                g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(10, tileSize / 6)));
                if (f == 7) {
                    g2.drawString(String.valueOf(RANK_LABELS[r]), renderX + tileSize - tileSize / 6, renderY + tileSize / 5);
                }
                if (r == 7) {
                    g2.drawString(String.valueOf(FILE_LABELS[f]), renderX + 2, renderY + tileSize - 4);
                }
            }
        }

        if (state.getFromSquare() != null && state.getDragX() != -1) {
            g2.drawImage(pieceImages.get(board.getPiece(state.getFromSquare())),
                    state.getDragX() - tileSize / 2, state.getDragY() - tileSize / 2, tileSize, tileSize, panel);
        }

        if (state.getAnimatingMove() != null) {
            Move m = state.getAnimatingMove();
            Piece animPiece = board.getPiece(m.getFrom());

            int f1 = m.getFrom().getFile().ordinal();
            int r1 = 7 - m.getFrom().getRank().ordinal();
            int f2 = m.getTo().getFile().ordinal();
            int r2 = 7 - m.getTo().getRank().ordinal();

            if (flipped) {
                f1 = 7 - f1;
                r1 = 7 - r1;
                f2 = 7 - f2;
                r2 = 7 - r2;
            }

            int currentX = (int) (f1 * tileSize + (f2 - f1) * tileSize * state.getAnimProgress());
            int currentY = (int) (r1 * tileSize + (r2 - r1) * tileSize * state.getAnimProgress());

            g2.drawImage(pieceImages.get(animPiece), currentX, currentY, tileSize, tileSize, panel);
        }

        if (state.isShowArrows() && state.getBestMoves() != null) {
            for (int i = 0; i < state.getBestMoves().size(); i++) {
                Move move = state.getBestMoves().get(i);
                float thickness = (i == 0) ? (tileSize / 10.0f) : (tileSize / 20.0f);
                g2.setColor(i == 0 ? ColorPalette.BEST_MOVE_ARROW_COLOR : new Color(100, 200, 100, 150));

                int f1 = move.getFrom().getFile().ordinal();
                int r1 = 7 - move.getFrom().getRank().ordinal();
                int f2 = move.getTo().getFile().ordinal();
                int r2 = 7 - move.getTo().getRank().ordinal();

                if (flipped) {
                    f1 = 7 - f1;
                    r1 = 7 - r1;
                    f2 = 7 - f2;
                    r2 = 7 - r2;
                }

                int x1 = f1 * tileSize + tileSize / 2;
                int y1 = r1 * tileSize + tileSize / 2;
                int x2 = f2 * tileSize + tileSize / 2;
                int y2 = r2 * tileSize + tileSize / 2;

                drawParametricArrow(g2, x1, y1, x2, y2, tileSize / 4, tileSize / 6, thickness, tileSize);
            }
        }
    }

    /**
     * Rysuje odcinek strzałki pomiędzy środkami dwóch pól, z odsunięciem od ich krawędzi.
     *
     * @param g2 kontekst graficzny używany do rysowania
     * @param x1 współrzędna X początku strzałki
     * @param y1 współrzędna Y początku strzałki
     * @param x2 współrzędna X końca strzałki
     * @param y2 współrzędna Y końca strzałki
     * @param arrowLength długość grotu strzałki w pikselach
     * @param arrowWidth połowa szerokości grotu strzałki w pikselach
     * @param thickness grubość linii strzałki
     * @param tileSize długość boku pola, używana do wyznaczenia marginesu
     */
    private void drawParametricArrow(Graphics2D g2, int x1, int y1, int x2, int y2, int arrowLength, int arrowWidth, float thickness, int tileSize) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double distance = Math.hypot(dx, dy);

        double margin = tileSize * 0.25;

        if (distance < margin * 2) {
            return;
        }

        double angle = Math.atan2(dy, dx);

        int startX = (int) (x1 + Math.cos(angle) * margin);
        int startY = (int) (y1 + Math.sin(angle) * margin);

        int tipX = (int) (x2 - Math.cos(angle) * margin);
        int tipY = (int) (y2 - Math.sin(angle) * margin);

        int lineEndX = (int) (tipX - Math.cos(angle) * arrowLength);
        int lineEndY = (int) (tipY - Math.sin(angle) * arrowLength);

        Stroke oldStroke = g2.getStroke();
        g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
        g2.drawLine(startX, startY, lineEndX, lineEndY);



        int[] xPoints = {0, -arrowLength, -arrowLength};
        int[] yPoints = {0, arrowWidth, -arrowWidth};
       // g2.fillPolygon(xPoints, yPoints, 3);

        g2.setStroke(oldStroke);
    }
}