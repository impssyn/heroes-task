package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

/**
 * Жадно набирает армию компьютера, начиная с самых выгодных типов юнитов.
 * Сложность O(n log n + m), где n это число типов, m это число юнитов в армии.
 */
public class GeneratePresetImpl implements GeneratePreset {
    private static final int MAX_UNITS_PER_TYPE = 11;
    private static final int ARMY_WIDTH = 3;
    private static final int FIELD_HEIGHT = 21;

    /**
     * Сначала атака на очко, затем здоровье на очко. При равенстве берём более дорогой тип:
     * у него выше атака, поэтому он раньше ходит и быстрее выбивает противников.
     */
    private static final Comparator<Unit> BY_EFFICIENCY =
            Comparator.comparingDouble((Unit unit) -> (double) unit.getBaseAttack() / unit.getCost())
                    .thenComparingDouble(unit -> (double) unit.getHealth() / unit.getCost())
                    .thenComparingInt(Unit::getCost)
                    .reversed();

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> types = new ArrayList<>(unitList);
        types.sort(BY_EFFICIENCY);

        List<Edge> freeCells = shuffledCells();
        List<Unit> units = new ArrayList<>();
        int points = 0;
        for (Unit type : types) {
            int affordable = (maxPoints - points) / type.getCost();
            int count = Math.min(Math.min(MAX_UNITS_PER_TYPE, affordable), freeCells.size());
            for (int number = 1; number <= count; number++) {
                Edge cell = freeCells.remove(freeCells.size() - 1);
                units.add(createUnit(type, number, cell));
            }
            points += count * type.getCost();
        }

        Army army = new Army(units);
        army.setPoints(points);
        return army;
    }

    /** Клетки трёх левых столбцов поля в случайном порядке. */
    private List<Edge> shuffledCells() {
        List<Edge> cells = new ArrayList<>(ARMY_WIDTH * FIELD_HEIGHT);
        for (int x = 0; x < ARMY_WIDTH; x++) {
            for (int y = 0; y < FIELD_HEIGHT; y++) {
                cells.add(new Edge(x, y));
            }
        }
        Collections.shuffle(cells);
        return cells;
    }

    private Unit createUnit(Unit type, int number, Edge cell) {
        return new Unit(
                type.getUnitType() + " " + number,
                type.getUnitType(),
                type.getHealth(),
                type.getBaseAttack(),
                type.getCost(),
                type.getAttackType(),
                new HashMap<>(type.getAttackBonuses()),
                new HashMap<>(type.getDefenceBonuses()),
                cell.getX(),
                cell.getY());
    }
}
