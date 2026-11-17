package goatChess.ui.menu.dialog;

import goatChess.ui.ColorPalette;
import lombok.Getter;

import javax.swing.*;
import java.awt.*;

@Getter
/**
 * Modalne okno konfiguracji generowania zadań szachowych.
 * Pozwala określić liczbę zadań i wątków używanych przez generator.
 */
public class PuzzleGenerationDialog extends JDialog {
    private int numberOfPuzzles = 10;
    private int numberOfThreads = 2;
    private boolean confirmed = false;

    /**
     * Tworzy okno ustawień generatora zadań.
     *
     * @param parent rodzic okna dialogowego, względem którego okno jest
     *               pozycjonowane
     */
    public PuzzleGenerationDialog(Frame parent) {
        super(parent, "Generator Zadań Szachowych", true);
        setLayout(new BorderLayout(15, 15));
        setSize(380, 230);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 15));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JLabel puzzlesLabel = new JLabel("Liczba zadań:");
        puzzlesLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JSpinner puzzlesSpinner = new JSpinner(new SpinnerNumberModel(100, 1, 1000, 1));
        styleSpinner(puzzlesSpinner);

        JLabel threadsLabel = new JLabel("Liczba wątków:");
        threadsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        int availableCores = Math.max(1, Runtime.getRuntime().availableProcessors() - 1);
        JSpinner threadsSpinner = new JSpinner(new SpinnerNumberModel(availableCores, 1, 32, 1));
        styleSpinner(threadsSpinner);

        formPanel.add(puzzlesLabel);
        formPanel.add(puzzlesSpinner);
        formPanel.add(threadsLabel);
        formPanel.add(threadsSpinner);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 15, 20));

        JButton generateBtn = new JButton("Rozpocznij generowanie");
        generateBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        generateBtn.setBackground(ColorPalette.BUTTON_COLOR);
        generateBtn.setForeground(Color.BLACK);
        generateBtn.setFocusPainted(false);
        bottomPanel.add(generateBtn);

        generateBtn.addActionListener(e -> {
            numberOfPuzzles = (int) puzzlesSpinner.getValue();
            numberOfThreads = (int) threadsSpinner.getValue();
            confirmed = true;
            dispose();
        });

        add(formPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * Ustawia czcionkę pola tekstowego kontrolki spinnera.
     *
     * @param spinner kontrolka spinnera, której edytor ma zostać ostylowany
     */
    private void styleSpinner(JSpinner spinner) {
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor defaultEditor) {
            defaultEditor.getTextField().setFont(new Font("Segoe UI", Font.PLAIN, 14));
        }
    }

}