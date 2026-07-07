package goatChess;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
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

import static goatChess.engine.MaiaClient.NUM_MAIA_ENGINES;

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

    public static MaiaClient[] maiaClients = new MaiaClient[NUM_MAIA_ENGINES];

    public Gra() {
        super("Goat Chess");

        stockfish.startEngine();
        loadPiecesImages();

        this.board = new Board();
        this.boardPanel = new BoardPanel(board);
        this.setJMenuBar(new PasekMenu(this, board));
        add(boardPanel);
        pack();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Boolean generateMode = true;
        if (generateMode){
            generateMultiplePuzzles();
        }
        else{
            setVisible(true);
        }
    }

    public static void generateMultiplePuzzles() {
        startMaiaEngines();
        for (int i = 0; i < 8; i++) {
            puzzleStockfish[i] = new StockfishClient();
            puzzleStockfish[i].startEngine();
            new PuzzleWorker(puzzleStockfish[i], 1000).execute();
        }
    }

    private static void startMaiaEngines() {
        try {
            for (int i = 0; i < NUM_MAIA_ENGINES; i++) {
                int rating = 600 + (i * 100);

                maiaClients[i] = new MaiaClient();
                maiaClients[i].startEngine(rating);
            }
        }
        catch (IOException e) {
            System.out.println("Could not start Maia engines. Make sure the Maia engine is available and the path is correct.");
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
        }
        catch (IOException e){
            System.out.println("Could not load piece images. Make sure the images are available in the resources folder.");
        }
    }

    public void loadPuzzle(Puzzle puzzle) {
        this.boardPanel.getState().setSelectedSquare(null);
        this.boardPanel.getState().setCheckSquare(null);
        this.boardPanel.getState().setBestMoves(null);

        this.boardPanel.getState().setCorrectMoveSequence(puzzle.moveSequence());
        this.boardPanel.getState().setCurrentPuzzle(puzzle);

        this.boardPanel.loadFromFenAndUpdate(puzzle.FEN());
        this.boardPanel.updateBestMovesAsync(puzzle.FEN());

        this.boardPanel.repaint();
    }
}