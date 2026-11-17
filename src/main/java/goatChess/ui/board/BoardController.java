package goatChess.ui.board;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.PieceType;
import com.github.bhlangonijr.chesslib.Rank;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.Gra;
import goatChess.data.Puzzle;
import goatChess.io.CsvParser;
import goatChess.ui.menu.dialog.PuzzleResultDialog;

import javax.swing.*;

/**
 * Obsługuje ruchy użytkownika, przebieg zadań szachowych i animacje ruchów.
 */
public class BoardController {
    private final Board board;
    private final BoardPanel panel;
    private final BoardState state;
    private final Gra parent;

    /**
     * Tworzy kontroler powiązany z planszą i jej komponentami interfejsu.
     *
     * @param board plansza, na której wykonywane są ruchy
     * @param panel panel odświeżany po zmianie stanu planszy
     * @param state współdzielony stan interfejsu planszy
     * @param parent główne okno aplikacji używane do aktualizacji informacji i dialogów
     */
    public BoardController(Board board, BoardPanel panel, BoardState state, Gra parent) {
        this.board = board;
        this.panel = panel;
        this.state = state;
        this.parent = parent;
    }

    /**
     * Próbuje wykonać ruch z pola początkowego na pole docelowe.
     *
     * @param from pole, z którego ma zostać zabrana figura
     * @param to pole, na które ma zostać przesunięta figura
     */
    public void tryMove(Square from, Square to) {
        if (state.getAnimatingMove() != null) return;

        Move move = createMove(from, to);
        if (move == null) return;

        if (!board.legalMoves().contains(move) || handleLegalMove(move)) {
            panel.updateBestMovesAsync(board.getFen());
        }
    }

    /**
     * Tworzy ruch, wyświetlając dialog wyboru figury przy promocji pionka.
     *
     * @param from pole początkowe ruchu
     * @param to pole docelowe ruchu
     * @return utworzony ruch albo {@code null}, jeśli użytkownik anulował promocję
     */
    private Move createMove(Square from, Square to) {
        Piece movingPiece = board.getPiece(from);
        boolean isPromotion = movingPiece.getPieceType() == PieceType.PAWN
                && (to.getRank() == Rank.RANK_8 || to.getRank() == Rank.RANK_1);
        if (!isPromotion) return new Move(from, to);

        PiecePromotionDialog promotionDialog = new PiecePromotionDialog(parent, board.getSideToMove());
        promotionDialog.setVisible(true);
        Piece promotionChoice = promotionDialog.getPromotedPiece();
        return promotionChoice == null ? null : new Move(from, to, promotionChoice);
    }

    /**
     * Wykonuje legalny ruch i rozstrzyga, czy należy obsłużyć go jako ruch zadania.
     *
     * @param move legalny ruch przeznaczony do wykonania
     * @return {@code true}, gdy wykonano zwykły ruch wymagający analizy silnika;
     *         {@code false}, gdy ruch należy do obsługi zadania
     */
    private boolean handleLegalMove(Move move) {
        Puzzle puzzle = state.getCurrentPuzzle();
        boolean isOnPuzzlePath = board.getBackup().size() == state.getPuzzleMoveIndex();
        if (puzzle != null && isOnPuzzlePath && state.getPuzzleMoveIndex() < puzzle.moveSequence().size()) {
            handlePuzzleMove(move, puzzle);
            return false;
        }

        state.getUndoneMoves().clear();
        board.doMove(move);
        updateGameState();
        return true;
    }

    /**
     * Porównuje ruch użytkownika z oczekiwanym ruchem zadania.
     *
     * @param move ruch wykonany przez użytkownika
     * @param puzzle aktualnie rozwiązywane zadanie
     */
    private void handlePuzzleMove(Move move, Puzzle puzzle) {
        Move expectedMove = puzzle.moveSequence().get(state.getPuzzleMoveIndex());
        if (move.equals(expectedMove)) {
            playCorrectPuzzleMove(move, puzzle);
        } else if (!state.isPuzzleResolved()) {
            resolvePuzzleFailure(puzzle);
        } else {
            state.getUndoneMoves().clear();
            board.doMove(move);
            updateGameState();
        }
    }

    /**
     * Wykonuje poprawny ruch zadania i animuje odpowiedź przeciwnika.
     *
     * @param move poprawny ruch użytkownika
     * @param puzzle zadanie zawierające sekwencję rozwiązania
     */
    private void playCorrectPuzzleMove(Move move, Puzzle puzzle) {
        state.getUndoneMoves().clear();
        board.doMove(move);
        state.setPuzzleMoveIndex(state.getPuzzleMoveIndex() + 1);
        updateGameState();

        if (state.getPuzzleMoveIndex() < puzzle.moveSequence().size()) {
            Move opponentMove = puzzle.moveSequence().get(state.getPuzzleMoveIndex());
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
    }

    /**
     * Kończy zadanie po błędnym ruchu i prezentuje poprawne rozwiązanie.
     *
     * @param puzzle zadanie, w którym popełniono błąd
     */
    private void resolvePuzzleFailure(Puzzle puzzle) {
        int pointsLost = calculatePuzzlePoints(puzzle, false);
        state.setScore(Math.max(0, state.getScore() - pointsLost));
        state.setPuzzleResolved(true);
        parent.updateInfoPanel();

        new PuzzleResultDialog(parent, "Błąd",
                "To nie jest najlepszy ruch. Zobacz poprawne rozwiązanie!<br>Tracisz: <b>-" + pointsLost + " pkt</b>.", false)
                .setVisible(true);
        animateRemainingPuzzle(this::showPostPuzzleDialog);
    }

    /**
     * Obsługuje poprawne ukończenie bieżącego zadania i nalicza punkty.
     */
    private void handleSuccess() {
        if (!state.isPuzzleResolved()) {
            int pointsGained = calculatePuzzlePoints(state.getCurrentPuzzle(), true);

            state.setScore(state.getScore() + pointsGained);
            state.setPuzzleResolved(true);
            parent.updateInfoPanel();
            new PuzzleResultDialog(parent, "Brawo!",
                    "Rozwiązałeś zadanie prawidłowo.<br>Zyskujesz: <b>+" + pointsGained + " pkt</b>.", true).setVisible(true);
        }
        showPostPuzzleDialog();
    }

    /**
     * Oblicza zmianę punktów na podstawie rankingu zadania i użytkownika.
     *
     * @param puzzle zadanie, którego poziom trudności wpływa na wynik
     * @param success określa, czy zadanie zostało rozwiązane poprawnie
     * @return liczba punktów do dodania lub odjęcia, zawsze co najmniej 1
     */
    private int calculatePuzzlePoints(Puzzle puzzle, boolean success) {
        int puzzleElo = puzzle.estimatedELORating();
        int userElo = state.getScore();
        double expectedScore = 1.0 / (1.0 + Math.pow(10.0, (puzzleElo - userElo) / 400.0));
        double scoreChange = success ? 1.0 - expectedScore : expectedScore;
        return (int) Math.max(1, Math.round(32 * scoreChange));
    }

    /**
     * Odtwarza animacją wszystkie pozostałe ruchy rozwiązania zadania.
     *
     * @param onComplete działanie uruchamiane po odtworzeniu całej sekwencji;
     *                   może być {@code null}
     */
    public void animateRemainingPuzzle(Runnable onComplete) {
        Puzzle puzzle = state.getCurrentPuzzle();
        if (puzzle == null || state.getPuzzleMoveIndex() >= puzzle.moveSequence().size()) {
            if (onComplete != null) onComplete.run();
            return;
        }

        Move expectedMove = puzzle.moveSequence().get(state.getPuzzleMoveIndex());
        state.setPuzzleMoveIndex(state.getPuzzleMoveIndex() + 1);
        animateMove(expectedMove, false, () -> animateRemainingPuzzle(onComplete));
    }

    /**
     * Wyświetla wybór pomiędzy analizą zakończonego zadania a kolejnym zadaniem.
     */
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
            Puzzle puzzle = CsvParser.loadPuzzleFromFile();
            parent.loadPuzzle(puzzle);
        } else {
            panel.updateBestMovesAsync(board.getFen());
        }
    }

    /**
     * Uruchamia animację pojedynczego ruchu i wykonuje go po jej zakończeniu.
     *
     * @param move ruch przeznaczony do animowania
     * @param updateEngineAfter określa, czy po ruchu uruchomić analizę silnika
     * @param onComplete działanie wykonywane po zakończeniu ruchu;
     *                   może być {@code null}
     */
    public void animateMove(Move move, boolean updateEngineAfter, Runnable onComplete) {
        state.setAnimatingMove(move);
        state.setAnimProgress(0.0);

        Timer timer = new Timer(state.getAnimDelay(), null);
        timer.addActionListener(e -> {
            state.setAnimProgress(state.getAnimProgress() + state.getAnimStep());
            if (state.getAnimProgress() >= 1.0) {
                finishAnimatedMove(timer, move, updateEngineAfter, onComplete);
            } else {
                panel.repaint();
            }
        });
        timer.start();
    }

    /**
     * Finalizuje animację, wykonuje ruch i odświeża powiązane komponenty.
     *
     * @param timer timer sterujący zakończoną animacją
     * @param move ruch wykonywany po animacji
     * @param updateEngineAfter określa, czy uruchomić analizę silnika
     * @param onComplete działanie wykonywane po aktualizacji stanu;
     *                   może być {@code null}
     */
    private void finishAnimatedMove(Timer timer, Move move, boolean updateEngineAfter, Runnable onComplete) {
        timer.stop();
        board.doMove(move);
        state.setAnimatingMove(null);
        state.setAnimProgress(0.0);
        updateGameState();
        panel.repaint();
        if (updateEngineAfter) {
            panel.updateBestMovesAsync(board.getFen());
        }
        if (onComplete != null) onComplete.run();
    }



    /**
     * Aktualizuje informację o szachu oraz panel informacyjny głównego okna.
     */
    private void updateGameState() {
        if (board.isKingAttacked()) {
            state.setCheckSquare(board.getKingSquare(board.getSideToMove()));
        } else {
            state.setCheckSquare(null);
        }
        parent.updateInfoPanel();
    }
}