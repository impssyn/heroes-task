package programs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class GeneratePresetImplTest {
    private final GeneratePresetImpl generator = new GeneratePresetImpl();

    @Test
    void gameLimitIsSpentCompletely() {
        Army army = generator.generate(TestUnits.gameTypes(), 1500);

        assertEquals(Map.of("Knight", 11L, "Swordsman", 11L, "Pikeman", 11L, "Archer", 9L),
                countByType(army));
        assertEquals(1500, army.getPoints());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 19, 20, 75, 555, 1500, 10_000})
    void limitsAreRespected(int maxPoints) {
        Army army = generator.generate(TestUnits.gameTypes(), maxPoints);

        int cost = army.getUnits().stream().mapToInt(Unit::getCost).sum();
        assertEquals(cost, army.getPoints());
        assertTrue(cost <= maxPoints);
        assertTrue(countByType(army).values().stream().allMatch(count -> count <= 11));
    }

    @Test
    void attackPerCostIsMoreImportantThanHealthPerCost() {
        Unit strong = TestUnits.unit("Strong", "Strong", 1, 20, 10, 0, 0);
        Unit healthy = TestUnits.unit("Healthy", "Healthy", 100, 10, 10, 0, 0);

        Army army = generator.generate(List.of(healthy, strong), 120);

        assertEquals(Map.of("Strong", 11L, "Healthy", 1L), countByType(army));
    }

    @Test
    void unitsHaveUniqueNamesAndCellsOnLeftSide() {
        List<Unit> units = generator.generate(TestUnits.gameTypes(), 1500).getUnits();

        assertEquals(units.size(), units.stream().map(Unit::getName).distinct().count());
        assertEquals(units.size(), units.stream()
                .map(unit -> unit.getxCoordinate() + ":" + unit.getyCoordinate()).distinct().count());
        assertTrue(units.stream().allMatch(unit ->
                unit.getxCoordinate() >= 0 && unit.getxCoordinate() < 3
                        && unit.getyCoordinate() >= 0 && unit.getyCoordinate() < 21));
    }

    private Map<String, Long> countByType(Army army) {
        return army.getUnits().stream()
                .collect(Collectors.groupingBy(Unit::getUnitType, Collectors.counting()));
    }
}
