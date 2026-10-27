package goatChess;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.Side;
import goatChess.data.Puzzle;
import goatChess.engine.MaiaClient;
import goatChess.engine.MaiaClientProxy;
import goatChess.engine.PuzzleWorker;
import goatChess.engine.StockfishClient;
import goatChess.ui.board.BoardPanel;
import goatChess.ui.menu.PasekMenu;
import goatChess.io.CsvParser;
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

@Getter
@Setter
public class Gra extends JFrame {
    public static final Map<Piece, Image> pieceImages = new HashMap<>();
    public Board board;
    private BoardPanel boardPanel;
    public static final int BOARD_SIZE = 8;

    //parameters
    private final boolean GENERATE_PUZZLES = true;
    private static final boolean START_MAIA_ENGINES = true;

    public static StockfishClient stockfish = new StockfishClient();
    public static final int NUM_STOCKFISH_BOTS = 8;
    public static StockfishClient[] puzzleStockfish = new StockfishClient[NUM_STOCKFISH_BOTS];
    public static MaiaClientProxy[] maiaClients = new MaiaClientProxy[NUM_MAIA_ENGINES];

    private JLabel infoLabel;
    private JLabel scoreLabel;
    private JPanel enginePanel;
    private JTextArea engineTextArea;

    public Gra() {
//TODO refaktorzacja
        super("Goat Chess");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        stockfish.startEngine();
        loadPiecesImages();
        this.board = new Board();

        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 245, 250));

        // ================= GÓRNY PANEL (Informacje) =================
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)), // Kreska na dole
                BorderFactory.createEmptyBorder(15, 25, 15, 25)
        ));

        infoLabel = new JLabel("Ruch: Białe");
        infoLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        infoLabel.setForeground(new Color(50, 50, 50));
        infoLabel.setIcon(UIManager.getIcon("Tree.leafIcon"));

        scoreLabel = new JLabel("Punkty: 1000");
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        scoreLabel.setForeground(new Color(39, 174, 96));

        topPanel.add(infoLabel, BorderLayout.WEST);
        topPanel.add(scoreLabel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);


        // ================= ŚRODEK (Szachownica) =================
        this.boardPanel = new BoardPanel(board, this);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.fill = GridBagConstraints.BOTH;
        JPanel boardWrapper = new JPanel(new GridBagLayout());
        boardWrapper.setBackground(new Color(245, 245, 250));
        boardWrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        boardWrapper.add(boardPanel, constraints);
        add(boardWrapper, BorderLayout.CENTER);


        // ================= PRAWY PANEL (Silnik) =================
        enginePanel = new JPanel(new BorderLayout());
        enginePanel.setPreferredSize(new Dimension(300, 0));
        enginePanel.setBackground(new Color(245, 245, 250));
        enginePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 0, 10, 15),
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(200, 200, 200)),
                        "Analiza Stockfish",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 14),
                        new Color(100, 100, 100)
                )
        ));

        engineTextArea = new JTextArea();
        engineTextArea.setEditable(false);
        engineTextArea.setFont(new Font("Consolas", Font.PLAIN, 14)); // Font terminalowy
        engineTextArea.setBackground(new Color(40, 44, 52)); // Ciemne tło (styl IDE)
        engineTextArea.setForeground(new Color(171, 178, 191)); // Jasnoszary tekst
        engineTextArea.setMargin(new Insets(10, 10, 10, 10));

        // Ukrycie standardowej ramki ScrollPane, aby lepiej łączyła się z ciemnym tłem
        JScrollPane scrollPane = new JScrollPane(engineTextArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        enginePanel.add(scrollPane, BorderLayout.CENTER);
        add(enginePanel, BorderLayout.EAST);
        enginePanel.setVisible(false); // Na starcie ukryte


        // ================= DOLNY PANEL (Guziki) =================
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setBackground(new Color(245, 245, 250));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 25, 10));

        JButton nextPuzzleBtn = new JButton("Następne zadanie");
        nextPuzzleBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nextPuzzleBtn.setBackground(new Color(41, 128, 185));
        nextPuzzleBtn.setForeground(Color.BLACK);
        nextPuzzleBtn.setFocusPainted(false);
        nextPuzzleBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        nextPuzzleBtn.setPreferredSize(new Dimension(220, 45));

        nextPuzzleBtn.addActionListener(e -> {
            Puzzle puzzle = CsvParser.loadPuzzleFromFile();
            loadPuzzle(puzzle);
        });

        bottomPanel.add(nextPuzzleBtn);
        add(bottomPanel, BorderLayout.SOUTH);


        // ================= FINALIZACJA OKNA =================
        this.setJMenuBar(new PasekMenu(this, board));
        pack();
        setSize(850, 850);
        setMinimumSize(new Dimension(650, 700));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
        if (GENERATE_PUZZLES) {
            generateMultiplePuzzles();
        }
    }

    public void updateInfoPanel() {
        Side side = board.getSideToMove();
        infoLabel.setText("Ruch: " + (side == Side.WHITE ? "Białe" : "Czarne"));

        // Zmiana koloru tekstu w zależności od punktacji
        int score = boardPanel.getState().getScore();
        scoreLabel.setText("Punkty: " + score);
        if (score > 1000) {
            scoreLabel.setForeground(new Color(39, 174, 96));
        } else if (score < 1000) {
            scoreLabel.setForeground(new Color(192, 57, 43));
        } else {
            scoreLabel.setForeground(new Color(50, 50, 50));
        }
    }

    public void toggleEnginePanel() {
        enginePanel.setVisible(!enginePanel.isVisible());
        revalidate();
        repaint();
    }

    public boolean isEnginePanelVisible() {
        return enginePanel != null && enginePanel.isVisible();
    }

    public void updateEnginePanel(java.util.List<goatChess.data.MoveInfo> infos) {
        if (!isEnginePanelVisible()) return;
        StringBuilder sb = new StringBuilder();
        sb.append("Głębokość: ").append(boardPanel.getENGINE_DEPTH()).append("\n");
        sb.append("====================\n\n");
        for (int i = 0; i < infos.size(); i++) {
            sb.append(i + 1).append(". ").append(infos.get(i).toString()).append("\n");
        }
        engineTextArea.setText(sb.toString());
    }

    public static void generateMultiplePuzzles() {
        if (START_MAIA_ENGINES){
            startMaiaEngines();
        }
        for (int i = 0; i < 8; i++) {
            puzzleStockfish[i] = new StockfishClient();
            puzzleStockfish[i].startEngine();
            new PuzzleWorker(puzzleStockfish[i], 1000).execute();
        }
    }

    private static void startMaiaEngines() {
        for (int i = 0; i < NUM_MAIA_ENGINES; i++) {
            int rating = 600 + (i * 100);
            maiaClients[i] = new MaiaClientProxy(rating);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Gra::new);
    }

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
        this.boardPanel.updateBestMovesAsync(puzzle.FEN());
        this.boardPanel.repaint();
    }}