package goatChess;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import goatChess.engine.FenWorker;
import goatChess.engine.RandomFenGenerator;
import goatChess.engine.StockfishClient;
import goatChess.ui.BoardPanel;
import goatChess.ui.menu.PasekMenu;
import lombok.Getter;
import lombok.Setter;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Getter
@Setter
public class Gra extends JFrame {
    public static final Map<Piece, Image> pieceImages = new HashMap<>();
    public Board board;
    private BoardPanel boardPanel;
    public static StockfishClient stockfish = new StockfishClient();
    public static final int TILE_SIZE = 80;
    public static final int BOARD_SIZE = 8;

    public static StockfishClient[] fenGenerators = new StockfishClient[8];

    public Gra() {
        super("Goat Chess");
        this.board = new Board();
        this.setJMenuBar(new PasekMenu(this, board));
        try {
            //generateMultipleFens();


            stockfish.startEngine();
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

    private static void generateMultipleFens() throws IOException {
        for(int i = 0; i < 8; i++) {
            fenGenerators[i] = new StockfishClient();
            fenGenerators[i].startEngine();
            new FenWorker(fenGenerators[i], 1000).execute();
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
        this.board.loadFromFen(fen);

        this.boardPanel.setSelectedSquare(null);
        this.boardPanel.setCheckSquare(null);
        this.boardPanel.setBestMoves(null);

        this.boardPanel.updateBestMovesAsync(fen);

        this.boardPanel.repaint();
    }
}