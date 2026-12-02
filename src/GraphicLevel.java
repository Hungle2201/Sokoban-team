import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import javax.swing.JComponent;

public class GraphicLevel extends JComponent {
    private record BoardBounds(int x, int y, int cell) {}

    private final Game game;

    public GraphicLevel(Game game) {
        this.game = game;
    }

    private BoardBounds boundsFor(int rows, int columns) {
        int cell = Math.min(Math.max(0, getWidth() - 44) / columns,
                Math.max(0, getHeight() - 44) / rows);
        cell = Math.min(cell, 88);
        return new BoardBounds((getWidth() - cell * columns) / 2,
                (getHeight() - cell * rows) / 2, cell);
    }

    Point tileAt(int x, int y) {
        Level level = game.level();
        BoardBounds board = boundsFor(level.lines(), level.columns());
        if (board.cell() <= 0 || x < board.x() || y < board.y()) {
            return null;
        }
        int column = (x - board.x()) / board.cell();
        int row = (y - board.y()) / board.cell();
        return column < level.columns() && row < level.lines() ? new Point(column, row) : null;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Level level = game.level();
        BoardBounds board = boundsFor(level.lines(), level.columns());
        if (board.cell() <= 0) {
            return;
        }
        Graphics2D draw = (Graphics2D) graphics.create();
        draw.translate(board.x(), board.y());
        draw.setColor(Theme.OUTLINE);
        draw.fillRoundRect(-9, -9, level.columns() * board.cell() + 18,
                level.lines() * board.cell() + 18, 14, 14);
        for (int row = 0; row < level.lines(); row++) {
            for (int column = 0; column < level.columns(); column++) {
                boolean target = level.hasTarget(row, column);
                char tile = level.hasWall(row, column) ? '#'
                        : level.hasBox(row, column) ? (target ? '*' : '$')
                        : level.hasPlayer(row, column) ? (target ? '+' : '@')
                        : target ? '.' : ' ';
                drawTile(draw, column * board.cell(), row * board.cell(), board.cell(), tile,
                        (row + column) % 2 == 0);
            }
        }
        draw.dispose();
    }

    static void drawTile(Graphics2D graphics, int x, int y, int size, char tile, boolean alternate) {
        Graphics2D draw = (Graphics2D) graphics.create();
        draw.translate(x, y);
        draw.scale(size / 32.0, size / 32.0);
        draw.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        draw.setColor(alternate ? new Color(33, 53, 70) : new Color(37, 58, 76));
        draw.fillRect(0, 0, 32, 32);

        if (tile == '#') {
            draw.setColor(new Color(50, 75, 94));
            draw.fillRoundRect(1, 1, 30, 30, 5, 5);
            draw.setColor(new Color(87, 118, 136));
            draw.fillRoundRect(2, 2, 28, 24, 4, 4);
            draw.setColor(new Color(111, 142, 156));
            draw.drawLine(5, 4, 26, 4);
            draw.setColor(new Color(72, 102, 121));
            draw.drawLine(2, 15, 29, 15);
            draw.drawLine(18, 4, 18, 15);
            draw.drawLine(11, 15, 11, 24);
        }
        if (tile == '.' || tile == '+') {
            draw.setColor(new Color(99, 215, 182));
            draw.setStroke(new BasicStroke(1.6f));
            draw.drawRoundRect(6, 6, 19, 19, 6, 6);
            draw.fillOval(14, 14, 4, 4);
        }
        if (tile == '$' || tile == '*') {
            boolean parked = tile == '*';
            draw.setColor(new Color(14, 27, 38));
            draw.fillRoundRect(4, 6, 26, 24, 5, 5);
            draw.setColor(parked ? new Color(108, 213, 170) : new Color(225, 153, 68));
            draw.fillRoundRect(3, 3, 26, 25, 5, 5);
            draw.setColor(parked ? new Color(38, 119, 91) : new Color(139, 78, 40));
            draw.drawRoundRect(6, 6, 19, 18, 3, 3);
            draw.setStroke(new BasicStroke(2.1f));
            if (parked) {
                draw.drawLine(11, 15, 15, 19);
                draw.drawLine(15, 19, 22, 11);
            } else {
                draw.drawLine(8, 8, 24, 23);
                draw.drawLine(24, 8, 8, 23);
            }
        }
        if (tile == '@' || tile == '+') {
            draw.setColor(new Color(12, 27, 40, 180));
            draw.fillOval(5, 23, 22, 6);
            draw.setColor(new Color(105, 178, 234));
            draw.fillRoundRect(7, 13, 18, 14, 7, 7);
            draw.setColor(Theme.TEXT);
            draw.fillRoundRect(5, 5, 22, 14, 7, 7);
            draw.setColor(Theme.BACKGROUND);
            draw.fillRoundRect(8, 8, 16, 8, 5, 5);
            draw.setColor(new Color(132, 227, 226));
            draw.fillOval(11, 10, 3, 3);
            draw.fillOval(18, 10, 3, 3);
        }
        draw.dispose();
    }
}
