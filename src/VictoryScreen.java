import java.awt.GridBagLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class VictoryScreen extends JPanel {
    private final JLabel title = Theme.label("", 34, true, Theme.ACCENT);
    private final JLabel detail = Theme.label("", 16, false, Theme.MUTED);
    private final JButton next;

    public VictoryScreen(Runnable onNext, Runnable retry, Runnable menu) {
        super(new GridBagLayout());
        setBackground(Theme.BACKGROUND);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(title);
        content.add(Box.createVerticalStrut(10));
        content.add(detail);
        content.add(Box.createVerticalStrut(26));

        JPanel controls = new JPanel();
        controls.setOpaque(false);
        controls.setAlignmentX(LEFT_ALIGNMENT);
        next = Theme.button("Màn tiếp theo", true, onNext);
        controls.add(next);
        controls.add(Theme.button("Chơi lại", false, retry));
        controls.add(Theme.button("Về menu", false, menu));
        content.add(controls);
        add(content);
    }

    void updateResult(Game game, long seconds) {
        title.setText(game.hasNext() ? "Hoàn thành màn " + (game.levelIndex() + 1) : "Bạn đã tới màn cuối!");
        detail.setText(game.steps() + " bước   ·   " + game.pushes()
                + " lần đẩy   ·   " + GameHUD.formatTime(seconds));
        next.setVisible(game.hasNext());
    }
}
