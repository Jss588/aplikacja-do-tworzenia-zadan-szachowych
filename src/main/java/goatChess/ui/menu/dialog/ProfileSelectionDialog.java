package goatChess.ui.menu.dialog;

import goatChess.io.ProfileManager;
import goatChess.ui.ColorPalette;
import lombok.Getter;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

@Getter
public class ProfileSelectionDialog extends JDialog {
    private String selectedProfile = null;
    private int selectedScore = 1000;

    public ProfileSelectionDialog(Frame parent) {
        super(parent, "Wybór profilu gracza", true);
        setLayout(new BorderLayout(15, 15));
        setSize(350, 220);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        Map<String, Integer> profiles = ProfileManager.loadProfiles();

        JPanel centerPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JLabel label = new JLabel("Wybierz profil lub utwórz nowy:");
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JComboBox<String> profileComboBox = new JComboBox<>(profiles.keySet().toArray(new String[0]));
        profileComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JButton newProfileBtn = new JButton("Dodaj nowy profil");
        newProfileBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        centerPanel.add(label);
        centerPanel.add(profileComboBox);
        centerPanel.add(newProfileBtn);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 15, 20));
        JButton selectBtn = new JButton("Wybierz");
        selectBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        selectBtn.setBackground(ColorPalette.BUTTON_COLOR);
        selectBtn.setForeground(Color.BLACK);
        bottomPanel.add(selectBtn);

        newProfileBtn.addActionListener(e -> {
            String newName = JOptionPane.showInputDialog(this, "Podaj nazwę nowego profilu:", "Nowy profil", JOptionPane.PLAIN_MESSAGE);
            if (newName != null && !newName.trim().isEmpty()) {
                newName = newName.trim();
                profiles.put(newName, 1000);
                ProfileManager.saveProfiles(profiles);
                profileComboBox.setModel(new DefaultComboBoxModel<>(profiles.keySet().toArray(new String[0])));
                profileComboBox.setSelectedItem(newName);
            }
        });

        selectBtn.addActionListener(e -> {
            selectedProfile = (String) profileComboBox.getSelectedItem();
            if (selectedProfile != null) {
                selectedScore = profiles.get(selectedProfile);
                dispose();
            }
        });

        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

}