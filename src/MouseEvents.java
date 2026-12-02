import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.SwingUtilities;

public class MouseEvents extends MouseAdapter {
    private final GraphicLevel board;
    private final Game game;
    private final GraphicInterface ui;

    public MouseEvents(GraphicLevel board, Game game, GraphicInterface ui) {
        this.board = board;
        this.game = game;
        this.ui = ui;
    }

    @Override
    public void mousePressed(MouseEvent event) {
        if (!SwingUtilities.isLeftMouseButton(event)) {
            return;
        }
        Point tile = board.tileAt(event.getX(), event.getY());
        if (tile == null) {
            return;
        }
        int row = tile.y - game.playerL();
        int column = tile.x - game.playerC();
        if (Math.abs(row) + Math.abs(column) == 1) {
            ui.move(row, column);
        }
    }
}
