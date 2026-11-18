package goatChess.ui;

import lombok.Getter;
import lombok.Setter;

import java.awt.Color;

/**
 * Zawiera stałą paletę kolorów używaną w interfejsie aplikacji i na szachownicy.
 *
 * <p>Adnotacje Lombok {@code @Getter} i {@code @Setter} są zachowane dla
 * zgodności z istniejącą konfiguracją projektu. Kolory są udostępniane jako
 * stałe, dlatego nie wymagają tworzenia instancji tej klasy.</p>
 */
@Getter
@Setter
public class ColorPalette {
    public static final Color LIGHT_SQUARE_COLOR = new Color(240, 217, 181);
    public static final Color DARK_SQUARE_COLOR = new Color(181, 136, 99);
    public static final Color SELECTED_SQUARE_COLOR = new Color(255, 194, 20, 158);
    public static final Color MOVE_DOT_COLOR = new Color(78, 78, 78, 128);
    public static final Color CHECK_SQUARE_COLOR = new Color(255, 57, 57);
    public static final Color BEST_MOVE_ARROW_COLOR = new Color(92, 255, 208, 128);

    public static final Color TOP_PANEL_COLOR = new Color(200, 200, 200);
    public static final Color TOP_PANEL_FOREGROUND_COLOR = new Color(50, 50, 50);
    public static final Color TOP_PANEL_POINTS_COLOR_G = new Color(39, 174, 96);
    public static final Color TOP_PANEL_POINTS_COLOR_R =new Color(192, 57, 43);
    public static final Color TOP_PANEL_POINTS_COLOR_S = new Color(39, 174, 96);


    public static final Color TOP_PANEL_BACKGROUND_COLOR = new Color(245, 245, 250);
    public static final Color ENGINE_COLOR = new Color(100, 100, 100);
    public static final Color ENGINE_BACKGORUND_COLOR = new Color(40, 44, 52);
    public static final Color ENGINE_FOREGROUND_COLOR = new Color(171, 178, 191);
    public static final Color BUTTON_COLOR = new Color(41, 128, 185);







    /**
     * Zwraca kolor pola szachownicy dla podanego wiersza i kolumny.
     *
     * @param row indeks wiersza pola, liczony od zera
     * @param col indeks kolumny pola, liczony od zera
     * @return jasny kolor dla pól, dla których suma indeksów jest parzysta,
     *         albo ciemny kolor w przeciwnym przypadku
     */
    public static Color getSquareColor(int row, int col) {
        return (row + col) % 2 == 0 ? LIGHT_SQUARE_COLOR : DARK_SQUARE_COLOR;
    }

    /**
     * Zwraca kolor pola szachownicy przeciwny do koloru wynikającego
     * ze standardowego układu pól.
     *
     * @param row indeks wiersza pola, liczony od zera
     * @param col indeks kolumny pola, liczony od zera
     * @return ciemny kolor dla pól, dla których suma indeksów jest parzysta,
     *         albo jasny kolor w przeciwnym przypadku
     */
    public static Color getReverseSquareColor(int row, int col){
        return (row + col) % 2 == 0 ? DARK_SQUARE_COLOR : LIGHT_SQUARE_COLOR;
    }
}
