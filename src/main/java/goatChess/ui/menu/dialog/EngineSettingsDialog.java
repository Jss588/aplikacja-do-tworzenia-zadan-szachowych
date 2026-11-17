package goatChess.ui.menu.dialog;

import goatChess.ui.board.BoardPanel;

import javax.swing.*;
import java.awt.*;

/**
 * Modalne okno konfiguracji parametrów analizy silnika szachowego.
 * Pozwala ustawić głębokość analizy oraz liczbę najlepszych linii ruchów.
 */
public class EngineSettingsDialog extends JDialog {
    private final BoardPanel boardPanel;
    private final JSpinner depthSpinner;
    private final JSpinner movesSpinner;
    /**
     * Tworzy okno ustawień silnika na podstawie bieżącego panelu szachownicy.
     *
     * @param parent rodzic okna dialogowego, względem którego okno jest
     *               pozycjonowane
     * @param boardPanel panel szachownicy, którego ustawienia silnika zostaną
     *                   zmodyfikowane po zapisaniu formularza
     */
    public EngineSettingsDialog(Frame parent, BoardPanel boardPanel) {
        super(parent, "Ustawienia silnika", true);
        this.boardPanel = boardPanel;

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0; gbc.gridy = 0;
        contentPanel.add(new JLabel("Głębokość analizy:"), gbc);

        SpinnerModel depthModel = new SpinnerNumberModel(18, 1, 30, 1);
        depthSpinner = new JSpinner(depthModel);
        gbc.gridx = 1; gbc.gridy = 0;
        contentPanel.add(depthSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        contentPanel.add(new JLabel("Liczba linii:"), gbc);

        SpinnerModel movesModel = new SpinnerNumberModel(boardPanel.getNUMBER_OF_BEST_MOVES(), 1, 5, 1);
        movesSpinner = new JSpinner(movesModel);
        gbc.gridx = 1; gbc.gridy = 1;
        contentPanel.add(movesSpinner, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Zapisz");
        JButton cancelButton = new JButton("Anuluj");

        saveButton.addActionListener(e -> saveSettings());
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        contentPanel.add(buttonPanel, gbc);

        add(contentPanel);
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    /**
     * Odczytuje wartości z formularza, zapisuje je w panelu szachownicy
     * i uruchamia asynchroniczną aktualizację najlepszych ruchów.
     *
     * Metoda nie przyjmuje parametrów ani nie zwraca wartości; jej wynikiem
     * jest zapis ustawień silnika i zamknięcie okna dialogowego.
     */
    private void saveSettings() {
        int newDepth = (int) depthSpinner.getValue();
        int newMovesCount = (int) movesSpinner.getValue();

        boardPanel.setENGINE_DEPTH(newDepth);
        boardPanel.setNUMBER_OF_BEST_MOVES(newMovesCount);

        boardPanel.updateBestMovesAsync(boardPanel.getBoard().getFen());

        dispose();
    }
}
