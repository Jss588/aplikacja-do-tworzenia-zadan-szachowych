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
    private JSlider ratingSlider;
    private JLabel ratingValueLabel;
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
        JPanel sliderPanel = new JPanel(new BorderLayout(5, 0));

        ratingSlider = new JSlider(0, 9, 4);
        ratingSlider.setMajorTickSpacing(1);
        ratingSlider.setPaintTicks(true);
        ratingSlider.setSnapToTicks(true);

        ratingSlider.addChangeListener(e -> {
            int actualElo = 1100 + (ratingSlider.getValue() * 100);
            ratingValueLabel.setText(actualElo + " ELO");
            applyFilters();
        });

        ratingValueLabel = new JLabel( "1500 ELO");
        ratingValueLabel.setPreferredSize(new Dimension(60, 20));

        sliderPanel.add(ratingSlider, BorderLayout.CENTER);
        sliderPanel.add(ratingValueLabel, BorderLayout.EAST);
        filterPanel.add(sliderPanel);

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
        int maxRating = 1100 + (100 * ratingSlider.getValue());

        if (allPuzzles == null) return;

        filteredPuzzles = allPuzzles.stream()
                .filter(p -> selectedType == PuzzleType.RANDOM || p.puzzleType() == selectedType)
                .filter(p -> p.estimatedELORating() <= maxRating)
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