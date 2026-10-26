package goatChess.ui.board;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.Rank;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;

import javax.swing.*;
import java.util.List;

public class BoardController {
    private final Board board;
    private final BoardPanel panel;
    private final BoardState state;
    private final goatChess.Gra parent;

    public BoardController(Board board, BoardPanel panel, BoardState state, goatChess.Gra parent) {
        this.board = board;
        this.panel = panel;
        this.state = state;
        this.parent = parent;
    }

    public void tryMove(Square from, Square to) {
        if (state.getAnimatingMove() != null) return;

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
            boolean isOnPath = (board.getBackup().size() == state.getPuzzleMoveIndex());

            if (state.getCurrentPuzzle() != null && isOnPath && state.getPuzzleMoveIndex() < state.getCurrentPuzzle().moveSequence().size()) {
                Move expectedMove = state.getCurrentPuzzle().moveSequence().get(state.getPuzzleMoveIndex());

                if (move.equals(expectedMove)) {
                    state.getUndoneMoves().clear();
                    board.doMove(move);
                    state.setPuzzleMoveIndex(state.getPuzzleMoveIndex() + 1);
                    updateGameState();

                    if (state.getPuzzleMoveIndex() < state.getCurrentPuzzle().moveSequence().size()) {
                        Move opponentMove = state.getCurrentPuzzle().moveSequence().get(state.getPuzzleMoveIndex());
                        state.setPuzzleMoveIndex(state.getPuzzleMoveIndex() + 1);
                        animateMove(opponentMove, false, () -> {
                            if (state.getPuzzleMoveIndex() >= state.getCurrentPuzzle().moveSequence().size()) {
                                handleSuccess();
                            } else {
                                panel.updateBestMovesAsync(board.getFen());
                            }
                        });
                    } else {
                        handleSuccess();
                    }
                    return;
                } else {
                    if (!state.isPuzzleResolved()) {
                        int puzzleElo = state.getCurrentPuzzle().estimatedELORating();
                        int userElo = state.getScore();
                        double expectedScore = 1.0 / (1.0 + Math.pow(10.0, (puzzleElo - userElo) / 400.0));
                        int pointsLost = (int) Math.max(1, Math.round(32 * expectedScore));

                        state.setScore(Math.max(0, state.getScore() - pointsLost));
                        state.setPuzzleResolved(true);
                        parent.updateInfoPanel();

                        new goatChess.ui.menu.dialog.PuzzleResultDialog(parent, "Błąd",
                                "To nie jest najlepszy ruch. Zobacz poprawne rozwiązanie!<br>Tracisz: <b>-" + pointsLost + " pkt</b>.", false).setVisible(true);

                        animateRemainingPuzzle(() -> showPostPuzzleDialog());
                    } else {
                        state.getUndoneMoves().clear();
                        board.doMove(move);
                        updateGameState();
                    }
                    return;
                }
            } else {
                state.getUndoneMoves().clear();
                board.doMove(move);
                updateGameState();
            }
        }
        panel.updateBestMovesAsync(board.getFen());
    }

    private void handleSuccess() {
        if (!state.isPuzzleResolved()) {
            int puzzleElo = state.getCurrentPuzzle().estimatedELORating();
            int userElo = state.getScore();
            double expectedScore = 1.0 / (1.0 + Math.pow(10.0, (puzzleElo - userElo) / 400.0));
            int pointsGained = (int) Math.max(1, Math.round(32 * (1.0 - expectedScore)));

            state.setScore(state.getScore() + pointsGained);
            state.setPuzzleResolved(true);
            parent.updateInfoPanel();
            new goatChess.ui.menu.dialog.PuzzleResultDialog(parent, "Brawo!",
                    "Rozwiązałeś zadanie prawidłowo.<br>Zyskujesz: <b>+" + pointsGained + " pkt</b>.", true).setVisible(true);
        }
        showPostPuzzleDialog();
    }

    public void animateRemainingPuzzle(Runnable onComplete) {
        if (state.getCurrentPuzzle() != null && state.getPuzzleMoveIndex() < state.getCurrentPuzzle().moveSequence().size()) {
            Move expectedMove = state.getCurrentPuzzle().moveSequence().get(state.getPuzzleMoveIndex());
            state.setPuzzleMoveIndex(state.getPuzzleMoveIndex() + 1);
            animateMove(expectedMove, false, () -> {
                animateRemainingPuzzle(onComplete);
            });
        } else {
            if (onComplete != null) {
                onComplete.run();
            }
        }
    }

    public void showPostPuzzleDialog() {
        Object[] options = {"Analiza", "Następne zadanie"};
        int choice = JOptionPane.showOptionDialog(parent,
                "Zadanie zakończone. Co chcesz zrobić dalej?",
                "Koniec zadania",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[1]);

        if (choice == 1) {
            goatChess.data.Puzzle puzzle = goatChess.io.CsvParser.loadPuzzleFromFile();
            parent.loadPuzzle(puzzle);
        } else {
            panel.updateBestMovesAsync(board.getFen());
        }
    }

    public void animateMove(Move move, boolean updateEngineAfter, Runnable onComplete) {
        state.setAnimatingMove(move);
        state.setAnimProgress(0.0);

        Timer timer = new Timer(state.getAnimDelay(), null);
        timer.addActionListener(e -> {
            state.setAnimProgress(state.getAnimProgress() + state.getAnimStep());
            if (state.getAnimProgress() >= 1.0) {
                timer.stop();
                board.doMove(move);
                state.setAnimatingMove(null);
                state.setAnimProgress(0.0);
                updateGameState();
                panel.repaint();
                if (updateEngineAfter) {
                    panel.updateBestMovesAsync(board.getFen());
                }
                if (onComplete != null) {
                    onComplete.run();
                }
            } else {
                panel.repaint();
            }
        });
        timer.start();
    }
    public void animateMove(Move move, boolean updateEngineAfter) {
        animateMove(move, updateEngineAfter, null);
    }

    private void updateGameState() {
        if (board.isKingAttacked()) {
            state.setCheckSquare(board.getKingSquare(board.getSideToMove()));
        } else {
            state.setCheckSquare(null);
        }
        parent.updateInfoPanel();
    }
}