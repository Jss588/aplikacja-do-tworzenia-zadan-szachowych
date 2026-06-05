package goatChess.ui;

import lombok.Getter;
import lombok.Setter;

import java.awt.Color;


@Getter
@Setter
public class ColorPalette {
    public static final Color LIGHT_SQUARE_COLOR = new Color(240, 217, 181);
    public static final Color DARK_SQUARE_COLOR = new Color(181, 136, 99);
    public static final Color SELECTED_SQUARE_COLOR = new Color(255, 194, 20, 158);
    public static final Color MOVE_DOT_COLOR = new Color(78, 78, 78, 128);
    public static final Color CHECK_SQUARE_COLOR = new Color(255, 57, 57);
    public static final Color BEST_MOVE_ARROW_COLOR = new Color(92, 255, 208, 128);

    public static Color getSquareColor(int row, int col) {
        return (row + col) % 2 == 0 ? LIGHT_SQUARE_COLOR : DARK_SQUARE_COLOR;
    }

    public static Color getReverseSquareColor(int row, int col){
        return (row + col) % 2 == 0 ? DARK_SQUARE_COLOR : LIGHT_SQUARE_COLOR;
    }
}
