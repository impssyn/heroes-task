package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Ищет юнитов, до которых можно добраться: соседняя клетка со стороны атакующего свободна.
 * Сложность O(n), где n это число юнитов во всех рядах.
 */
public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> suitableUnits = new ArrayList<>();
        int rowCount = unitsByRow.size();

        // Левую армию атакуют справа, правую слева. Идём от ближнего к атакующему ряда к дальнему
        int step = isLeftArmyTarget ? -1 : 1;
        int row = isLeftArmyTarget ? rowCount - 1 : 0;

        // Координаты y живых юнитов предыдущего ряда, именно они закрывают текущий
        Set<Integer> coveredY = Set.of();
        for (int i = 0; i < rowCount; i++, row += step) {
            Set<Integer> occupiedY = new HashSet<>();
            for (Unit unit : unitsByRow.get(row)) {
                // Игра передаёт и погибших юнитов, они не цель и никого не закрывают
                if (unit == null || !unit.isAlive()) {
                    continue;
                }
                occupiedY.add(unit.getyCoordinate());
                if (!coveredY.contains(unit.getyCoordinate())) {
                    suitableUnits.add(unit);
                }
            }
            coveredY = occupiedY;
        }
        return suitableUnits;
    }
}
