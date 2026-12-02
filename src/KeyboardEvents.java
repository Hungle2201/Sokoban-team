import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

public final class KeyboardEvents {
    private KeyboardEvents() {}

    static void install(JComponent view, GraphicInterface ui) {
        bind(view, KeyEvent.VK_UP, "up", () -> ui.move(-1, 0));
        bind(view, KeyEvent.VK_W, "up", () -> ui.move(-1, 0));
        bind(view, KeyEvent.VK_DOWN, "down", () -> ui.move(1, 0));
        bind(view, KeyEvent.VK_S, "down", () -> ui.move(1, 0));
        bind(view, KeyEvent.VK_LEFT, "left", () -> ui.move(0, -1));
        bind(view, KeyEvent.VK_A, "left", () -> ui.move(0, -1));
        bind(view, KeyEvent.VK_RIGHT, "right", () -> ui.move(0, 1));
        bind(view, KeyEvent.VK_D, "right", () -> ui.move(0, 1));
        bind(view, KeyEvent.VK_Z, "undo", ui::undo);
        bind(view, KeyEvent.VK_R, "reset", ui::reset);
        bind(view, KeyEvent.VK_ESCAPE, "menu", ui::showMenu);
        bind(view, KeyEvent.VK_F11, "fullscreen", ui::toggleFullScreen);
    }

    private static void bind(JComponent view, int key, String action, Runnable run) {
        view.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key, 0), action);
        if (view.getActionMap().get(action) == null) {
            view.getActionMap().put(action, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent event) {
                    run.run();
                }
            });
        }
    }
}
