package goatChess.ui.board;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.Gra;
import lombok.Getter;
import lombok.Setter;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

import static goatChess.Gra.BOARD_SIZE;

/**
 * Główny komponent Swing prezentujący planszę i obsługujący interakcję użytkownika.
 *
 * <p>Panel łączy dane planszy, stan widoku, obsługę ruchów oraz asynchroniczną
 * analizę najlepszych ruchów przez silnik szachowy.</p>
 */
@Getter @Setter
public class BoardPanel extends JPanel {
    private final Board board;
    private final BoardState state = new BoardState();
    private final BoardPainter painter = new BoardPainter();
    private final BoardController controller;
    private BestMovesWorker currentWorker;

    private int NUMBER_OF_BEST_MOVES = 1;
    private int ENGINE_DEPTH = 18;
    private Timer engineUpdateTimer;

    /**
     * Tworzy panel planszy i konfiguruje obsługę klawiatury oraz myszy.
     *
     * @param board plansza zawierająca aktualną pozycję szachową
     * @param parent główne okno aplikacji używane przez kontroler planszy
     */
    public BoardPanel(Board board, Gra parent) {
        this.board = board;
        this.controller = new BoardController(board, this, state, parent);
        loadFromFenAndUpdate("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");

        setMinimumSize(new Dimension(400, 400));
        
        InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "undoMove");
        am.put("undoMove", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (state.getAnimatingMove() != null) return;

                if (!board.getBackup().isEmpty()) {
                    boolean wasOnPath = (board.getBackup().size() == state.getPuzzleMoveIndex());
                    @SuppressWarnings("DataFlowIssue")
                    Move lastMove = board.getBackup().peek().getMove();
                    assert lastMove != null : "Last move should not be null when undoing a move.";

                    board.undoMove();
                    state.getUndoneMoves().push(lastMove);

                    // Zmniejszamy index tylko wtedy, gdy cofamy oryginalny ruch z zadania
                    if (state.getCurrentPuzzle() != null && wasOnPath && state.getPuzzleMoveIndex() > 0) {
                        state.setPuzzleMoveIndex(state.getPuzzleMoveIndex() - 1);
                    }

                    state.setCheckSquare(board.isKingAttacked() ? board.getKingSquare(board.getSideToMove()) : null);
                    parent.updateInfoPanel();
                    repaint();
                    updateBestMovesAsync();
                }
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "forwardMove");
        am.put("forwardMove", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (state.getAnimatingMove() != null) return;

                boolean hasUndoneMoves = !state.getUndoneMoves().isEmpty();
                boolean isOnPath = (board.getBackup().size() == state.getPuzzleMoveIndex());
                boolean hasPuzzleMoves = state.getCurrentPuzzle() != null && state.getPuzzleMoveIndex() < state.getCurrentPuzzle().moveSequence().size();

                if (!hasUndoneMoves && !(hasPuzzleMoves && isOnPath)) {
                    return;
                }

                if (hasUndoneMoves) {
                    Move redoMove = state.getUndoneMoves().pop();
                    if (board.legalMoves().contains(redoMove)) {
                        if (isOnPath && hasPuzzleMoves) {
                            Move expectedMove = state.getCurrentPuzzle().moveSequence().get(state.getPuzzleMoveIndex());
                            if (redoMove.equals(expectedMove)) {
                                state.setPuzzleMoveIndex(state.getPuzzleMoveIndex() + 1);
                            }
                        }

                        // Zamiast zwykłej animacji sprawdzamy, czy to był ostatni ruch zadania
                        controller.animateMove(redoMove, false, () -> {
                            updateBestMovesAsync();
                            if (state.getCurrentPuzzle() != null && isOnPath && state.getPuzzleMoveIndex() == state.getCurrentPuzzle().moveSequence().size() && state.getUndoneMoves().isEmpty()) {
                                controller.showPostPuzzleDialog();
                            }
                        });
                    } else {
                        state.getUndoneMoves().clear();
                    }
                } else //noinspection ConstantValue
                    if (hasPuzzleMoves && isOnPath) {
                    state.setPuzzleResolved(true);

                    Move expectedMove = state.getCurrentPuzzle().moveSequence().get(state.getPuzzleMoveIndex());
                    state.setPuzzleMoveIndex(state.getPuzzleMoveIndex() + 1);

                    controller.animateMove(expectedMove, false, () -> {
                        if (state.getPuzzleMoveIndex() < state.getCurrentPuzzle().moveSequence().size()) {
                            Move oppMove = state.getCurrentPuzzle().moveSequence().get(state.getPuzzleMoveIndex());
                            state.setPuzzleMoveIndex(state.getPuzzleMoveIndex() + 1);
                            controller.animateMove(oppMove, false, () -> {
                                updateBestMovesAsync();
                                // Okienko, jeśli odpowiedź komputera kończy zadanie
                                if (state.getPuzzleMoveIndex() == state.getCurrentPuzzle().moveSequence().size()) {
                                    controller.showPostPuzzleDialog();
                                }
                            });
                        } else {
                            updateBestMovesAsync();
                            // Okienko, jeśli ruch gracza kończy zadanie
                            controller.showPostPuzzleDialog();
                        }
                    });
                }
            }
        });

        // ======== OBSŁUGA MYSZKI I PRZECIĄGANIA ========
        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Square clickedSq = getSquareAt(e.getX(), e.getY());
                if (clickedSq == Square.NONE || state.getAnimatingMove() != null) return;

                Piece clickedPiece = board.getPiece(clickedSq);
                Side sideToMove = board.getSideToMove();

                // Sprawdzenie, czy możemy grać na wolno (Piaskownica)
                boolean isPlayerTurn = true;
                if (state.getCurrentPuzzle() != null) {
                    boolean isOnPath = (board.getBackup().size() == state.getPuzzleMoveIndex());
                    if (isOnPath && state.getPuzzleMoveIndex() < state.getCurrentPuzzle().moveSequence().size()) {
                        if (state.getPuzzleMoveIndex() % 2 != 0) {
                            isPlayerTurn = false; // Tura komputera, zakaz ruchu
                        }
                    }
                    // Jeśli nie jest na ścieżce, isPlayerTurn pozostaje TRUE i zezwala na wszystko
                }

                if (state.getSelectedSquare() != null) {
                    boolean isLegalDest = false;
                    for (Move m : getLegalMovesForSquare(state.getSelectedSquare())) {
                        if (m.getTo() == clickedSq) {
                            isLegalDest = true;
                            break;
                        }
                    }
                    if (isLegalDest) {
                        controller.tryMove(state.getSelectedSquare(), clickedSq);
                        state.setSelectedSquare(null);
                        state.setFromSquare(null);
                        state.setDragX(-1);
                        state.setDragY(-1);
                        repaint();
                        return;
                    }
                }

                if (clickedPiece != Piece.NONE && clickedPiece.getPieceSide() == sideToMove && isPlayerTurn) {
                    if (!getLegalMovesForSquare(clickedSq).isEmpty()) {
                        state.setSelectedSquare(clickedSq);
                        state.setFromSquare(clickedSq);
                        state.setDragX(e.getX());
                        state.setDragY(e.getY());
                    } else {
                        state.setSelectedSquare(null);
                        state.setFromSquare(null);
                    }
                } else {
                    state.setSelectedSquare(null);
                    state.setFromSquare(null);
                }
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (state.getFromSquare() != null && state.getDragX() != -1 && state.getAnimatingMove() == null) {
                    Square toSquare = getSquareAt(e.getX(), e.getY());

                    // Upewniamy się, że nie odłożyliśmy figury na to samo miejsce
                    if (toSquare != Square.NONE && toSquare != state.getFromSquare()) {
                        boolean isLegalDest = false;
                        for (Move m : getLegalMovesForSquare(state.getFromSquare())) {
                            if (m.getTo() == toSquare) {
                                isLegalDest = true;
                                break;
                            }
                        }

                        if (isLegalDest) {
                            controller.tryMove(state.getFromSquare(), toSquare);
                            state.setSelectedSquare(null); // Zdejmujemy podświetlenie po udanym przeciągnięciu
                        }
                    }
                }

                // Resetujemy parametry przeciągania
                state.setFromSquare(null);
                state.setDragX(-1);
                state.setDragY(-1);
                repaint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                // Odpowiada za płynne poruszanie ikoną figury wraz z kursorem
                if (state.getFromSquare() != null) {
                    state.setDragX(e.getX());
                    state.setDragY(e.getY());
                    repaint();
                }
            }
        };

        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    /**
     * Oblicza rozmiar kwadratowego pola tak, aby plansza mieściła się w panelu.
     *
     * @return długość boku pola planszy w pikselach
     */
    public int getTileSize() {
        return Math.min(getWidth(), getHeight()) / BOARD_SIZE;
    }

    /**
     * Zamienia współrzędne myszy na pole szachowe, uwzględniając obrót planszy.
     *
     * @param x współrzędna X względem lewego brzegu panelu
     * @param y współrzędna Y względem górnego brzegu panelu
     * @return pole odpowiadające współrzędnym albo {@link Square#NONE}, gdy punkt
     *         znajduje się poza planszą
     */
    private Square getSquareAt(int x, int y) {
        int tileSize = getTileSize();
        int fileIndex = x / tileSize;
        int rankIndex = y / tileSize;

        if (fileIndex < 0 || fileIndex > BOARD_SIZE - 1 || rankIndex < 0 || rankIndex > BOARD_SIZE - 1) {
            return Square.NONE;
        }
        if (state.isFlipped()) {
            fileIndex = 7 - fileIndex;
            rankIndex = 7 - rankIndex;
        }

        int index = (BOARD_SIZE - 1 - rankIndex) * BOARD_SIZE + fileIndex;
        return Square.squareAt(index);
    }

    /**
     * Rysuje panel oraz jego zawartość szachową.
     *
     * @param g kontekst graficzny przekazany przez mechanizm Swing
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        painter.paint(g, board, state, this, getTileSize());
    }

    /**
     * Pobiera legalne ruchy wychodzące z podanego pola.
     *
     * @param square pole, z którego mają rozpoczynać się ruchy
     * @return lista legalnych ruchów z pola; pusta lista dla pola pustego,
     *         nieprawidłowego lub bez legalnych ruchów
     */
    public List<Move> getLegalMovesForSquare(Square square) {
        if (square == null || square == Square.NONE) return List.of();
        Piece piece = board.getPiece(square);
        if (piece == Piece.NONE) return List.of();
        return board.legalMoves().stream()
                .filter(m -> m.getFrom() == square)
                .toList();
    }

    /**
     * Wczytuje pozycję FEN i aktualizuje obrót oraz oznaczenie szacha.
     *
     * @param fen zapis pozycji szachowej w formacie FEN
     */
    public void loadFromFenAndUpdate(String fen) {
        board.loadFromFen(fen);
        state.setFlipped(board.getSideToMove() == Side.BLACK); // Obrót jeśli grają czarne
        if (board.isKingAttacked()) {
            state.setCheckSquare(board.getKingSquare(board.getSideToMove()));
        } else {
            state.setCheckSquare(null);
        }
    }

    /**
     * Zleca odroczoną analizę pozycji, resetując licznik opóźnienia debounce.
     *
     * @param fenToAnalyze pozycja FEN przeznaczona do analizy po upływie opóźnienia
     */
    public void updateBestMovesAsync() {
        // Debouncing: jeśli timer już odlicza, to resetujemy go od nowa.
        // Silnik wystartuje dopiero, gdy użytkownik przestanie szybko zmieniać pozycję na planszy.
        if (engineUpdateTimer == null) {
            engineUpdateTimer = new Timer(250, e -> startEngineAnalysis(board.getFen()));
            engineUpdateTimer.setRepeats(false);
        }
        engineUpdateTimer.restart();
    }

    /**
     * Uruchamia analizę silnika dla wskazanej pozycji i aktualizuje podpowiedzi.
     *
     * @param fenToAnalyze pozycja FEN przekazywana do workera silnika
     */
    private void startEngineAnalysis(String fenToAnalyze) {
        if (currentWorker != null && !currentWorker.isDone()) {
            // Zamiast niszczyć wątek (i potok), prosimy silnik o łagodne przerwanie pracy
            goatChess.Gra.stockfish.stopSearch();
            // Przez to używamy 'false', żeby nie rzucać brutalnego Thread.interrupt()
            currentWorker.cancel(false);
        }

        state.setBestMoves(new java.util.ArrayList<>());

        currentWorker = new BestMovesWorker(fenToAnalyze, NUMBER_OF_BEST_MOVES, ENGINE_DEPTH, infos -> {
            java.util.List<Move> justMoves = infos.stream()
                    .map(goatChess.data.MoveInfo::move)
                    .toList();

            state.setBestMoves(justMoves);
            repaint();

            java.awt.Window parentWindow = SwingUtilities.getWindowAncestor(this);
            if (parentWindow instanceof goatChess.Gra graParent) {
                graParent.updateEnginePanel(infos);
            }
        });

        currentWorker.execute();
    }}