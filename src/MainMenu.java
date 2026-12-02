import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;

public class MainMenu extends JPanel {
    private final JButton resume;

    public MainMenu(Runnable play, Runnable choose, Runnable continueGame, Runnable exit) {
        super(new BorderLayout(30, 0));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(34, 42, 34, 42));

        JPanel options = new JPanel();
        options.setOpaque(false);
        options.setLayout(new BoxLayout(options, BoxLayout.Y_AXIS));
        options.add(Box.createVerticalGlue());
        options.add(Theme.label("SOKOBAN", 52, true, Theme.TEXT));
        options.add(Box.createVerticalStrut(7));
        options.add(Theme.label("Đưa các thùng hàng vào đúng vị trí.", 16, false, Theme.MUTED));
        options.add(Box.createVerticalStrut(30));
        options.add(wideButton("Bắt đầu", true, play));
        options.add(Box.createVerticalStrut(9));
        resume = wideButton("Tiếp tục", false, continueGame);
        options.add(resume);
        options.add(Box.createVerticalStrut(9));
        options.add(wideButton("Chọn màn", false, choose));
        options.add(Box.createVerticalStrut(9));
        options.add(wideButton("Thoát", false, exit));
        options.add(Box.createVerticalGlue());
        add(options, BorderLayout.WEST);
        add(new MenuBoard(), BorderLayout.CENTER);
    }

    void setCanResume(boolean canResume) {
        resume.setEnabled(canResume);
    }

    private static JButton wideButton(String title, boolean primary, Runnable action) {
        JButton button = Theme.button(title, primary, action);
        button.setMaximumSize(new Dimension(270, 42));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        return button;
    }

    private static final class MenuBoard extends JComponent {
        @Override
        protected void paintComponent(Graphics graphics) {
            int size = Math.min(getWidth() / 7, getHeight() / 6);
            if (size <= 0) {
                return;
            }
            int x = (getWidth() - size * 6) / 2;
            int y = (getHeight() - size * 5) / 2;
            String[] preview = {"######", "# @ .#", "#$#  #", "#  * #", "######"};
            Graphics2D draw = (Graphics2D) graphics.create();
            draw.setColor(Theme.PANEL);
            draw.fillRoundRect(x - 10, y - 10, 6 * size + 20, 5 * size + 20, 22, 22);
            for (int row = 0; row < preview.length; row++) {
                for (int column = 0; column < preview[row].length(); column++) {
                    GraphicLevel.drawTile(draw, x + size * column, y + size * row, size,
                            preview[row].charAt(column), (row + column) % 2 == 0);
                }
            }
            draw.dispose();
        }
    }
}
