package programs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.battle.heroes.army.Unit;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

class SuitableForAttackUnitsFinderImplTest {
    private final SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();

    @Test
    void playerUnitCoveredFromLeftIsNotSuitable() {
        Unit front = TestUnits.at(24, 5);
        Unit covered = TestUnits.at(25, 5);
        Unit open = TestUnits.at(25, 7);

        List<Unit> result = finder.getSuitableUnits(
                List.of(List.of(front), List.of(covered, open), List.of()), false);

        assertEquals(Set.of(front, open), Set.copyOf(result));
    }

    @Test
    void computerUnitCoveredFromRightIsNotSuitable() {
        Unit covered = TestUnits.at(1, 5);
        Unit front = TestUnits.at(2, 5);
        Unit open = TestUnits.at(0, 3);

        List<Unit> result = finder.getSuitableUnits(
                List.of(List.of(open), List.of(covered), List.of(front)), true);

        assertEquals(Set.of(front, open), Set.copyOf(result));
    }

    @Test
    void onlyFrontOfFullLineIsSuitable() {
        Unit first = TestUnits.at(24, 5);
        Unit second = TestUnits.at(25, 5);
        Unit third = TestUnits.at(26, 5);
        List<List<Unit>> rows = List.of(List.of(first), List.of(second), List.of(third));

        assertEquals(List.of(first), finder.getSuitableUnits(rows, false));
        assertEquals(List.of(third), finder.getSuitableUnits(rows, true));
    }

    @Test
    void unitBehindGapIsSuitable() {
        Unit front = TestUnits.at(24, 5);
        Unit back = TestUnits.at(26, 5);

        List<Unit> result = finder.getSuitableUnits(
                List.of(List.of(front), List.of(), List.of(back)), false);

        assertEquals(Set.of(front, back), Set.copyOf(result));
    }

    @Test
    void deadUnitIsNotTargetAndDoesNotCover() {
        Unit dead = TestUnits.deadAt(24, 5);
        Unit alive = TestUnits.at(25, 5);

        assertEquals(List.of(alive),
                finder.getSuitableUnits(List.of(List.of(dead), List.of(alive), List.of()), false));
    }

    @Test
    void noUnitsGiveEmptyList() {
        assertTrue(finder.getSuitableUnits(List.of(List.of(), List.of(), List.of()), true).isEmpty());
        assertTrue(finder.getSuitableUnits(List.of(), false).isEmpty());
        assertTrue(finder.getSuitableUnits(
                List.of(List.of(TestUnits.deadAt(24, 1)), List.of(), List.of()), false).isEmpty());
    }
}
