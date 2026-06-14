package goatChess.ui;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.Gra;
import goatChess.data.MoveInfo;
import goatChess.engine.RandomFenGenerator;
import lombok.Getter;
import lombok.Setter;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.AffineTransform;
import java.io.IOException;
import java.util.*;
import java.util.List;

import static goatChess.Gra.*;


@Getter
@Setter
public class BoardPanel extends JPanel {
    private final Board board;
    private Square selectedSquare = null;
    private Square fromSquare = null;
    private Square checkSquare = null;
    private SwingWorker<List<Move>, Void> currentWorker;
    private int dragX = -1, dragY = -1;
    private boolean showArrows = true;

    public static final int CAPTURE_INNER_CIRCLE_SIZE = TILE_SIZE * 6 / 8;
    public static final int CAPTURE_INNER_CIRCLE_DISPLACEMENT = TILE_SIZE / 8;
    private static final int MOVE_DOT_DISPLACEMENT = TILE_SIZE * 3 / 8;
    private static final int MOVE_DOT_SIZE = TILE_SIZE / 4;
    public static final int PIECE_MOVE_DISPLACEMENT = TILE_SIZE / 2;

    public static final int NUMBER_OF_BEST_MOVES = 5;
    private List<Move> bestMoves = new ArrayList<>();

    private static final char[] FILE_LABELS = {'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'};
    private static final char[] RANK_LABELS = {'8', '7', '6', '5', '4', '3', '2', '1'};

    public BoardPanel(Board board) {
        this.board = board;
        board.loadFromFen("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
        //board.loadFromFen(RandomFenGenerator.loadFenFromFile());
        updateBestMovesAsync(board.getFen());

        setPreferredSize(new Dimension(BOARD_SIZE * TILE_SIZE, BOARD_SIZE * TILE_SIZE));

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
                        bestMoves = null;
                        updateBestMovesAsync(board.getFen());
                        selectedSquare = null;
                        System.out.println("Move made: " + fromSquare + " to " + toSquare);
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
                g.setColor(ColorPalette.getReverseSquareColor(f,r));
                g.setFont(new Font("SansSerif", Font.BOLD, 12));
                if (f == 7) {
                    g.drawString(String.valueOf(RANK_LABELS[r]), BOARD_SIZE * TILE_SIZE - 10, r * TILE_SIZE + 13); //DON'T TOUCH THIS, IT WORKS AND I DON'T KNOW WHY
                }

                if (r == 7) {
                    g.drawString(String.valueOf(FILE_LABELS[f]), f * TILE_SIZE + 2, BOARD_SIZE * TILE_SIZE - 4); //DON'T TOUCH THIS, IT WORKS AND I DON'T KNOW WHY
                }
            }
        }
        if (fromSquare != null && dragX != -1) {
            g.drawImage(pieceImages.get(board.getPiece(fromSquare)), dragX - PIECE_MOVE_DISPLACEMENT, dragY - PIECE_MOVE_DISPLACEMENT, TILE_SIZE, TILE_SIZE, this);
        }

        if (showArrows && bestMoves != null) {
            for (int i = 0; i < bestMoves.size(); i++) {
                Move move = bestMoves.get(i);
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
        } else {
            checkSquare = null;
        }
        if (board.isMated()) {
            JOptionPane.showMessageDialog(this, "Checkmate! " + (board.getSideToMove() == Side.WHITE ? "Black" : "White") + " wins!");
        } else if (board.isStaleMate()) {
            JOptionPane.showMessageDialog(this, "Stalemate! It's a draw!");
        }
//        if (board.getSideToMove() == Side.BLACK) {
//            updateBestMoveAsync(board.getFen());
//        }
        updateBestMovesAsync(board.getFen());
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

    public List<Move> getLegalMovesForSquare(Square square) {
        if (square == null || square == Square.NONE) return List.of();
        Piece piece = board.getPiece(square);
        if (piece == Piece.NONE) return List.of();

        return board.legalMoves().stream()
                .filter(m -> m.getFrom() == square)
                .toList();
    }

    public void updateBestMovesAsync(String fenToAnalyze) {
        if (currentWorker != null && !currentWorker.isDone()) {
            currentWorker.cancel(true);
        }

        // Zmień typ na List<Move>
        currentWorker = new SwingWorker<List<Move>, Void>() {
            @Override
            protected List<Move> doInBackground() {
                MoveInfo[] infos = null;
                try {
                    infos = Gra.stockfish.getBestMoves(fenToAnalyze, 18, NUMBER_OF_BEST_MOVES);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

                if (infos == null) return Collections.emptyList();

                return Arrays.stream(infos)
                        .filter(Objects::nonNull)
                        .map(m -> new Move(
                                Square.fromValue(m.move().substring(0, 2).toUpperCase()),
                                Square.fromValue(m.move().substring(2, 4).toUpperCase())
                        ))
                        .collect(java.util.stream.Collectors.toList());
            }

            @Override
            protected void done() {
                try {
                    if (!isCancelled()) {
                        bestMoves = get(); // Teraz 'get()' zwraca List<Move>
                        repaint();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        currentWorker.execute();
    }
}