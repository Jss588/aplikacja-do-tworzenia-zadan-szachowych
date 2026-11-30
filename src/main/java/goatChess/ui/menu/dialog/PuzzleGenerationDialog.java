package goatChess.ui.menu.dialog;

import com.github.bhlangonijr.chesslib.Piece;
import goatChess.engine.CustomPositionGenerator;
import goatChess.engine.CustomPositionGenerator.EndgamePreset;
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
    private JPanel advancedContainer;
    private JPanel customPiecesPanel;
    private JLabel statusLabel;
    private JButton generateBtn;

    private final Map<Piece, JSpinner> pieceSpinners = new HashMap<>();
    private final Map<EndgamePreset, JRadioButton> presetButtons = new HashMap<>();

    public PuzzleGenerationDialog(Frame parent) {
        super(parent, "Generator Zadań Szachowych", true);
        setLayout(new BorderLayout(15, 15));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JPanel basicPanel = new JPanel(new GridLayout(2, 2, 10, 15));
        basicPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSpinner puzzlesSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 1000, 1));
        int defaultThreads = Math.max(1, Runtime.getRuntime().availableProcessors() - 1);
        JSpinner threadsSpinner = new JSpinner(new SpinnerNumberModel(defaultThreads, 1, 32, 1));

        basicPanel.add(new JLabel("Liczba zadań:"));
        basicPanel.add(puzzlesSpinner);
        basicPanel.add(new JLabel("Liczba wątków:"));
        basicPanel.add(threadsSpinner);

        mainPanel.add(basicPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        advancedCheckBox = new JCheckBox("Opcje zaawansowane");
        advancedCheckBox.setFont(new Font("Segoe UI", Font.BOLD, 12));
        advancedCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(advancedCheckBox);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        advancedContainer = new JPanel();
        advancedContainer.setLayout(new BoxLayout(advancedContainer, BoxLayout.Y_AXIS));
        advancedContainer.setAlignmentX(Component.LEFT_ALIGNMENT);
        advancedContainer.setVisible(false);

        JPanel presetsPanel = new JPanel(new GridLayout(3, 2, 8, 5));
        presetsPanel.setBorder(BorderFactory.createTitledBorder("Opcje"));
        presetsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        ButtonGroup presetGroup = new ButtonGroup();
        addPresetRadio(presetsPanel, presetGroup, EndgamePreset.NONE, "Własny zestaw", true);
        addPresetRadio(presetsPanel, presetGroup, EndgamePreset.PAWN, "Pionkówka", false);
        addPresetRadio(presetsPanel, presetGroup, EndgamePreset.KNIGHT, "Skoczkówka", false);
        addPresetRadio(presetsPanel, presetGroup, EndgamePreset.BISHOP, "Gońcówka", false);
        addPresetRadio(presetsPanel, presetGroup, EndgamePreset.ROOK, "Wieżówka", false);
        addPresetRadio(presetsPanel, presetGroup, EndgamePreset.QUEEN, "Hetmanówka", false);

        advancedContainer.add(presetsPanel);
        advancedContainer.add(Box.createRigidArea(new Dimension(0, 10)));

        customPiecesPanel = new JPanel(new GridLayout(5, 4, 8, 5));
        customPiecesPanel.setBorder(BorderFactory.createTitledBorder("Konkretna liczba figur"));
        customPiecesPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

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

        advancedContainer.add(customPiecesPanel);
        mainPanel.add(advancedContainer);

        statusLabel = new JLabel(" ");
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(statusLabel);

        add(mainPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 15, 20));

        generateBtn = new JButton("Rozpocznij generowanie");
        generateBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        generateBtn.setBackground(ColorPalette.BUTTON_COLOR);
        generateBtn.setForeground(Color.BLACK);
        generateBtn.setFocusPainted(false);
        bottomPanel.add(generateBtn);

        add(bottomPanel, BorderLayout.SOUTH);

        advancedCheckBox.addActionListener(e -> {
            advancedContainer.setVisible(advancedCheckBox.isSelected());
            updateUiState();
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

    private void addPresetRadio(JPanel panel, ButtonGroup group, EndgamePreset preset, String text, boolean selected) {
        JRadioButton radio = new JRadioButton(text, selected);
        radio.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        radio.addActionListener(e -> updateUiState());
        group.add(radio);
        presetButtons.put(preset, radio);
        panel.add(radio);
    }

    private void addPieceOption(Piece piece, String labelName, int defaultCount, int maxCount) {
        JLabel label = new JLabel(labelName);
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(defaultCount, 0, maxCount, 1));

        spinner.addChangeListener(e -> updateUiState());
        pieceSpinners.put(piece, spinner);

        customPiecesPanel.add(label);
        customPiecesPanel.add(spinner);
    }

    private void updateUiState() {
        if (!advancedCheckBox.isSelected()) {
            statusLabel.setText(" ");
            generateBtn.setEnabled(true);
            return;
        }

        EndgamePreset selectedPreset = getSelectedPreset();
        boolean isCustom = (selectedPreset == EndgamePreset.NONE);

        for (JSpinner spinner : pieceSpinners.values()) {
            spinner.setEnabled(isCustom);
        }

        if (!isCustom) {
            statusLabel.setText("<html><font color='#2980b9'>Wybrano preset: <b>" + selectedPreset.getLabel() + "</b></font></html>");
            generateBtn.setEnabled(true);
            return;
        }

        int totalPieces = 2;
        for (JSpinner spinner : pieceSpinners.values()) {
            totalPieces += (int) spinner.getValue();
        }

        if (totalPieces > 40) {
            statusLabel.setText("<html><font color='red'>Błąd: Przekroczono limit figur (" + totalPieces + " / Max: 40)</font></html>");
            generateBtn.setEnabled(false);
        } else if (totalPieces >= 30) {
            statusLabel.setText("<html><font color='orange'>Uwaga (" + totalPieces + " figur): Generowanie może potrwać długo!</font></html>");
            generateBtn.setEnabled(true);
        } else {
            statusLabel.setText("<html><font color='green'>Liczba figur na szachownicy: " + totalPieces + " / 40</font></html>");
            generateBtn.setEnabled(true);
        }
    }

    public boolean isConfirmed() { return confirmed; }
    public int getNumberOfPuzzles() { return numberOfPuzzles; }
    public int getNumberOfThreads() { return numberOfThreads; }

    public CustomPositionGenerator.EndgamePreset getSelectedPreset() {
        if (!advancedCheckBox.isSelected()) return EndgamePreset.NONE;
        for (Map.Entry<EndgamePreset, JRadioButton> entry : presetButtons.entrySet()) {
            if (entry.getValue().isSelected()) {
                return entry.getKey();
            }
        }
        return EndgamePreset.NONE;
    }

    public Map<Piece, Integer> getCustomPieceConfig() {
        if (!advancedCheckBox.isSelected() || getSelectedPreset() != EndgamePreset.NONE) {
            return null;
        }
        Map<Piece, Integer> config = new HashMap<>();
        for (Map.Entry<Piece, JSpinner> entry : pieceSpinners.entrySet()) {
            config.put(entry.getKey(), (Integer) entry.getValue().getValue());
        }
        return config;
    }
}