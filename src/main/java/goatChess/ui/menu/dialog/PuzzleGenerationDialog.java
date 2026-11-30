package goatChess.ui.menu.dialog;

import com.github.bhlangonijr.chesslib.Piece;
import goatChess.engine.CustomPositionGenerator.EndgamePreset;
import goatChess.ui.ColorPalette;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Modalne okno konfiguracji generowania zadań szachowych.
 *
 * <p>Pozwala określić liczbę zadań i wątków używanych przez generator,
 * a w opcjach zaawansowanych wybrać preset końcówki albo własny zestaw
 * figur, z którego mają być budowane pozycje.</p>
 */
public class PuzzleGenerationDialog extends JDialog {
    /** Domyślna liczba wątków generatora (optimum zmierzone w testach wydajnościowych). */
    public static final int DEFAULT_THREADS = 4;
    /** Domyślna liczba zadań do wygenerowania. */
    public static final int DEFAULT_PUZZLES = 100;
    /** Maksymalna łączna liczba bierek (z królami) dla własnego zestawu figur. */
    private static final int MAX_TOTAL_PIECES = 40;
    /** Liczba bierek, od której wyświetlane jest ostrzeżenie o długim generowaniu. */
    private static final int WARNING_TOTAL_PIECES = 30;

    private int numberOfPuzzles = DEFAULT_PUZZLES;
    private int numberOfThreads = DEFAULT_THREADS;
    private boolean confirmed = false;

    private final JCheckBox advancedCheckBox;
    private final JPanel customPiecesPanel;
    private final JLabel statusLabel;
    private final JButton generateBtn;

    private final Map<Piece, JSpinner> pieceSpinners = new HashMap<>();
    private final Map<EndgamePreset, JRadioButton> presetButtons = new HashMap<>();

    /**
     * Tworzy okno ustawień generatora zadań.
     *
     * @param parent rodzic okna dialogowego, względem którego okno jest
     *               pozycjonowane
     */
    public PuzzleGenerationDialog(Frame parent) {
        super(parent, "Generator Zadań Szachowych", true);
        setLayout(new BorderLayout(15, 15));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JPanel basicPanel = new JPanel(new GridLayout(2, 2, 10, 15));
        basicPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel puzzlesLabel = new JLabel("Liczba zadań:");
        puzzlesLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JSpinner puzzlesSpinner = new JSpinner(new SpinnerNumberModel(DEFAULT_PUZZLES, 1, 1000, 1));
        styleSpinner(puzzlesSpinner);

        JLabel threadsLabel = new JLabel("Liczba wątków:");
        threadsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JSpinner threadsSpinner = new JSpinner(new SpinnerNumberModel(DEFAULT_THREADS, 1, 32, 1));
        styleSpinner(threadsSpinner);

        basicPanel.add(puzzlesLabel);
        basicPanel.add(puzzlesSpinner);
        basicPanel.add(threadsLabel);
        basicPanel.add(threadsSpinner);

        mainPanel.add(basicPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        advancedCheckBox = new JCheckBox("Opcje zaawansowane");
        advancedCheckBox.setFont(new Font("Segoe UI", Font.BOLD, 12));
        advancedCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(advancedCheckBox);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        JPanel advancedContainer = new JPanel();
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

    /**
     * Dodaje przycisk wyboru presetu do panelu i grupy przycisków.
     *
     * @param panel panel, do którego trafia przycisk
     * @param group grupa zapewniająca wybór tylko jednego presetu
     * @param preset preset reprezentowany przez przycisk
     * @param text etykieta przycisku
     * @param selected czy przycisk ma być początkowo zaznaczony
     */
    private void addPresetRadio(JPanel panel, ButtonGroup group, EndgamePreset preset, String text, boolean selected) {
        JRadioButton radio = new JRadioButton(text, selected);
        radio.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        radio.addActionListener(e -> updateUiState());
        group.add(radio);
        presetButtons.put(preset, radio);
        panel.add(radio);
    }

    /**
     * Dodaje etykietę i spinner liczby figur danego rodzaju do panelu własnego zestawu.
     *
     * @param piece rodzaj figury
     * @param labelName etykieta wyświetlana obok spinnera
     * @param defaultCount początkowa liczba figur
     * @param maxCount maksymalna liczba figur tego rodzaju
     */
    private void addPieceOption(Piece piece, String labelName, int defaultCount, int maxCount) {
        JLabel label = new JLabel(labelName);
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(defaultCount, 0, maxCount, 1));

        spinner.addChangeListener(e -> updateUiState());
        pieceSpinners.put(piece, spinner);

        customPiecesPanel.add(label);
        customPiecesPanel.add(spinner);
    }

    /**
     * Odświeża stan kontrolek: blokuje spinnery figur przy wybranym presecie,
     * pokazuje liczbę bierek i blokuje generowanie po przekroczeniu limitu.
     */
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

        int totalPieces = 2; // dwa króle są zawsze na szachownicy
        for (JSpinner spinner : pieceSpinners.values()) {
            totalPieces += (int) spinner.getValue();
        }

        if (totalPieces > MAX_TOTAL_PIECES) {
            statusLabel.setText("<html><font color='red'>Błąd: Przekroczono limit figur (" + totalPieces + " / Max: " + MAX_TOTAL_PIECES + ")</font></html>");
            generateBtn.setEnabled(false);
        } else if (totalPieces >= WARNING_TOTAL_PIECES) {
            statusLabel.setText("<html><font color='orange'>Uwaga (" + totalPieces + " figur): Generowanie może potrwać długo!</font></html>");
            generateBtn.setEnabled(true);
        } else {
            statusLabel.setText("<html><font color='green'>Liczba figur na szachownicy: " + totalPieces + " / " + MAX_TOTAL_PIECES + "</font></html>");
            generateBtn.setEnabled(true);
        }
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

    /**
     * Informuje, czy użytkownik zatwierdził generowanie.
     *
     * @return {@code true}, jeśli kliknięto przycisk generowania
     */
    public boolean isConfirmed() { return confirmed; }

    /**
     * Zwraca liczbę zadań wybraną przez użytkownika.
     *
     * @return liczba zadań do wygenerowania
     */
    public int getNumberOfPuzzles() { return numberOfPuzzles; }

    /**
     * Zwraca liczbę wątków wybraną przez użytkownika.
     *
     * @return liczba wątków generatora
     */
    public int getNumberOfThreads() { return numberOfThreads; }

    /**
     * Zwraca wybrany preset końcówki.
     *
     * @return wybrany preset albo {@link EndgamePreset#NONE}, gdy opcje zaawansowane
     *         są wyłączone lub wybrano własny zestaw figur
     */
    public EndgamePreset getSelectedPreset() {
        if (!advancedCheckBox.isSelected()) return EndgamePreset.NONE;
        for (Map.Entry<EndgamePreset, JRadioButton> entry : presetButtons.entrySet()) {
            if (entry.getValue().isSelected()) {
                return entry.getKey();
            }
        }
        return EndgamePreset.NONE;
    }

    /**
     * Zwraca własny zestaw figur ustawiony w spinnerach.
     *
     * @return liczba figur każdego rodzaju (bez królów) albo {@code null},
     *         gdy opcje zaawansowane są wyłączone lub wybrano preset
     */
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
