package goatChess;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.Puzzle;
import goatChess.engine.*;
import goatChess.io.CsvParser;
import goatChess.ui.ColorPalette;
import goatChess.ui.board.BoardPanel;
import goatChess.ui.menu.MenuBar;
import goatChess.ui.menu.dialog.ProfileSelectionDialog;
import lombok.Getter;
import lombok.Setter;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static goatChess.engine.MaiaClient.NUM_MAIA_ENGINES;

/**
 * Główne okno aplikacji Goat Chess oraz koordynator interfejsu gry.
 *
 * <p>Klasa tworzy szachownicę, panele interfejsu, menu i połączenie
 * z silnikiem Stockfish. Udostępnia także operacje związane z prezentacją
 * analizy silnika oraz ładowaniem zadań szachowych.</p>
 */
@Getter
@Setter
public class Gra extends JFrame {
    public static final Map<Piece, Image> pieceImages = new HashMap<>();

    public Board board;
    private BoardPanel boardPanel;
    public static final int BOARD_SIZE = 8;

    //parameters
    private static final boolean GENERATE_PUZZLES = false;
    private static final boolean START_MAIA_ENGINES = true;

    public static StockfishClient stockfish = new StockfishClient();
    public static final int NUM_STOCKFISH_BOTS = 8;
    public static StockfishClient[] puzzleStockfish = new StockfishClient[NUM_STOCKFISH_BOTS];
    public static MaiaInterface[] maiaClients = new MaiaInterface[NUM_MAIA_ENGINES];

    private JLabel infoLabel;
    private JLabel scoreLabel;
    private JPanel enginePanel;
    private JTextArea engineTextArea;
    private String currentProfileName = "Gracz";

    /**
     * Tworzy i konfiguruje główne okno aplikacji, uruchamia silnik Stockfish
     * oraz przygotowuje interfejs użytkownika.
     */
    public Gra() {
        super("Goat Chess");

        configureLookAndFeel();
        stockfish.startEngine();
        loadPiecesImages();
        this.board = new Board();

        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(ColorPalette.TOP_PANEL_BACKGROUND_COLOR);
        add(createTopPanel(), BorderLayout.NORTH);
        add(createBoardPanel(), BorderLayout.CENTER);
        add(createEnginePanel(), BorderLayout.EAST);
        add(createBottomPanel(), BorderLayout.SOUTH);

        setJMenuBar(new MenuBar(this, board));
        configureWindow();
        setVisible(true);

        ProfileSelectionDialog dialog = new ProfileSelectionDialog(null);
        dialog.setVisible(true);

        String profileName = dialog.getSelectedProfile();
        int profileScore = dialog.getSelectedScore();

        if (profileName == null || profileName.trim().isEmpty()) {
            System.exit(0);
        }
        currentProfileName = profileName;
        boardPanel.getState().setScore(profileScore);
        updateInfoPanel();

        if (GENERATE_PUZZLES) {
            generateMultiplePuzzles();
        }
    }

    /**
     * Ustawia systemowy wygląd komponentów Swing.
     *
     * <p>Jeżeli ustawienie wyglądu zakończy się błędem, wyjątek jest
     * wypisywany na standardowe wyjście błędów.</p>
     */
    private static void configureLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    /**
     * Tworzy górny panel zawierający informację o stronie wykonującej ruch
     * oraz aktualną liczbę punktów.
     *
     * @return skonfigurowany panel górny
     */
    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ColorPalette.TOP_PANEL_COLOR),
                BorderFactory.createEmptyBorder(15, 25, 15, 25)
        ));

        infoLabel = new JLabel("Ruch: Białe");
        infoLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        infoLabel.setForeground(ColorPalette.TOP_PANEL_FOREGROUND_COLOR);
        infoLabel.setIcon(UIManager.getIcon("Tree.leafIcon"));

        scoreLabel = new JLabel("Punkty: 1000");
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        scoreLabel.setForeground(ColorPalette.TOP_PANEL_POINTS_COLOR_S);

        topPanel.add(infoLabel, BorderLayout.WEST);
        topPanel.add(scoreLabel, BorderLayout.EAST);
        return topPanel;
    }

    /**
     * Tworzy panel zawierający szachownicę i umieszcza go w elastycznym
     * kontenerze korzystającym z układu {@link GridBagLayout}.
     *
     * @return panel opakowujący szachownicę
     */
    private JPanel createBoardPanel() {
        this.boardPanel = new BoardPanel(board, this);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.fill = GridBagConstraints.BOTH;
        JPanel boardWrapper = new JPanel(new GridBagLayout());
        boardWrapper.setBackground(ColorPalette.TOP_PANEL_BACKGROUND_COLOR);
        boardWrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        boardWrapper.add(boardPanel, constraints);
        return boardWrapper;
    }

    /**
     * Tworzy panel wyświetlający analizę silnika Stockfish.
     *
     * @return skonfigurowany panel analizy silnika, początkowo niewidoczny
     */
    private JPanel createEnginePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(300, 0));
        panel.setBackground(ColorPalette.TOP_PANEL_BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 0, 10, 15),
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(ColorPalette.TOP_PANEL_COLOR),
                        "Analiza Stockfish",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 14),
                        ColorPalette.ENGINE_COLOR
                )
        ));

        engineTextArea = new JTextArea();
        engineTextArea.setEditable(false);
        engineTextArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        engineTextArea.setBackground(ColorPalette.ENGINE_BACKGORUND_COLOR);
        engineTextArea.setForeground(ColorPalette.ENGINE_FOREGROUND_COLOR);
        engineTextArea.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(engineTextArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.setVisible(false);
        enginePanel = panel;
        return panel;
    }

    /**
     * Tworzy dolny panel z przyciskiem ładowania następnego zadania.
     *
     * @return skonfigurowany panel dolny
     */
    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(ColorPalette.TOP_PANEL_BACKGROUND_COLOR);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 25, 10));

        JButton nextPuzzleBtn = new JButton("Następne zadanie");
        nextPuzzleBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nextPuzzleBtn.setBackground(ColorPalette.BUTTON_COLOR);
        nextPuzzleBtn.setForeground(Color.BLACK);
        nextPuzzleBtn.setFocusPainted(false);
        nextPuzzleBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        nextPuzzleBtn.setPreferredSize(new Dimension(220, 45));
        nextPuzzleBtn.addActionListener(e -> loadPuzzle(CsvParser.loadPuzzleFromFile()));

        bottomPanel.add(nextPuzzleBtn);
        return bottomPanel;
    }

    /**
     * Ustawia rozmiar, minimalny rozmiar, położenie i operację zamknięcia okna.
     */
    private void configureWindow() {
        pack();
        setSize(850, 850);
        setMinimumSize(new Dimension(650, 700));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    /**
     * Odświeża informację o stronie wykonującej ruch oraz wyświetlany wynik
     * profilu użytkownika.
     */
    public void updateInfoPanel() {
        Side side = board.getSideToMove();
        infoLabel.setText("Ruch: " + (side == Side.WHITE ? "Białe" : "Czarne"));

        int score = boardPanel.getState().getScore();

        goatChess.io.ProfileManager.updateProfile(currentProfileName, score);

        scoreLabel.setText("Punkty: " + score);
        if (score > 1000) {
            scoreLabel.setForeground(ColorPalette.TOP_PANEL_POINTS_COLOR_G);
        } else if (score < 1000) {
            scoreLabel.setForeground(ColorPalette.TOP_PANEL_POINTS_COLOR_R);
        } else {
            scoreLabel.setForeground(ColorPalette.TOP_PANEL_POINTS_COLOR_S);
        }
    }

    /**
     * Przełącza widoczność panelu analizy silnika i odświeża układ okna.
     */
    public void toggleEnginePanel() {
        enginePanel.setVisible(!enginePanel.isVisible());
        revalidate();
        repaint();
    }

    /**
     * Sprawdza, czy panel analizy silnika jest aktualnie widoczny.
     *
     * @return {@code true}, gdy panel istnieje i jest widoczny;
     *         w przeciwnym razie {@code false}
     */
    public boolean isEnginePanelVisible() {
        return enginePanel != null && enginePanel.isVisible();
    }

    /**
     * Wyświetla w panelu analizę ruchów zwróconą przez silnik.
     *
     * @param infos lista informacji o ruchach; każdy element może zawierać
     *              ruch oraz jego ocenę w centypionach, a element pusty jest pomijany
     */
    public void updateEnginePanel(java.util.List<goatChess.data.MoveInfo> infos) {
        if (!isEnginePanelVisible()) return;
        StringBuilder sb = new StringBuilder();
        sb.append("Głębokość: ").append(boardPanel.getENGINE_DEPTH()).append("\n");
        sb.append("====================\n\n");

        for (int i = 0; i < infos.size(); i++) {
            goatChess.data.MoveInfo info = infos.get(i);
            if (info != null && info.move() != null) {
                String humanMove = fixNotation(board, info.move());
                String scoreStr = formatEngineEval(info.score());

                sb.append(i + 1).append(". ")
                        .append(humanMove).append(" ")
                        .append("[").append(scoreStr).append("]")
                        .append("\n");
            }
        }
        engineTextArea.setText(sb.toString());
    }


    /**
     * Formatuje ocenę silnika do postaci wyniku pozycyjnego albo mata.
     *
     * @param eval ocena pozycji zwrócona przez silnik, wyrażona w centypionach
     *             lub w specjalnym zakresie wartości oznaczającym mata
     * @return tekstowa reprezentacja oceny, na przykład {@code "0.35"}
     *         dla oceny pozycyjnej albo {@code "#3"} dla mata
     */
    public static String formatEngineEval(int eval) {
        if (eval > Integer.MAX_VALUE - 1000) {
            int movesToMate = Integer.MAX_VALUE - eval;
            return "#" + Math.max(1,movesToMate);
        } else if (eval < Integer.MIN_VALUE + 1000) {
            int movesToMate = Integer.MIN_VALUE +eval;
            return "#" + Math.max(1,movesToMate);
        } else {
            return String.format("%.2f", eval / 100.0);
        }
    }

    /**
     * Zamienia ruch biblioteki chesslib na uproszczoną notację szachową
     * używaną w panelu analizy.
     *
     * @param board aktualna pozycja szachowa, potrzebna do rozpoznania figury
     *              i możliwych konfliktów notacji
     * @param move ruch, który ma zostać zapisany w notacji
     * @return tekst ruchu w uproszczonej notacji algebraicznej albo pusty tekst,
     *         gdy parametr {@code move} ma wartość {@code null}
     */
    public static String fixNotation(Board board, Move move) {
        if (move == null) return "";

        Piece piece = board.getPiece(move.getFrom());
        if (piece == Piece.NONE) {
            return move.toString();
        }

        String pieceLetter = "";
        boolean isPawn = false;

        switch (piece.getPieceType()) {
            case KNIGHT: pieceLetter = "N"; break;
            case BISHOP: pieceLetter = "B"; break;
            case ROOK:   pieceLetter = "R"; break;
            case QUEEN:  pieceLetter = "Q"; break;
            case KING:   pieceLetter = "K"; break;
            case PAWN:
                isPawn = true;
                pieceLetter = "";
                break;
            default: break;
        }

        String fromStr = move.getFrom().toString().toLowerCase();
        String toStr = move.getTo().toString().toLowerCase();

        boolean needDisambiguation = false;
        java.util.List<Move> legalMoves = board.legalMoves();
        for (Move m : legalMoves) {
            if (!m.equals(move) && m.getTo().equals(move.getTo())) {
                Piece otherPiece = board.getPiece(m.getFrom());
                if (otherPiece != null && otherPiece.getPieceType() == piece.getPieceType()) {
                    needDisambiguation = true;
                    break;
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append(pieceLetter);

        if (isPawn) {
            if (board.getPiece(move.getTo()) != Piece.NONE || move.getFrom().getFile() != move.getTo().getFile()) {
                sb.append(fromStr.charAt(0)).append("x");
            }
            sb.append(toStr);
        } else {
            if (needDisambiguation) {
                sb.append(fromStr);
            }
            sb.append(toStr);
        }

        return sb.toString();
    }
    /**
     * Uruchamia domyślną generację zadań szachowych z użyciem jednego
     * pomocniczego silnika Stockfish.
     */
    public static void generateMultiplePuzzles() {
        if (START_MAIA_ENGINES) {
            startMaiaEngines();
        }
        for (int i = 0; i < 1; i++) {
            puzzleStockfish[i] = new StockfishClient();
            puzzleStockfish[i].startEngine();
            new PuzzleWorker(puzzleStockfish[i], 1000).execute();
        }
    }

    /**
     * Uruchamia równoległą generację określonej liczby zadań szachowych
     * z w pełni losowych pozycji.
     *
     * @param threadCount maksymalna liczba używanych silników i zadań roboczych;
     *                    wartość jest ograniczana do liczby dostępnych klientów
     * @param puzzleCount całkowita liczba zadań do wygenerowania
     */
    public static void generateMultiplePuzzles(int threadCount, int puzzleCount) {
        generateMultiplePuzzles(threadCount, puzzleCount, null, CustomPositionGenerator.EndgamePreset.NONE);
    }

    /**
     * Uruchamia równoległą generację określonej liczby zadań szachowych
     * z zadanym zestawem figur albo presetem końcówki.
     *
     * @param threadCount maksymalna liczba używanych silników i zadań roboczych;
     *                    wartość jest ograniczana do liczby dostępnych klientów
     * @param puzzleCount całkowita liczba zadań do wygenerowania
     * @param customConfig własny zestaw figur (bez królów) albo {@code null}, gdy pozycje mają być losowe
     * @param preset preset końcówki; ma pierwszeństwo przed {@code customConfig}
     */
    public static void generateMultiplePuzzles(int threadCount, int puzzleCount, Map<Piece, Integer> customConfig, CustomPositionGenerator.EndgamePreset preset) {
        if (START_MAIA_ENGINES) {
            startMaiaEngines();
        }

        int actualThreads = Math.min(threadCount, puzzleStockfish.length);
        int basePuzzlesPerThread = puzzleCount / actualThreads;
        int remainder = puzzleCount % actualThreads;

        for (int i = 0; i < actualThreads; i++) {
            puzzleStockfish[i] = new StockfishClient();
            puzzleStockfish[i].startEngine();

            int countForThisThread = basePuzzlesPerThread + (i < remainder ? 1 : 0);
            if (countForThisThread > 0) {
                new PuzzleWorker(puzzleStockfish[i], countForThisThread, customConfig, preset).execute();
            }
        }
    }

    /**
     * Tworzy klientów silnika Maia dla kolejnych poziomów rankingowych.
     */
    private static void startMaiaEngines() {
        for (int i = 0; i < NUM_MAIA_ENGINES; i++) {
            int rating = 600 + (i * 100);
            maiaClients[i] = new MaiaClientProxy(rating);
        }
    }

    /**
     * Uruchamia tworzenie głównego okna na wątku obsługi zdarzeń Swing.
     *
     * @param args argumenty przekazane do programu z wiersza poleceń;
     *             nie są używane
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Gra::new);
    }

    /**
     * Ładuje obrazy wszystkich białych i czarnych figur z zasobów aplikacji
     * i zapisuje je w mapie używanej przez interfejs.
     */
    private static void loadPiecesImages() {
        try {
            String[] pieces = {"wp", "bp", "wr", "br", "wn", "bn", "wb", "bb", "wq", "bq", "wk", "bk"};
            Piece[] pieceEnums = {Piece.WHITE_PAWN, Piece.BLACK_PAWN, Piece.WHITE_ROOK, Piece.BLACK_ROOK,
                    Piece.WHITE_KNIGHT, Piece.BLACK_KNIGHT, Piece.WHITE_BISHOP, Piece.BLACK_BISHOP,
                    Piece.WHITE_QUEEN, Piece.BLACK_QUEEN, Piece.WHITE_KING, Piece.BLACK_KING};
            for (int i = 0; i < pieces.length; i++) {
                pieceImages.put(pieceEnums[i], ImageIO.read(Objects.requireNonNull(
                        Gra.class.getResourceAsStream("/alt_images/" + pieces[i] + ".png"))));
            }
        } catch (IOException e) {
            System.out.println("Could not load piece images. Make sure the images are available in the resources folder.");
        }
    }

    /**
     * Ładuje zadanie do panelu szachownicy i resetuje stan rozwiązywania.
     *
     * @param puzzle zadanie zawierające pozycję początkową w formacie FEN
     *               oraz dane potrzebne do jego rozwiązania
     */
    public void loadPuzzle(Puzzle puzzle) {
        this.boardPanel.getState().setSelectedSquare(null);
        this.boardPanel.getState().setCheckSquare(null);
        this.boardPanel.getState().setBestMoves(null);

        this.boardPanel.getState().setPuzzleMoveIndex(0);
        this.boardPanel.getState().getUndoneMoves().clear();
        this.boardPanel.getState().setPuzzleResolved(false);

        this.boardPanel.getState().setCurrentPuzzle(puzzle);
        this.boardPanel.loadFromFenAndUpdate(puzzle.FEN());
        updateInfoPanel();
        this.boardPanel.updateBestMovesAsync();
        this.boardPanel.repaint();
    }
}