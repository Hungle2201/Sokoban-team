import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;

final class Theme {
    static final Color BACKGROUND = new Color(13, 24, 37);
    static final Color PANEL = new Color(22, 37, 53);
    static final Color OUTLINE = new Color(51, 72, 91);
    static final Color TEXT = new Color(246, 241, 227);
    static final Color MUTED = new Color(170, 188, 200);
    static final Color ACCENT = new Color(255, 194, 103);

    private Theme() {}

    static JLabel label(String text, int size, boolean bold, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    static JButton button(String title, boolean primary, Runnable action) {
        JButton button = new JButton(title);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        button.setBackground(primary ? ACCENT : PANEL);
        button.setForeground(primary ? BACKGROUND : TEXT);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? ACCENT : OUTLINE, 1, true),
                BorderFactory.createEmptyBorder(9, 15, 9, 15)));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.addActionListener(event -> action.run());
        button.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent event) {
                button.setBackground(primary ? new Color(255, 220, 156) : OUTLINE);
            }
            @Override public void focusLost(java.awt.event.FocusEvent event) {
                button.setBackground(primary ? ACCENT : PANEL);
            }
        });
        return button;
    }
}
