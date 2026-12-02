import java.util.ArrayList;
import java.util.List;

public class Game {
    public enum Move { BLOCKED, WALKED, PUSHED, WON }

    private record Step(int row, int column, boolean pushed, char direction) {}

    private final List<Level> levels = new ArrayList<>();
    private final List<Step> history = new ArrayList<>();
    private Level current;
    private int index;
    private int pushes;

    public Game(LevelLector lector) {
        Level level;
        while ((level = lector.readNextLevel()) != null) {
            levels.add(level);
        }
        if (levels.isEmpty()) {
            throw new IllegalArgumentException("No levels available");
        }
        select(0);
    }

    public Level level() { return current; }
    public int levelIndex() { return index; }
    public int levelCount() { return levels.size(); }
    public int steps() { return history.size(); }
    public int pushes() { return pushes; }
    public boolean hasNext() { return index + 1 < levels.size(); }

    public String levelName(int levelIndex) {
        String name = levels.get(levelIndex).name();
        return name == null || name.isBlank() ? "Màn " + (levelIndex + 1) : name;
    }

    public void select(int levelIndex) {
        Level fresh = levels.get(levelIndex).copy();
        current = fresh;
        index = levelIndex;
        pushes = 0;
        history.clear();
    }

    public boolean nextLevel() {
        if (!hasNext()) {
            return false;
        }
        select(index + 1);
        return true;
    }

    public int playerL() { return current.playerL(); }
    public int playerC() { return current.playerC(); }

    public Move move(int row, int column) {
        if (current.isFinished() || Math.abs((long) row) + Math.abs((long) column) != 1) {
            return Move.BLOCKED;
        }
        int targetRow = playerL() + row;
        int targetColumn = playerC() + column;
        boolean pushed = targetRow >= 0 && targetColumn >= 0
                && targetRow < current.lines() && targetColumn < current.columns()
                && current.hasBox(targetRow, targetColumn);
        if (!current.move(row, column)) {
            return Move.BLOCKED;
        }
        if (pushed) {
            pushes++;
        }
        char direction = row < 0 ? 'U' : row > 0 ? 'D' : column < 0 ? 'L' : 'R';
        history.add(new Step(row, column, pushed, direction));
        return current.isFinished() ? Move.WON : pushed ? Move.PUSHED : Move.WALKED;
    }

    public boolean undo() {
        if (history.isEmpty()) {
            return false;
        }
        Step step = history.remove(history.size() - 1);
        int row = playerL();
        int column = playerC();
        current.delete(Level.PLAYER, row, column);
        if (step.pushed()) {
            current.delete(Level.BOX, row + step.row(), column + step.column());
            current.addBox(row, column);
            pushes--;
        }
        current.addPlayer(row - step.row(), column - step.column());
        return true;
    }

    public String moveHistory() {
        StringBuilder directions = new StringBuilder(history.size());
        for (Step step : history) {
            directions.append(step.direction());
        }
        return directions.toString();
    }

    public void restore(int levelIndex, String directions) {
        int previousIndex = index;
        int previousPushes = pushes;
        Level previousLevel = current;
        List<Step> previousHistory = new ArrayList<>(history);
        select(levelIndex);
        try {
            for (int i = 0; i < directions.length(); i++) {
                Move result = switch (directions.charAt(i)) {
                    case 'U' -> move(-1, 0);
                    case 'D' -> move(1, 0);
                    case 'L' -> move(0, -1);
                    case 'R' -> move(0, 1);
                    default -> Move.BLOCKED;
                };
                if (result == Move.BLOCKED) {
                    throw new IllegalArgumentException("Invalid saved move " + (i + 1));
                }
            }
        } catch (IllegalArgumentException e) {
            index = previousIndex;
            current = previousLevel;
            pushes = previousPushes;
            history.clear();
            history.addAll(previousHistory);
            throw e;
        }
    }
}
