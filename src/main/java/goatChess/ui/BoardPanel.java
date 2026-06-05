package goatChess.ui;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.List;

import static goatChess.Gra.pieceImages;
import static goatChess.Gra.TILE_SIZE;
import static goatChess.Gra.BOARD_SIZE;

public class BoardPanel extends JPanel {
    public static final int CAPTURE_INNER_CIRCLE_SIZE = TILE_SIZE * 6 / 8;
    public static final int CAPTURE_INNER_CIRCLE_DISPLACEMENT = TILE_SIZE / 8;
    private final Board board;
    private Square selectedSquare = null;
    private Square fromSquare = null;
    private Square checkSquare = null;
    private int dragX = -1, dragY = -1;

    private static final int MOVE_DOT_DISPLACEMENT = TILE_SIZE * 3 / 8;
    private static final int MOVE_DOT_SIZE = TILE_SIZE / 4;
    public static final int PIECE_MOVE_DISPLACEMENT = TILE_SIZE / 2;

    public BoardPanel(Board board) {
        this.board = board;
        setPreferredSize(new Dimension(BOARD_SIZE * TILE_SIZE, BOARD_SIZE * TILE_SIZE));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Square clickedSq = getSquareAt(e.getX(), e.getY());
                if (clickedSq == Square.NONE) return;

                Piece clickedPiece = board.getPiece(clickedSq);
                Side sideToMove = board.getSideToMove();

                System.out.println(clickedPiece.toString());
                getLegalMovesForSquare(clickedSq).forEach(m -> System.out.println(m.toString()));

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
                        selectedSquare = null;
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
        int fileIndex = x / TILE_SIZE;
        int rankIndex = y / TILE_SIZE;

        if (fileIndex < 0 || fileIndex > BOARD_SIZE - 1 || rankIndex < 0 || rankIndex > BOARD_SIZE - 1) {
            return Square.NONE;
        }

        int index = (BOARD_SIZE - 1 - rankIndex) * BOARD_SIZE + fileIndex;
        return Square.squareAt(index);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        List<Move> legalMoves = getLegalMovesForSquare(selectedSquare);
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int f = 0; f < BOARD_SIZE; f++) {
                g.setColor(ColorPalette.getSquareColor(f, r));
                g.fillRect(f * TILE_SIZE, r * TILE_SIZE, TILE_SIZE, TILE_SIZE);

                Square sq = Square.squareAt((BOARD_SIZE - 1 - r) * BOARD_SIZE + f);
                Piece p = board.getPiece(sq);
                if (checkSquare != null && sq == checkSquare) {
                    g.setColor(ColorPalette.CHECK_SQUARE_COLOR);
                    g.fillRect(f * TILE_SIZE, r * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                }
                if (selectedSquare != null && sq == selectedSquare && selectedSquare != checkSquare) {
                    g.setColor(ColorPalette.SELECTED_SQUARE_COLOR);
                    g.fillRect(f * TILE_SIZE, r * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                }
                if (!legalMoves.isEmpty() && legalMoves.contains(new Move(selectedSquare,sq))) {
                    g.setColor(ColorPalette.MOVE_DOT_COLOR);
                    if (board.getPiece(sq) == Piece.NONE) {
                        g.fillOval(f * TILE_SIZE  + MOVE_DOT_DISPLACEMENT, r * TILE_SIZE + MOVE_DOT_DISPLACEMENT , MOVE_DOT_SIZE, MOVE_DOT_SIZE);
                    } else {
                        g.fillOval(f * TILE_SIZE, r * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                        g.setColor(ColorPalette.getSquareColor(f, r));
                        g.fillOval(f * TILE_SIZE  + CAPTURE_INNER_CIRCLE_DISPLACEMENT, r * TILE_SIZE + CAPTURE_INNER_CIRCLE_DISPLACEMENT, CAPTURE_INNER_CIRCLE_SIZE, CAPTURE_INNER_CIRCLE_SIZE);
                    }
                }
                if (p != Piece.NONE && !(sq == fromSquare && dragX != -1)) {
                    g.drawImage(pieceImages.get(p), f * TILE_SIZE, r * TILE_SIZE, TILE_SIZE, TILE_SIZE, this);
                }
            }
        }
        if (fromSquare != null && dragX != -1) {
            g.drawImage(pieceImages.get(board.getPiece(fromSquare)), dragX - PIECE_MOVE_DISPLACEMENT, dragY - PIECE_MOVE_DISPLACEMENT, TILE_SIZE, TILE_SIZE, this);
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
        if (board.isKingAttacked()) {
            checkSquare = board.getKingSquare(board.getSideToMove());
            System.out.println("Check on " + checkSquare);
        } else {
            checkSquare = null;
        }
    }

    public List<Move> getLegalMovesForSquare(Square square) {
        if (square == null || square == Square.NONE) return List.of();
        Piece piece = board.getPiece(square);
        if (piece == Piece.NONE) return List.of();

        return board.legalMoves().stream()
                .filter(m -> m.getFrom() == square)
                .toList();
    }
}