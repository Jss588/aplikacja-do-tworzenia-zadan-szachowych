package goatChess.ui;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.Gra;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.List;

import static goatChess.Gra.pieceImages;

public class BoardPanel extends JPanel {
    private final Board board;
    private Square selectedSquare = null;
    private Square fromSquare = null;
    private int dragX = -1, dragY = -1;
    public BoardPanel(Board board) {
        this.board = board;
        setPreferredSize(new Dimension(8 * Gra.TILE_SIZE, 8 * Gra.TILE_SIZE));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Square clickedSq = getSquareAt(e.getX(), e.getY());
                if (clickedSq == Square.NONE) return;

                Piece clickedPiece = board.getPiece(clickedSq);
                Side sideToMove = board.getSideToMove();

                if (clickedPiece != Piece.NONE && clickedPiece.getPieceSide() == sideToMove) {
                    selectedSquare = clickedSq;
                    fromSquare = clickedSq;
                    dragX = e.getX();
                    dragY = e.getY();
                }
                else if (selectedSquare != null) {
                    tryMove(selectedSquare, clickedSq);
                    selectedSquare = null;
                    fromSquare = null;
                }
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (fromSquare != null && dragX != -1) {
                    Square toSquare = getSquareAt(e.getX(), e.getY());
                    if (toSquare != Square.NONE && toSquare != fromSquare) {
                        tryMove(fromSquare, toSquare);
                    }
                }
                fromSquare = null;
                dragX = -1;
                dragY = -1;
                repaint();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (fromSquare != null) {
                    dragX = e.getX();
                    dragY = e.getY();
                    repaint();
                }
            }
        });
    }

    private Square getSquareAt(int x, int y) {
        int fileIndex = x / Gra.TILE_SIZE;
        int rankIndex = y / Gra.TILE_SIZE;

        if (fileIndex < 0 || fileIndex > 7 || rankIndex < 0 || rankIndex > 7) {
            return Square.NONE;
        }

        int index = (7 - rankIndex) * 8 + fileIndex;
        return Square.squareAt(index);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (int r = 0; r < 8; r++) {
            for (int f = 0; f < 8; f++) {
                boolean isLight = (f + r) % 2 == 0;
                g.setColor(isLight ? new Color(240, 217, 181) : new Color(181, 136, 99));
                g.fillRect(f * Gra.TILE_SIZE, r * Gra.TILE_SIZE, Gra.TILE_SIZE, Gra.TILE_SIZE);

                Square sq = Square.squareAt((7 - r) * 8 + f);
                Piece p = board.getPiece(sq);
                if (p != Piece.NONE && !(sq == fromSquare && dragX != -1)) {
                    g.drawImage(pieceImages.get(p), f * Gra.TILE_SIZE, r * Gra.TILE_SIZE, Gra.TILE_SIZE, Gra.TILE_SIZE, this);
                }
            }
        }
        if (fromSquare != null && dragX != -1) {
            g.drawImage(pieceImages.get(board.getPiece(fromSquare)), dragX - Gra.TILE_SIZE / 2, dragY - Gra.TILE_SIZE / 2, Gra.TILE_SIZE, Gra.TILE_SIZE, this);
        }
    }

    public void tryMove(Square from, Square to) {
        Piece movingPiece = board.getPiece(from);
        Move move;

        if (movingPiece == Piece.WHITE_PAWN && to.getRank() == Rank.RANK_8) {
            move = new Move(from, to, Piece.WHITE_QUEEN);
        } else if (movingPiece == Piece.BLACK_PAWN && to.getRank() == Rank.RANK_1) {
            move = new Move(from, to, Piece.BLACK_QUEEN);
        } else {
            move = new Move(from, to);
        }

        List<Move> legalMoves = board.legalMoves();
        if (legalMoves.contains(move)) {
            board.doMove(move);
        }
    }
}