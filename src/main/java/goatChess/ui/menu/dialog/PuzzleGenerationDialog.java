package goatChess.ui.menu.dialog;

import com.github.bhlangonijr.chesslib.Piece;
import goatChess.Gra;
import goatChess.ui.ColorPalette;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class PuzzleGenerationDialog extends JDialog {
    private int numberOfPuzzles = 10;
    private int numberOfThreads = 2;
    private boolean confirmed = false;

    private JCheckBox advancedCheckBox;
    private JPanel advancedPanel;
    private JLabel statusLabel;
    private JButton generateBtn;

    private final Map<Piece, JSpinner> pieceSpinners = new HashMap<>();

    public PuzzleGenerationDialog(Frame parent) {
        super(parent, "Generator Zadań Szachowych", true);
        setLayout(new BorderLayout(15, 15));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JPanel basicPanel = new JPanel(new GridLayout(2, 2, 10, 15));

        JSpinner puzzlesSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 1000, 1));
        JSpinner threadsSpinner = new JSpinner(new SpinnerNumberModel(Math.max(1, Runtime.getRuntime().availableProcessors() - 1), 1, 32, 1));

        basicPanel.add(new JLabel("Liczba zadań:"));
        basicPanel.add(puzzlesSpinner);
        basicPanel.add(new JLabel("Liczba wątków:"));
        basicPanel.add(threadsSpinner);

        mainPanel.add(basicPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        advancedCheckBox = new JCheckBox("Opcje zaawansowane (własna liczba figur)");
        advancedCheckBox.setFont(new Font("Segoe UI", Font.BOLD, 12));
        mainPanel.add(advancedCheckBox);

        advancedPanel = new JPanel(new GridLayout(5, 4, 5, 5));
        advancedPanel.setBorder(BorderFactory.createTitledBorder("Skład szachownicy"));
        advancedPanel.setVisible(false);

        addPieceOption(Piece.WHITE_QUEEN, "B. Hetman", 1, 10);
        addPieceOption(Piece.BLACK_QUEEN, "Cz. Hetman", 1, 10);
        addPieceOption(Piece.WHITE_ROOK, "B. Wieża", 2, 10);
        addPieceOption(Piece.BLACK_ROOK, "Cz. Wieża", 2, 10);
        addPieceOption(Piece.WHITE_BISHOP, "B. Goniec", 2, 10);
        addPieceOption(Piece.BLACK_BISHOP, "Cz. Goniec", 2, 10);
        addPieceOption(Piece.WHITE_KNIGHT, "B. Skoczek", 2, 10);
        addPieceOption(Piece.BLACK_KNIGHT, "Cz. Skoczek", 2, 10);
        addPieceOption(Piece.WHITE_PAWN, "B. Pionek", 8, 8);
        addPieceOption(Piece.BLACK_PAWN, "Cz. Pionek", 8, 8);

        mainPanel.add(advancedPanel);

        statusLabel = new JLabel(" ");
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(statusLabel);

        add(mainPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 15, 20));

        generateBtn = new JButton("Rozpocznij generowanie");
        generateBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        generateBtn.setBackground(ColorPalette.BUTTON_COLOR);
        bottomPanel.add(generateBtn);

        add(bottomPanel, BorderLayout.SOUTH);

        advancedCheckBox.addActionListener(e -> {
            advancedPanel.setVisible(advancedCheckBox.isSelected());
            updateStatus();
            pack();
        });

        generateBtn.addActionListener(e -> {
            numberOfPuzzles = (int) puzzlesSpinner.getValue();
            numberOfThreads = (int) threadsSpinner.getValue();
            confirmed = true;
            dispose();
        });

        pack();
        setLocationRelativeTo(parent);
    }

    private void addPieceOption(Piece piece, String labelName, int defaultCount, int maxCount) {
        JLabel label = new JLabel(labelName);
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(defaultCount, 0, maxCount, 1));

        spinner.addChangeListener(e -> updateStatus());
        pieceSpinners.put(piece, spinner);

        advancedPanel.add(label);
        advancedPanel.add(spinner);
    }

    private void updateStatus() {
        if (!advancedCheckBox.isSelected()) {
            statusLabel.setText(" ");
            generateBtn.setEnabled(true);
            return;
        }

        int totalPieces = 2;
        for (JSpinner spinner : pieceSpinners.values()) {
            totalPieces += (int) spinner.getValue();
        }

        if (totalPieces > 40) {
            statusLabel.setText("<html><font color='red'>Błąd: Osiągnięto limit figur (obecnie: " + totalPieces + " / Max: 40)</font></html>");
            generateBtn.setEnabled(false);
        } else if (totalPieces >= 30) {
            statusLabel.setText("<html><font color='orange'>Uwaga (" + totalPieces + " figur): Zadania będą generować się bardzo długo!</font></html>");
            generateBtn.setEnabled(true);
        } else {
            statusLabel.setText("<html><font color='green'>Liczba figur na szachownicy: " + totalPieces + " / 40</font></html>");
            generateBtn.setEnabled(true);
        }
    }

    public boolean isConfirmed() { return confirmed; }
    public int getNumberOfPuzzles() { return numberOfPuzzles; }
    public int getNumberOfThreads() { return numberOfThreads; }

    public Map<Piece, Integer> getCustomPieceConfig() {
        if (!advancedCheckBox.isSelected()) return null;

        for (Map.Entry<Piece, JSpinner> entry : pieceSpinners.entrySet()) {
            Gra.customPieces.put(entry.getKey(), (Integer) entry.getValue().getValue());

        }
        return null;
    }

}