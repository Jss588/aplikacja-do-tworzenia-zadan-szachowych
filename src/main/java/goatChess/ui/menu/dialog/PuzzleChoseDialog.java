package goatChess.ui.menu.dialog;

import goatChess.Gra;
import goatChess.data.Puzzle;
import goatChess.data.PuzzleType;
import goatChess.io.CsvParser;
import goatChess.ui.board.BoardPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class PuzzleChoseDialog extends JDialog {
    private final Gra graParent;
    private final BoardPanel boardPanel;
    private final List<Puzzle> allPuzzles;

    private JComboBox<PuzzleType> typeComboBox;
    private JSlider minRatingSlider;
    private JLabel minRatingValueLabel;
    private JSlider maxRatingSlider;
    private JLabel maxRatingValueLabel;
    private DefaultListModel<String> listModel;
    private JList<String> resultsList;
    private List<Puzzle> filteredPuzzles;

    public PuzzleChoseDialog(Gra parent, BoardPanel boardPanel) {
        super(parent, "Wyszukiwarka zadań", true);
        this.graParent = parent;
        this.boardPanel = boardPanel;
        this.allPuzzles = CsvParser.loadAllPuzzles();
        this.filteredPuzzles = allPuzzles;

        initComponents();
        applyFilters();

        setSize(500, 450);
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel filterPanel = new JPanel(new GridLayout(3, 2, 5, 10));

        filterPanel.add(new JLabel("Motyw taktyczny:"));
        typeComboBox = new JComboBox<>(PuzzleType.values());
        typeComboBox.setSelectedItem(PuzzleType.RANDOM);
        typeComboBox.addActionListener(e -> applyFilters());
        filterPanel.add(typeComboBox);

        filterPanel.add(new JLabel("Maksymalny ranking:"));
        JPanel minSliderPanel = new JPanel(new BorderLayout(5, 0));

        minRatingSlider = new JSlider(0, 9, 3);
        minRatingSlider.setMajorTickSpacing(1);
        minRatingSlider.setPaintTicks(true);
        minRatingSlider.setSnapToTicks(true);

        minRatingSlider.addChangeListener(e -> {
            int actualElo = 1100 + (minRatingSlider.getValue() * 100);
            minRatingValueLabel.setText(actualElo + " ELO");
            applyFilters();
        });

        minRatingValueLabel = new JLabel( "1400 ELO");
        minRatingValueLabel.setPreferredSize(new Dimension(60, 20));

        minSliderPanel.add(minRatingSlider, BorderLayout.CENTER);
        minSliderPanel.add(minRatingValueLabel, BorderLayout.EAST);

        filterPanel.add(new JLabel("Maksymalny ranking:"));
        JPanel maxSliderPanel = new JPanel(new BorderLayout(5, 0));

        maxRatingSlider = new JSlider(0, 9, 4);
        maxRatingSlider.setMajorTickSpacing(1);
        maxRatingSlider.setPaintTicks(true);
        maxRatingSlider.setSnapToTicks(true);

        maxRatingSlider.addChangeListener(e -> {
            int actualElo = 1100 + (maxRatingSlider.getValue() * 100);
            maxRatingValueLabel.setText(actualElo + " ELO");
            applyFilters();
        });

        maxRatingValueLabel = new JLabel( "1500 ELO");
        maxRatingValueLabel.setPreferredSize(new Dimension(60, 20));

        maxSliderPanel.add(maxRatingSlider, BorderLayout.CENTER);
        maxSliderPanel.add(maxRatingValueLabel, BorderLayout.EAST);

        filterPanel.add(minSliderPanel);
        filterPanel.add(maxSliderPanel);

        mainPanel.add(filterPanel, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        resultsList = new JList<>(listModel);
        resultsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(resultsList);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Znalezione zadania"));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancelButton = new JButton("Anuluj");
        JButton selectButton = new JButton("Wybierz i załaduj");
        selectButton.setFont(selectButton.getFont().deriveFont(Font.BOLD));

        cancelButton.addActionListener(e -> dispose());
        selectButton.addActionListener(e -> loadSelectedPuzzle());

        resultsList.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    loadSelectedPuzzle();
                }
            }
        });

        buttonPanel.add(cancelButton);
        buttonPanel.add(selectButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void applyFilters() {
        PuzzleType selectedType = (PuzzleType) typeComboBox.getSelectedItem();
        int minRating = 1100 + (100 * minRatingSlider.getValue());
        int maxRating = 1100 + (100 * maxRatingSlider.getValue());

        if (allPuzzles == null) return;

        filteredPuzzles = allPuzzles.stream()
                .filter(p -> selectedType == PuzzleType.RANDOM || p.puzzleType() == selectedType)
                .filter(p -> p.estimatedELORating() >= minRating)
                .filter(p -> p.estimatedELORating() <= maxRating)
                .sorted((p1, p2) -> Integer.compare(p1.estimatedELORating(), p2.estimatedELORating()))
                .sorted((p1, p2) -> p1.puzzleType().compareTo(p2.puzzleType()))
                .collect(Collectors.toList());

        listModel.clear();
        for (int i = 0; i < filteredPuzzles.size(); i++) {
            Puzzle p = filteredPuzzles.get(i);
            listModel.addElement(String.format("Zadanie %d [%s] - %d ELO", i + 1, p.puzzleType().getDisplayName(), p.estimatedELORating()));
        }

        if (listModel.isEmpty()) {
            listModel.addElement("Brak zadań spełniających kryteria.");
        }
    }

    private void loadSelectedPuzzle() {
        int selectedIndex = resultsList.getSelectedIndex();
        if (selectedIndex >= 0 && selectedIndex < filteredPuzzles.size()) {
            Puzzle chosenPuzzle = filteredPuzzles.get(selectedIndex);
            graParent.loadPuzzle(chosenPuzzle);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Wybierz zadanie z listy!", "Błąd", JOptionPane.WARNING_MESSAGE);
        }
    }
}