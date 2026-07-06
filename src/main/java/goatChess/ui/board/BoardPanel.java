package goatChess.ui.board;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;
import lombok.Getter;
import lombok.Setter;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.*;
import java.util.List;

import static goatChess.Gra.*;

@Getter
@Setter
public class BoardPanel extends JPanel {
    private final Board board;
    private final BoardState state = new BoardState();
    private final BoardPainter painter = new BoardPainter();
    private final BoardController controller;

    private SwingWorker<List<Move>, Void> currentWorker;

    public static final int CAPTURE_INNER_CIRCLE_SIZE = TILE_SIZE * 6 / 8;
    public static final int CAPTURE_INNER_CIRCLE_DISPLACEMENT = TILE_SIZE / 8;
    public static final int MOVE_DOT_DISPLACEMENT = TILE_SIZE * 3 / 8;
    public static final int MOVE_DOT_SIZE = TILE_SIZE / 4;
    public static final int PIECE_MOVE_DISPLACEMENT = TILE_SIZE / 2;
    private int NUMBER_OF_BEST_MOVES = 1;
    private int ENGINE_DEPTH = 18;

    public BoardPanel(Board board) {
        this.board = board;
        this.controller = new BoardController(board, this, state);

        loadFromFenAndUpdate("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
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
                    state.setSelectedSquare(clickedSq);
                    state.setFromSquare(clickedSq);
                    state.setDragX(e.getX());
                    state.setDragY(e.getY());
                }
                else if (state.getSelectedSquare() != null) {
                    controller.tryMove(state.getSelectedSquare(), clickedSq);
                    state.setSelectedSquare(null);
                    state.setFromSquare(null);
                }
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (state.getFromSquare() != null && state.getDragX() != -1) {
                    Square toSquare = getSquareAt(e.getX(), e.getY());
                    if (toSquare != Square.NONE && toSquare != state.getFromSquare()) {
                        controller.tryMove(state.getFromSquare(), toSquare);
                        updateBestMovesAsync(board.getFen());
                        state.setSelectedSquare(null);
                        System.out.println("Move made: " + state.getFromSquare() + " to " + toSquare);
                    }
                }
                state.setFromSquare(null);
                state.setDragX(-1);
                state.setDragY(-1);
                repaint();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (state.getFromSquare() != null) {
                    state.setDragX(e.getX());
                    state.setDragY(e.getY());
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
        painter.paint(g, board, state, this);
    }

    public List<Move> getLegalMovesForSquare(Square square) {
        if (square == null || square == Square.NONE) return List.of();
        Piece piece = board.getPiece(square);
        if (piece == Piece.NONE) return List.of();

        return board.legalMoves().stream()
                .filter(m -> m.getFrom() == square)
                .toList();
    }

    public void loadFromFenAndUpdate(String fen){
        board.loadFromFen(fen);
        if (board.isKingAttacked()) {
            state.setCheckSquare(board.getKingSquare(board.getSideToMove()));
        } else {
            state.setCheckSquare(null);
        }
    }

    public void updateBestMovesAsync(String fenToAnalyze) {
        if (currentWorker != null && !currentWorker.isDone()) {
            currentWorker.cancel(true);
        }

        state.setBestMoves(new ArrayList<>());

        currentWorker = new BestMovesWorker(fenToAnalyze, NUMBER_OF_BEST_MOVES, ENGINE_DEPTH, moves -> {
            state.setBestMoves(moves);
            repaint();
        });

        currentWorker.execute();
    }

    public int getMaterialScoreForSide(Side side) {
        int score = 0;
        for (Square square : Square.values()) {
            Piece piece = board.getPiece(square);
            if (piece != Piece.NONE && piece.getPieceSide() == side) {
                score += getPieceValue(piece);
            }
        }
        return score;
    }

    private int getPieceValue(Piece piece) {
        switch (piece.getPieceType()) {
            case PAWN -> {
                return 1;
            }
            case KNIGHT, BISHOP -> {
                return 3;
            }
            case ROOK -> {
                return 5;
            }
            case QUEEN -> {
                return 9;
            }
            default -> {
                return 0;
            }
        }

    }
}