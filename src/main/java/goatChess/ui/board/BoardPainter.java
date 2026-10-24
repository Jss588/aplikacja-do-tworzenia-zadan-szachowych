package goatChess.ui.board;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.ui.ColorPalette;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.List;

import static goatChess.Gra.*;

public class BoardPainter {
    private static final char[] FILE_LABELS = {'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'};
    private static final char[] RANK_LABELS = {'8', '7', '6', '5', '4', '3', '2', '1'};

    public void paint(Graphics g, Board board, BoardState state, BoardPanel panel) {
        List<Move> legalMoves = panel.getLegalMovesForSquare(state.getSelectedSquare());

        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int f = 0; f < BOARD_SIZE; f++) {
                g.setColor(ColorPalette.getSquareColor(f, r));
                g.fillRect(f * TILE_SIZE, r * TILE_SIZE, TILE_SIZE, TILE_SIZE);

                Square square = Square.squareAt((BOARD_SIZE - 1 - r) * BOARD_SIZE + f);
                Piece p = board.getPiece(square);

                if (state.getCheckSquare() != null && square == state.getCheckSquare()) {
                    g.setColor(ColorPalette.CHECK_SQUARE_COLOR);
                    g.fillRect(f * TILE_SIZE, r * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                }
                if (state.getSelectedSquare() != null && square == state.getSelectedSquare() && state.getSelectedSquare() != state.getCheckSquare()) {
                    g.setColor(ColorPalette.SELECTED_SQUARE_COLOR);
                    g.fillRect(f * TILE_SIZE, r * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                }

                paintMoveDots(g, board, state, legalMoves, square, f, r);

                if (p != Piece.NONE && !(square == state.getFromSquare() && state.getDragX() != -1)) {
                    g.drawImage(pieceImages.get(p), f * TILE_SIZE, r * TILE_SIZE, TILE_SIZE, TILE_SIZE, panel);
                }
                g.setColor(ColorPalette.getReverseSquareColor(f, r));
                g.setFont(new Font("SansSerif", Font.BOLD, 12));
                if (f == 7) {
                    g.drawString(String.valueOf(RANK_LABELS[r]), BOARD_SIZE * TILE_SIZE - 10, r * TILE_SIZE + 13);
                }
                if (r == 7) {
                    g.drawString(String.valueOf(FILE_LABELS[f]), f * TILE_SIZE + 2, BOARD_SIZE * TILE_SIZE - 4);
                }
            }
        }

        if (state.getFromSquare() != null && state.getDragX() != -1) {
            g.drawImage(pieceImages.get(board.getPiece(state.getFromSquare())), state.getDragX() - BoardPanel.PIECE_MOVE_DISPLACEMENT, state.getDragY() - BoardPanel.PIECE_MOVE_DISPLACEMENT, TILE_SIZE, TILE_SIZE, panel);
        }

        if (state.isShowArrows() && state.getBestMoves() != null) {
            for (int i = 0; i < state.getBestMoves().size(); i++) {
                Move move = state.getBestMoves().get(i);
                float thickness = (i == 0) ? 6.0f : 3.0f;
                g.setColor(i == 0 ? ColorPalette.BEST_MOVE_ARROW_COLOR : new Color(100, 200, 100, 150));

                int x1 = move.getFrom().getFile().ordinal() * TILE_SIZE + TILE_SIZE / 2;
                int y1 = (7 - move.getFrom().getRank().ordinal()) * TILE_SIZE + TILE_SIZE / 2;
                int x2 = move.getTo().getFile().ordinal() * TILE_SIZE + TILE_SIZE / 2;
                int y2 = (7 - move.getTo().getRank().ordinal()) * TILE_SIZE + TILE_SIZE / 2;

                drawParametricArrow(g, x1, y1, x2, y2, 15, 8, thickness);
            }
        }
    }

    private static void paintMoveDots(Graphics g, Board board, BoardState state, List<Move> legalMoves, Square square, int f, int r) {
        if (state.getSelectedSquare() != null) {
            boolean isLegalTarget = false;
            for (Move move : legalMoves) {
                if (move.getTo() == square) {
                    isLegalTarget = true;
                    break;
                }
            }

            if (isLegalTarget) {
                g.setColor(ColorPalette.MOVE_DOT_COLOR);
                if (board.getPiece(square) == Piece.NONE) {
                    g.fillOval(f * TILE_SIZE + BoardPanel.MOVE_DOT_DISPLACEMENT, r * TILE_SIZE + BoardPanel.MOVE_DOT_DISPLACEMENT, BoardPanel.MOVE_DOT_SIZE, BoardPanel.MOVE_DOT_SIZE);
                } else {
                    g.fillOval(f * TILE_SIZE, r * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                    g.setColor(ColorPalette.getSquareColor(f, r));
                    g.fillOval(f * TILE_SIZE + BoardPanel.CAPTURE_INNER_CIRCLE_DISPLACEMENT, r * TILE_SIZE + BoardPanel.CAPTURE_INNER_CIRCLE_DISPLACEMENT, BoardPanel.CAPTURE_INNER_CIRCLE_SIZE, BoardPanel.CAPTURE_INNER_CIRCLE_SIZE);
                }
            }
        }
    }

    private void drawParametricArrow(Graphics g, int x1, int y1, int x2, int y2, int arrowLength, int arrowWidth, float thickness) {
        Graphics2D g2 = (Graphics2D) g;

        double dx = x2 - x1;
        double dy = y2 - y1;
        double distance = Math.sqrt(dx * dx + dy * dy);

        double ratio = (distance - (arrowLength * 0.8)) / distance;
        int endX = (int) (x1 + dx * ratio);
        int endY = (int) (y1 + dy * ratio);

        Stroke oldStroke = g2.getStroke();
        AffineTransform oldAt = g2.getTransform();

        g2.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(x1, y1, endX, endY);

        double angle = Math.atan2(dy, dx);
        AffineTransform at = new AffineTransform();
        at.translate(endX, endY);
        at.rotate(angle);
        g2.setTransform(at);

        int[] xPoints = {0, -arrowLength, -arrowLength};
        int[] yPoints = {0, arrowWidth, -arrowWidth};
        g2.fillPolygon(xPoints, yPoints, 3);

        g2.setStroke(oldStroke);
        g2.setTransform(oldAt);
    }
}