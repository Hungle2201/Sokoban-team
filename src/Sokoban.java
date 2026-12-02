import Global.Configuration;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Sokoban {
    public static void main(String[] args) {
        try (LevelLector reader = new LevelLector(Configuration.charge("Levels.txt"))) {
            GraphicInterface.start(new Game(reader));
        } catch (RuntimeException e) {
            Configuration.instance().logger().severe(e.toString());
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    e.getMessage(), "Không thể mở Sokoban", JOptionPane.ERROR_MESSAGE));
        }
    }
}
