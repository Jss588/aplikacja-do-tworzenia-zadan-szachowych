package goatChess.ui.menu.dialog;

import javax.swing.*;
import java.awt.*;

/**
 * Modalne okno prezentujące wynik rozwiązania zadania szachowego.
 * W zależności od wyniku wyświetla ikonę informacyjną albo błędu
 * oraz odpowiedni tekst przycisku.
 */
public class PuzzleResultDialog extends JDialog {
    /**
     * Tworzy i wyświetla zawartość okna z wynikiem zadania.
     *
     * @param parent rodzic okna dialogowego, względem którego okno jest
     *               pozycjonowane
     * @param title tytuł wyświetlany na pasku okna
     * @param message komunikat opisujący rezultat rozwiązania zadania
     * @param success informacja, czy zadanie zostało rozwiązane poprawnie;
     *                wpływa na ikonę oraz tekst przycisku
     */
    public PuzzleResultDialog(Frame parent, String title, String message, boolean success) {
        super(parent, title, true);

        setLayout(new BorderLayout(15, 15));
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel iconLabel = new JLabel(UIManager.getIcon(success ? "OptionPane.informationIcon" : "OptionPane.errorIcon"));
        JLabel msgLabel = new JLabel("<html><div style='text-align: center; font-size: 14px;'>" + message + "</div></html>");
        msgLabel.setHorizontalAlignment(SwingConstants.CENTER);

        contentPanel.add(iconLabel, BorderLayout.WEST);
        contentPanel.add(msgLabel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton okBtn = new JButton(success ? "OK" : "Pokaż rozwiązanie");
        okBtn.setFont(new Font("Arial", Font.BOLD, 14));
        okBtn.addActionListener(e -> dispose());
        btnPanel.add(okBtn);

        add(contentPanel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(parent);
    }
}