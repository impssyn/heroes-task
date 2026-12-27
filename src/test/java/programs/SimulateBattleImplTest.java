package programs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.Program;

import java.lang.reflect.Field;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SimulateBattleImplTest {
    private final SimulateBattleImpl battle = new SimulateBattleImpl();
    private final List<String> moves = new ArrayList<>();

    @BeforeEach
    void setLog() throws ReflectiveOperationException {
        PrintBattleLog log = (unit, target) ->
                moves.add(unit.getName() + ">" + (target == null ? "-" : target.getName()));
        Field field = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(battle, log);
    }

    @Test
    void strongestMoveFirstAndArmiesAlternate() throws InterruptedException {
        Unit p1 = unit("p1", 1, 1);
        Unit p2 = unit("p2", 1, 3);
        Unit p3 = unit("p3", 1, 2);
        Unit c1 = unit("c1", 6, 1);
        Unit c2 = unit("c2", 100, 5);
        hits(p1, () -> c1);
        hits(p2, () -> c1);
        hits(p3, () -> c1);
        hits(c1, () -> null);
        hits(c2, () -> c2.getHealth() == 100 && !c1.isAlive() ? kill(p1, p2, p3) : null);

        battle.simulate(army(p1, p2, p3), army(c1, c2));

        // c1 погибает от последнего удара первого раунда, второй раунд начинается без него
        assertEquals(List.of("p2>c1", "c2>-", "p3>c1", "c1>-", "p1>c1"), moves.subList(0, 5));
        assertEquals(List.of("p2>c1", "c2>p1"), moves.subList(5, 7));
        assertEquals(7, moves.size());
    }

    @Test
    void unitKilledBeforeItsMoveSkipsIt() throws InterruptedException {
        Unit p1 = unit("p1", 10, 5);
        Unit p2 = unit("p2", 10, 1);
        Unit c1 = unit("c1", 5, 4);
        Unit c2 = unit("c2", 1, 3);
        hits(p1, () -> c1);
        hits(p2, () -> c2);
        hits(c1, () -> p1);
        hits(c2, () -> p1);

        battle.simulate(army(p1, p2), army(c1, c2));

        // Вместо погибшего c1 сразу ходит c2
        assertEquals(List.of("p1>c1", "c2>p1", "p2>c2"), moves);
    }

    @Test
    void biggerArmyFinishesRoundAlone() throws InterruptedException {
        Unit p1 = unit("p1", 10, 5);
        Unit p2 = unit("p2", 10, 4);
        Unit p3 = unit("p3", 10, 3);
        Unit c1 = unit("c1", 12, 1);
        hits(p1, () -> c1);
        hits(p2, () -> c1);
        hits(p3, () -> c1);
        hits(c1, () -> p1);

        battle.simulate(army(p1, p2, p3), army(c1));

        assertEquals(List.of("p1>c1", "c1>p1", "p2>c1", "p3>c1"), moves);
    }

    @Test
    void battleWithoutTargetsStops() {
        Unit p1 = unit("p1", 10, 5);
        Unit c1 = unit("c1", 10, 5);
        hits(p1, () -> null);
        hits(c1, () -> null);

        assertTimeoutPreemptively(Duration.ofSeconds(5),
                () -> battle.simulate(army(p1), army(c1)));
        assertTrue(p1.isAlive() && c1.isAlive());
    }

    @Test
    void emptyArmyMeansNoBattle() throws InterruptedException {
        Unit p1 = unit("p1", 10, 5);
        hits(p1, () -> null);

        battle.simulate(army(p1), army());

        assertTrue(moves.isEmpty());
    }

    @Test
    void armyListsAreNotChanged() throws InterruptedException {
        Unit p1 = unit("p1", 10, 1);
        Unit p2 = unit("p2", 10, 5);
        Unit c1 = unit("c1", 1, 5);
        hits(p1, () -> c1);
        hits(p2, () -> c1);
        hits(c1, () -> p1);
        Army player = army(p1, p2);
        Army computer = army(c1);

        battle.simulate(player, computer);

        assertEquals(List.of(p1, p2), player.getUnits());
        assertEquals(List.of(c1), computer.getUnits());
    }

    @Test
    void realBattlesEndWithOneArmyAlive() throws InterruptedException {
        GeneratePresetImpl generator = new GeneratePresetImpl();
        for (int i = 0; i < 100; i++) {
            Army computer = generator.generate(TestUnits.gameTypes(), 1500);
            Army player = generator.generate(TestUnits.gameTypes(), 1500);
            player.getUnits().forEach(unit -> unit.setxCoordinate(26 - unit.getxCoordinate()));
            TestUnits.setPrograms(player, computer);

            battle.simulate(player, computer);

            assertFalse(hasAlive(player) && hasAlive(computer));
            assertTrue(hasAlive(player) || hasAlive(computer));
        }
    }

    @Test
    void bigArmiesAreFast() {
        List<Unit> player = new ArrayList<>();
        List<Unit> computer = new ArrayList<>();
        int size = 100_000;
        for (int i = 0; i < size; i++) {
            player.add(unit("p" + i, 10, 1 + i % 5));
            computer.add(unit("c" + i, 10, 1 + i % 5));
        }
        for (int i = 0; i < size; i++) {
            Unit p = player.get(i);
            Unit c = computer.get(i);
            hits(p, () -> c.isAlive() ? c : null);
            hits(c, () -> p.isAlive() ? p : null);
        }

        assertTimeoutPreemptively(Duration.ofSeconds(10),
                () -> battle.simulate(new Army(player), new Army(computer)));
    }

    private static boolean hasAlive(Army army) {
        return army.getUnits().stream().anyMatch(Unit::isAlive);
    }

    private static Unit unit(String name, int health, int attack) {
        return TestUnits.unit(name, "Knight", health, attack, 10, 0, 0);
    }

    private static Army army(Unit... units) {
        return new Army(new ArrayList<>(List.of(units)));
    }

    private static Unit kill(Unit... units) {
        for (Unit unit : units) {
            unit.setAlive(false);
        }
        return units[0];
    }

    /** Программа, которая бьёт указанную цель. */
    private static void hits(Unit unit, Supplier<Unit> targetSupplier) {
        unit.setProgram(new Program(unit, null, null, null) {
            @Override
            public Unit attack() {
                Unit target = targetSupplier.get();
                if (target != null) {
                    target.setHealth(target.getHealth() - unit.getBaseAttack());
                    if (target.getHealth() <= 0) {
                        target.setAlive(false);
                    }
                }
                return target;
            }
        });
    }
}
