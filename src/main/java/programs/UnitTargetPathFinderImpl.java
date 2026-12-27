package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * Ищет кратчайший путь алгоритмом A*. Шаг в любую из восьми сторон стоит 1.
 * Сложность O(WIDTH * HEIGHT): вместо кучи используется массив корзин по оценке длины пути.
 */
public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;
    private static final int CELLS = WIDTH * HEIGHT;

    /** Восемь сторон по кругу. */
    private static final int[][] DIRECTIONS = {
            {-1, -1}, {0, -1}, {1, -1}, {1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();
        if (!isInside(startX, startY) || !isInside(targetX, targetY)) {
            return new ArrayList<>();
        }

        int start = index(startX, startY);
        int target = index(targetX, targetY);
        boolean[] closed = occupiedCells(existingUnitList);
        closed[start] = false;
        closed[target] = false;

        int[] distance = new int[CELLS];
        Arrays.fill(distance, Integer.MAX_VALUE);
        int[] previous = new int[CELLS];
        Arrays.fill(previous, -1);

        // buckets.get(f) хранит клетки с оценкой f = пройдено + осталось минимум
        List<Deque<Integer>> buckets = new ArrayList<>();
        distance[start] = 0;
        push(buckets, estimate(startX, startY, targetX, targetY), start);

        // Оценка вдоль пути не убывает, поэтому к пройденным корзинам возвращаться не нужно
        for (int f = 0; f < buckets.size(); f++) {
            Deque<Integer> bucket = buckets.get(f);
            while (!bucket.isEmpty()) {
                int cell = bucket.pop();
                if (cell == target) {
                    return restorePath(previous, target);
                }
                if (closed[cell]) {
                    continue;
                }
                closed[cell] = true;

                int cellX = cell % WIDTH;
                int cellY = cell / WIDTH;
                int nextDistance = distance[cell] + 1;
                // Шаг прямо к цели кладём последним: корзина работает как стек, он проверится первым
                int towardsTarget = directionTo(targetX - cellX, targetY - cellY);
                for (int i = 1; i <= DIRECTIONS.length; i++) {
                    int[] direction = DIRECTIONS[(towardsTarget + i) % DIRECTIONS.length];
                    int x = cellX + direction[0];
                    int y = cellY + direction[1];
                    if (!isInside(x, y)) {
                        continue;
                    }
                    int next = index(x, y);
                    if (!closed[next] && nextDistance < distance[next]) {
                        distance[next] = nextDistance;
                        previous[next] = cell;
                        push(buckets, nextDistance + estimate(x, y, targetX, targetY), next);
                    }
                }
            }
        }
        return new ArrayList<>();
    }

    /** Клетки, занятые живыми юнитами. Погибшие проходу не мешают. */
    private boolean[] occupiedCells(List<Unit> units) {
        boolean[] occupied = new boolean[CELLS];
        for (Unit unit : units) {
            if (unit.isAlive() && isInside(unit.getxCoordinate(), unit.getyCoordinate())) {
                occupied[index(unit.getxCoordinate(), unit.getyCoordinate())] = true;
            }
        }
        return occupied;
    }

    /** Расстояние Чебышёва: столько шагов нужно на пустом поле, если можно ходить по диагонали. */
    private int estimate(int x, int y, int targetX, int targetY) {
        return Math.max(Math.abs(x - targetX), Math.abs(y - targetY));
    }

    private int directionTo(int dx, int dy) {
        int i = 0;
        while (DIRECTIONS[i][0] != Integer.signum(dx) || DIRECTIONS[i][1] != Integer.signum(dy)) {
            i++;
        }
        return i;
    }

    private void push(List<Deque<Integer>> buckets, int f, int cell) {
        while (buckets.size() <= f) {
            buckets.add(new ArrayDeque<>());
        }
        buckets.get(f).push(cell);
    }

    private List<Edge> restorePath(int[] previous, int target) {
        List<Edge> path = new ArrayList<>();
        for (int cell = target; cell != -1; cell = previous[cell]) {
            path.add(new Edge(cell % WIDTH, cell / WIDTH));
        }
        Collections.reverse(path);
        return path;
    }

    private boolean isInside(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    private int index(int x, int y) {
        return y * WIDTH + x;
    }
}
