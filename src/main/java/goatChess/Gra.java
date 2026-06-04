package goatChess;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.Rank;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Gra extends JFrame {
    private static final int TILE_SIZE = 80;
    private static final Map<Piece, Image> pieceImages = new HashMap<>();
    private Board board;

    public Gra() {
        super("Gra w Szachy");
        this.board = new Board();

        try {
            loadPiecesImages();
        } catch (IOException e) {
            System.err.println("Błąd ładowania obrazów figur! Sprawdź ścieżki.");
            e.printStackTrace();
        }

        BoardPanel boardPanel = new BoardPanel();
        add(boardPanel);

        pack();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }

    private static void loadPiecesImages() throws IOException {
        String[] pieces = {"wp", "bp", "wr", "br", "wn", "bn", "wb", "bb", "wq", "bq", "wk", "bk"};
        Piece[] pieceEnums = {Piece.WHITE_PAWN, Piece.BLACK_PAWN, Piece.WHITE_ROOK, Piece.BLACK_ROOK,
                Piece.WHITE_KNIGHT, Piece.BLACK_KNIGHT, Piece.WHITE_BISHOP, Piece.BLACK_BISHOP,
                Piece.WHITE_QUEEN, Piece.BLACK_QUEEN, Piece.WHITE_KING, Piece.BLACK_KING};

        for (int i = 0; i < pieces.length; i++) {
            pieceImages.put(pieceEnums[i], ImageIO.read(Objects.requireNonNull(
                    Gra.class.getResourceAsStream("/alt_images/" + pieces[i] + ".png"))));
        }
    }

    private class BoardPanel extends JPanel {
        private Square fromSquare = null;
        private int dragX = -1, dragY = -1;

        public BoardPanel() {
            setPreferredSize(new Dimension(8 * TILE_SIZE, 8 * TILE_SIZE));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    Square sq = getSquareAt(e.getX(), e.getY());
                    if (sq == Square.NONE) return;

                    Piece clickedPiece = board.getPiece(sq);

                    if (clickedPiece != Piece.NONE && clickedPiece.getPieceSide() == board.getSideToMove()) {
                        fromSquare = sq;
                        dragX = e.getX();
                        dragY = e.getY();
                    }
                    else if (fromSquare != null) {
                        tryMove(fromSquare, sq);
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
                            fromSquare = null;
                        }
                    }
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
            if (fileIndex < 0 || fileIndex > 7 || rankIndex < 0 || rankIndex > 7) {
                return Square.NONE;
            }
            char file = (char) ('A' + fileIndex);
            char rank = (char) ('8' - rankIndex);
            return Square.valueOf("" + file + rank);
        }

        private boolean tryMove(Square from, Square to) {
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
                return true;
            }
            return false;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            for (int rankIndex = 0; rankIndex < 8; rankIndex++) {
                for (int fileIndex = 0; fileIndex < 8; fileIndex++) {
                    boolean isLight = (fileIndex + rankIndex) % 2 == 0;
                    g.setColor(isLight ? new Color(240, 217, 181) : new Color(181, 136, 99));
                    g.fillRect(fileIndex * TILE_SIZE, rankIndex * TILE_SIZE, TILE_SIZE, TILE_SIZE);

                    Square sq = getSquareAt(fileIndex * TILE_SIZE, rankIndex * TILE_SIZE);

                    if (sq == fromSquare) {
                        g.setColor(new Color(255, 255, 51, 128));
                        g.fillRect(fileIndex * TILE_SIZE, rankIndex * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                    }

                    Piece p = board.getPiece(sq);

                    if (p != Piece.NONE && !(sq == fromSquare && dragX != -1)) {
                        Image img = pieceImages.get(p);
                        if (img != null) {
                            g.drawImage(img, fileIndex * TILE_SIZE, rankIndex * TILE_SIZE, TILE_SIZE, TILE_SIZE, this);
                        }
                    }
                }
            }

            if (fromSquare != null && dragX != -1) {
                Piece p = board.getPiece(fromSquare);
                Image img = pieceImages.get(p);
                if (img != null) {
                    g.drawImage(img, dragX - TILE_SIZE / 2, dragY - TILE_SIZE / 2, TILE_SIZE, TILE_SIZE, this);
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Gra::new);
    }
}