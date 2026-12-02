import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GraphicsDevice;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class GraphicInterface implements Runnable {
    private enum Screen { MENU, SELECT, GAME, VICTORY }

    private final Game game;
    private final SaveManager saves;
    private final AudioManager audio = new AudioManager();
    private final CardLayout layout = new CardLayout();
    private final JPanel root = new JPanel(layout);
    private final MainMenu menu;
    private final GameHUD hud;
    private final GraphicLevel board;
    private final VictoryScreen victory;
    private final Timer refreshTimer = new Timer(250, event -> refreshHud());

    private JFrame frame;
    private Screen screen;
    private long elapsedAtStart;
    private long startedAt;

    GraphicInterface(Game game, SaveManager saves) {
        this.game = game;
        this.saves = saves;
        menu = new MainMenu(() -> startLevel(0), () -> show(Screen.SELECT), this::resume, this::exit);
        hud = new GameHUD(this::undo, this::reset, this::toggleSound, this::showMenu);
        board = new GraphicLevel(game);
        board.addMouseListener(new MouseEvents(board, game, this));
        victory = new VictoryScreen(() -> {
            if (game.nextLevel()) {
                beginPlaying(0);
            }
        }, () -> startLevel(game.levelIndex()), this::showMenu);

        root.add(menu, Screen.MENU.name());
        root.add(createLevelSelect(), Screen.SELECT.name());
        root.add(createGameScreen(), Screen.GAME.name());
        root.add(victory, Screen.VICTORY.name());
        KeyboardEvents.install(root, this);
        showMenu();
    }

    public static void start(Game game) {
        SwingUtilities.invokeLater(() -> new GraphicInterface(game,
                new SaveManager(Path.of(System.getProperty("user.home"), ".sokoban-java", "progress.properties")))
                .run());
    }

    @Override
    public void run() {
        frame = new JFrame("Sokoban — Java 2D");
        frame.setContentPane(content());
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) {
                exit();
            }
        });
        frame.setMinimumSize(new Dimension(820, 540));
        frame.setSize(1040, 680);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    JPanel content() {
        return root;
    }

    private JPanel createLevelSelect() {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(Theme.BACKGROUND);
        page.setBorder(BorderFactory.createEmptyBorder(30, 54, 30, 54));
        page.add(Theme.label("Chọn màn", 34, true, Theme.TEXT), BorderLayout.NORTH);
        DefaultListModel<String> levels = new DefaultListModel<>();
        for (int i = 0; i < game.levelCount(); i++) {
            levels.addElement(String.format("%02d   %s", i + 1, game.levelName(i)));
        }
        JList<String> choices = new JList<>(levels);
        choices.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        choices.setSelectedIndex(0);
        choices.setFixedCellHeight(34);
        choices.setBackground(Theme.PANEL);
        choices.setForeground(Theme.TEXT);
        choices.setSelectionBackground(Theme.ACCENT);
        choices.setSelectionForeground(Theme.BACKGROUND);
        choices.setFont(choices.getFont().deriveFont(16f));
        JScrollPane scroll = new JScrollPane(choices);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.OUTLINE));
        page.add(scroll, BorderLayout.CENTER);

        Runnable startChoice = () -> {
            if (choices.getSelectedIndex() >= 0) {
                startLevel(choices.getSelectedIndex());
            }
        };
        choices.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "play");
        choices.getActionMap().put("play", new javax.swing.AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent event) {
                startChoice.run();
            }
        });
        choices.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent event) {
                int index = choices.locationToIndex(event.getPoint());
                if (event.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(event)
                        && index >= 0 && choices.getCellBounds(index, index).contains(event.getPoint())) {
                    startChoice.run();
                }
            }
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(Theme.button("Chơi màn này", true, startChoice));
        buttons.add(Theme.button("Quay lại", false, this::showMenu));
        page.add(buttons, BorderLayout.SOUTH);
        return page;
    }

    private JPanel createGameScreen() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(Theme.BACKGROUND);
        page.add(hud, BorderLayout.NORTH);
        page.add(board, BorderLayout.CENTER);
        JLabel guide = Theme.label("Phím mũi tên, WASD hoặc nhấp ô kề  ·  Z hoàn tác  ·  R chơi lại  ·  Esc menu  ·  F11 toàn màn hình",
                13, false, Theme.MUTED);
        guide.setHorizontalAlignment(JLabel.CENTER);
        guide.setBorder(BorderFactory.createEmptyBorder(8, 14, 19, 14));
        page.add(guide, BorderLayout.SOUTH);
        return page;
    }

    private void startLevel(int index) {
        game.select(index);
        beginPlaying(0);
    }

    private void beginPlaying(long seconds) {
        elapsedAtStart = seconds;
        startedAt = System.nanoTime();
        show(Screen.GAME);
        refreshHud();
        board.repaint();
    }

    private void show(Screen next) {
        screen = next;
        layout.show(root, next.name());
        if (next == Screen.GAME) {
            refreshTimer.start();
        } else {
            refreshTimer.stop();
        }
        audio.setPlaying(next == Screen.GAME);
    }

    void showMenu() {
        if (screen == Screen.GAME && !saveProgress(seconds())) {
            return;
        }
        menu.setCanResume(saves.exists());
        show(Screen.MENU);
    }

    void move(int row, int column) {
        if (screen != Screen.GAME) {
            return;
        }
        Game.Move result = game.move(row, column);
        switch (result) {
            case BLOCKED -> { return; }
            case WALKED -> audio.play("step");
            case PUSHED -> audio.play("push");
            case WON -> {
                long elapsed = seconds();
                saveProgress(elapsed);
                showVictory(elapsed);
                audio.play("win");
                return;
            }
        }
        board.repaint();
        refreshHud();
    }

    void undo() {
        if (screen == Screen.GAME && game.undo()) {
            board.repaint();
            refreshHud();
        }
    }

    void reset() {
        if (screen == Screen.GAME) {
            startLevel(game.levelIndex());
        }
    }

    private void showVictory(long elapsed) {
        victory.updateResult(game, elapsed);
        show(Screen.VICTORY);
    }

    private boolean saveProgress(long elapsed) {
        try {
            saves.save(new SaveManager.Progress(game.levelIndex(), game.moveHistory(), elapsed));
            return true;
        } catch (IOException | SecurityException e) {
            alert("Không thể lưu tiến trình", e);
            return false;
        }
    }

    private void resume() {
        try {
            SaveManager.Progress progress = saves.load();
            game.restore(progress.level(), progress.moves());
            if (game.level().isFinished()) {
                showVictory(progress.seconds());
            } else {
                beginPlaying(progress.seconds());
            }
        } catch (IOException | IllegalArgumentException | IndexOutOfBoundsException | SecurityException e) {
            alert("Không thể mở tiến trình đã lưu", e);
        }
    }

    private void alert(String title, Exception e) {
        JOptionPane.showMessageDialog(root, e.getMessage(), title, JOptionPane.ERROR_MESSAGE);
    }

    private void refreshHud() {
        hud.refresh(game, seconds(), audio.enabled());
    }

    private long seconds() {
        return elapsedAtStart + (System.nanoTime() - startedAt) / 1_000_000_000L;
    }

    private void toggleSound() {
        audio.toggle();
        refreshHud();
    }

    void toggleFullScreen() {
        if (frame != null) {
            GraphicsDevice device = frame.getGraphicsConfiguration().getDevice();
            device.setFullScreenWindow(device.getFullScreenWindow() == frame ? null : frame);
        }
    }

    private void exit() {
        if (screen == Screen.GAME && !saveProgress(seconds())) {
            return;
        }
        refreshTimer.stop();
        audio.close();
        if (frame != null) {
            GraphicsDevice device = frame.getGraphicsConfiguration().getDevice();
            if (device.getFullScreenWindow() == frame) {
                device.setFullScreenWindow(null);
            }
            frame.dispose();
        }
    }
}
