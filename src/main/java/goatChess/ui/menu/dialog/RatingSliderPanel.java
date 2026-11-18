package goatChess.ui.menu.dialog;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

import static goatChess.engine.MaiaClient.MIN_MAIA_ELO;
import static goatChess.engine.MaiaClient.NUM_MAIA_ENGINES;

/**
 * Panel z suwakiem umożliwiającym wybór rankingu ELO silnika Maia.
 * Wartość tekstowa obok suwaka jest na bieżąco aktualizowana po zmianie
 * położenia suwaka.
 */
public class RatingSliderPanel extends JPanel {
    private final JSlider slider;
    private final JLabel valueLabel;

    /**
     * Tworzy panel i ustawia początkową pozycję suwaka.
     *
     * @param initialVal początkowa wartość suwaka, określająca indeks poziomu
     *                  silnika Maia w zakresie od zera do liczby dostępnych silników
     * @param onValueChanged funkcja wywoływana po zmianie suwaka; otrzymuje
     *                       obliczony ranking ELO jako argument
     */
    public RatingSliderPanel(int initialVal, Consumer<Integer> onValueChanged) {
        super(new BorderLayout(5, 0));

        slider = new JSlider(0, NUM_MAIA_ENGINES, initialVal);
        slider.setMajorTickSpacing(1);
        slider.setPaintTicks(true);
        slider.setSnapToTicks(true);

        valueLabel = new JLabel(calculateElo(initialVal) + " ELO");
        valueLabel.setPreferredSize(new Dimension(80, 20));

        slider.addChangeListener(e -> {
            int elo = calculateElo(slider.getValue());
            valueLabel.setText(elo + " ELO");
            onValueChanged.accept(elo);
        });

        add(slider, BorderLayout.CENTER);
        add(valueLabel, BorderLayout.EAST);
    }

    /**
     * Przelicza indeks poziomu suwaka na ranking ELO.
     *
     * @param sliderValue indeks poziomu wybrany na suwaku
     * @return ranking ELO odpowiadający podanemu indeksowi
     */
    private int calculateElo(int sliderValue) {
        return MIN_MAIA_ELO + (sliderValue * 100);
    }

    /**
     * Zwraca ranking ELO aktualnie wybrany na suwaku.
     *
     * @return aktualnie wybrany ranking ELO
     */
    public int getSelectedElo() {
        return calculateElo(slider.getValue());
    }
}