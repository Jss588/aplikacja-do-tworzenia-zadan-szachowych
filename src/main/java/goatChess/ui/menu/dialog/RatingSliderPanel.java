package goatChess.ui.menu.dialog;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

import static goatChess.engine.MaiaClient.MIN_MAIA_ELO;
import static goatChess.engine.MaiaClient.NUM_MAIA_ENGINES;

public class RatingSliderPanel extends JPanel {
    private final JSlider slider;
    private final JLabel valueLabel;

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

    private int calculateElo(int sliderValue) {
        return MIN_MAIA_ELO + (sliderValue * 100);
    }

    public int getSelectedElo() {
        return calculateElo(slider.getValue());
    }
}