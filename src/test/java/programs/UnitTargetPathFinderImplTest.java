package programs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

class UnitTargetPathFinderImplTest {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    private final UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();

    @Test
    void exampleFromTask() {
        assertEquals(List.of("1:2", "0:1", "0:0"),
                coordinates(find(TestUnits.at(1, 2), TestUnits.at(0, 0), List.of())));
    }

    @Test
    void straightPathOnEmptyField() {
        List<Edge> path = find(TestUnits.at(24, 10), TestUnits.at(2, 10), List.of());

        assertEquals(23, path.size());
        assertTrue(path.stream().allMatch(edge -> edge.getY() == 10));
    }

    @Test
    void wallIsBypassedThroughGap() {
        List<Unit> wall = new ArrayList<>();
        for (int y = 0; y < HEIGHT - 1; y++) {
            wall.add(TestUnits.at(10, y));
        }

        List<Edge> path = find(TestUnits.at(24, 0), TestUnits.at(2, 0), wall);

        assertEquals(41, path.size());
        assertTrue(coordinates(path).contains("10:20"));
    }

    @Test
    void noPathThroughSolidWall() {
        List<Unit> wall = new ArrayList<>();
        for (int y = 0; y < HEIGHT; y++) {
            wall.add(TestUnits.at(10, y));
        }

        assertTrue(find(TestUnits.at(24, 0), TestUnits.at(2, 0), wall).isEmpty());
    }

    @Test
    void surroundedUnitHasNoPath() {
        List<Unit> neighbours = List.of(TestUnits.at(1, 0), TestUnits.at(1, 1), TestUnits.at(0, 1));

        assertTrue(find(TestUnits.at(0, 0), TestUnits.at(24, 0), neighbours).isEmpty());
    }

    @Test
    void deadUnitsDoNotBlock() {
        List<Unit> dead = new ArrayList<>();
        for (int y = 0; y < HEIGHT; y++) {
            dead.add(TestUnits.deadAt(10, y));
        }

        assertEquals(23, find(TestUnits.at(24, 0), TestUnits.at(2, 0), dead).size());
    }

    @Test
    void lengthMatchesBreadthFirstSearchOnRandomFields() {
        Random random = new Random(42);
        for (int i = 0; i < 2000; i++) {
            boolean[][] occupied = new boolean[WIDTH][HEIGHT];
            List<Unit> obstacles = new ArrayList<>();
            Unit attacker = TestUnits.at(random.nextInt(WIDTH), random.nextInt(HEIGHT));
            Unit target = TestUnits.at(random.nextInt(WIDTH), random.nextInt(HEIGHT));
            double density = random.nextDouble() * 0.8;
            for (int x = 0; x < WIDTH; x++) {
                for (int y = 0; y < HEIGHT; y++) {
                    boolean isEnd = isAt(attacker, x, y) || isAt(target, x, y);
                    if (!isEnd && random.nextDouble() < density) {
                        occupied[x][y] = true;
                        obstacles.add(TestUnits.at(x, y));
                    }
                }
            }

            List<Edge> path = find(attacker, target, obstacles);

            assertEquals(shortestLength(attacker, target, occupied), path.size());
            assertPathIsValid(path, attacker, target, occupied);
        }
    }

    private void assertPathIsValid(List<Edge> path, Unit from, Unit to, boolean[][] occupied) {
        if (path.isEmpty()) {
            return;
        }
        assertTrue(isAt(from, path.get(0).getX(), path.get(0).getY()));
        assertTrue(isAt(to, path.get(path.size() - 1).getX(), path.get(path.size() - 1).getY()));
        for (int i = 0; i < path.size(); i++) {
            Edge edge = path.get(i);
            assertTrue(!occupied[edge.getX()][edge.getY()]);
            if (i > 0) {
                Edge before = path.get(i - 1);
                assertEquals(1, Math.max(Math.abs(edge.getX() - before.getX()),
                        Math.abs(edge.getY() - before.getY())));
            }
        }
    }

    /** Число клеток кратчайшего пути обычным поиском в ширину, 0 если пути нет. */
    private int shortestLength(Unit from, Unit to, boolean[][] occupied) {
        int[][] length = new int[WIDTH][HEIGHT];
        Deque<int[]> queue = new ArrayDeque<>();
        length[from.getxCoordinate()][from.getyCoordinate()] = 1;
        queue.add(new int[] {from.getxCoordinate(), from.getyCoordinate()});
        while (!queue.isEmpty()) {
            int[] cell = queue.poll();
            for (int x = Math.max(0, cell[0] - 1); x <= Math.min(WIDTH - 1, cell[0] + 1); x++) {
                for (int y = Math.max(0, cell[1] - 1); y <= Math.min(HEIGHT - 1, cell[1] + 1); y++) {
                    if (!occupied[x][y] && length[x][y] == 0) {
                        length[x][y] = length[cell[0]][cell[1]] + 1;
                        queue.add(new int[] {x, y});
                    }
                }
            }
        }
        return length[to.getxCoordinate()][to.getyCoordinate()];
    }

    private boolean isAt(Unit unit, int x, int y) {
        return unit.getxCoordinate() == x && unit.getyCoordinate() == y;
    }

    /** Игра передаёт в списке и самих участников атаки, поэтому тесты делают так же. */
    private List<Edge> find(Unit attacker, Unit target, List<Unit> others) {
        List<Unit> all = new ArrayList<>(others);
        all.add(attacker);
        all.add(target);
        return finder.getTargetPath(attacker, target, all);
    }

    private List<String> coordinates(List<Edge> path) {
        return path.stream().map(edge -> edge.getX() + ":" + edge.getY()).toList();
    }
}
