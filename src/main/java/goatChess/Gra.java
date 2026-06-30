package goatChess;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.Puzzle;
import goatChess.engine.MaiaClient;
import goatChess.engine.PuzzleWorker;
import goatChess.engine.StockfishClient;
import goatChess.ui.board.BoardPanel;
import goatChess.ui.menu.PasekMenu;
import lombok.Getter;
import lombok.Setter;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Getter
@Setter
public class Gra extends JFrame {
    public static final Map<Piece, Image> pieceImages = new HashMap<>();
    public Board board;
    private BoardPanel boardPanel;
    public static final int TILE_SIZE = 80;
    public static final int BOARD_SIZE = 8;

    public static StockfishClient stockfish = new StockfishClient();

    public static final int NUM_STOCKFISH_BOTS = 8;
    public static StockfishClient[] puzzleStockfish = new StockfishClient[NUM_STOCKFISH_BOTS];

    public static final int NUM_MAIA_BOTS = 9;
    public static MaiaClient[] maiaClients = new MaiaClient[NUM_MAIA_BOTS];

    private static final String MAIA_WEIGHTS_DIR = "engines/maia-weights/maia-";

    public Gra() {
        super("Goat Chess");
        this.board = new Board();
        this.setJMenuBar(new PasekMenu(this, board));
        try {
            stockfish.startEngine();
            startMaiaEngines();

            generateMultiplePuzzles();

            loadPiecesImages();
            this.boardPanel = new BoardPanel(board);
            add(boardPanel);
        } catch (IOException e) {
            //noinspection CallToPrintStackTrace
            e.printStackTrace();
        }
        pack();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    private static void generateMultiplePuzzles() throws IOException {
        for(int i = 0; i < 8; i++) {
            puzzleStockfish[i] = new StockfishClient();
            puzzleStockfish[i].startEngine();
            new PuzzleWorker(puzzleStockfish[i], 1000).execute();
        }
    }

    private void startMaiaEngines() throws IOException {
        for (int i = 0; i < NUM_MAIA_BOTS; i++) {
            int rating = 1100 + (i * 100);
            String weightsPath = MAIA_WEIGHTS_DIR + rating + ".pb.gz";

            maiaClients[i] = new MaiaClient();
            maiaClients[i].startEngine(weightsPath);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Gra::new);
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

    public void loadNewGame(String fen) {
        this.boardPanel.getState().setSelectedSquare(null);
        this.boardPanel.getState().setCheckSquare(null);
        this.boardPanel.getState().setBestMoves(null);

        this.boardPanel.loadFromFenAndUpdate(fen);

        this.boardPanel.updateBestMovesAsync(fen);

        this.boardPanel.repaint();
    }

    public void loadPuzzle(Puzzle puzzle){
        loadPuzzle(puzzle.FEN(),puzzle.bestMove());
    }

    public void loadPuzzle(String fen, Move correctMove) {
        this.boardPanel.getState().setSelectedSquare(null);
        this.boardPanel.getState().setCheckSquare(null);
        this.boardPanel.getState().setBestMoves(null);

        this.boardPanel.getState().setCorrectMove(correctMove);

        this.boardPanel.loadFromFenAndUpdate(fen);
        this.boardPanel.updateBestMovesAsync(fen);

        this.boardPanel.repaint();
    }
}