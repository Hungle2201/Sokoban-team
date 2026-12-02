import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class GameHUD extends JPanel {
    private final JLabel level = Theme.label("", 17, true, Theme.TEXT);
    private final JLabel stats = Theme.label("", 14, false, Theme.MUTED);
    private final JButton undo;
    private final JButton sound;

    public GameHUD(Runnable onUndo, Runnable reset, Runnable toggleSound, Runnable menu) {
        super(new BorderLayout(12, 0));
        setBackground(Theme.PANEL);
        setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JPanel details = new JPanel(new GridLayout(2, 1, 0, 3));
        details.setOpaque(false);
        details.add(level);
        details.add(stats);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);
        undo = Theme.button("Hoàn tác", false, onUndo);
        undo.setToolTipText("Phím Z");
        actions.add(undo);
        JButton resetButton = Theme.button("Chơi lại", false, reset);
        resetButton.setToolTipText("Phím R");
        actions.add(resetButton);
        sound = Theme.button("Âm thanh", false, toggleSound);
        actions.add(sound);
        actions.add(Theme.button("Menu", false, menu));

        add(details, BorderLayout.CENTER);
        add(actions, BorderLayout.EAST);
    }

    void refresh(Game game, long seconds, boolean soundEnabled) {
        level.setText("Màn " + (game.levelIndex() + 1) + " / " + game.levelCount()
                + "   ·   " + game.levelName(game.levelIndex()));
        stats.setText(game.steps() + " bước   ·   " + game.pushes() + " lần đẩy   ·   " + formatTime(seconds));
        if (undo.isEnabled() != (game.steps() > 0)) {
            undo.setEnabled(game.steps() > 0);
        }
        String soundLabel = soundEnabled ? "Âm thanh bật" : "Âm thanh tắt";
        if (!soundLabel.equals(sound.getText())) {
            sound.setText(soundLabel);
        }
    }

    static String formatTime(long seconds) {
        return String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60);
    }
}
