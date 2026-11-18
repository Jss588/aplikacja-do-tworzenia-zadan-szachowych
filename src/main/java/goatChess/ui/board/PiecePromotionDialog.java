package goatChess.ui.board;

import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.Side;
import goatChess.Gra;
import lombok.Getter;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

@Getter
/**
 * Modalne okno wyboru figury, na którą ma zostać zamieniony promowany pionek.
 */
public class PiecePromotionDialog extends JDialog {
    private Piece promotedPiece = null;

    /**
     * Tworzy dialog z figurami dostępnymi dla wskazanej strony.
     *
     * @param parent okno nadrzędne, względem którego dialog zostanie wyśrodkowany
     * @param side strona wykonująca promocję; decyduje o kolorze prezentowanych figur
     */
    public PiecePromotionDialog(Frame parent, Side side) {
        super(parent, "Promocja pionka", true);
        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 10));
        Border border = BorderFactory.createEmptyBorder(15, 15, 15, 15);
        panel.setBorder(border);

        Piece[] pieces = side == Side.WHITE
                ? new Piece[]{Piece.WHITE_QUEEN, Piece.WHITE_ROOK, Piece.WHITE_BISHOP, Piece.WHITE_KNIGHT}
                : new Piece[]{Piece.BLACK_QUEEN, Piece.BLACK_ROOK, Piece.BLACK_BISHOP, Piece.BLACK_KNIGHT};

        String[] names = {"Hetman", "Wieża", "Goniec", "Skoczek"};

        for (int i = 0; i < pieces.length; i++) {
            Piece p = pieces[i];
            JButton button = new JButton(names[i]);

            Image img = Gra.pieceImages.get(p);
            if (img != null) {
                Image scaledImg = img.getScaledInstance(60, 60, Image.SCALE_SMOOTH);
                button.setIcon(new ImageIcon(scaledImg));
                button.setHorizontalTextPosition(SwingConstants.CENTER);
                button.setVerticalTextPosition(SwingConstants.BOTTOM);
            }

            button.addActionListener(e -> {
                promotedPiece = p;
                dispose();
            });
            panel.add(button);
        }

        add(panel);

        setSize(400, 160);
        setLocationRelativeTo(parent);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }
}