package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Program;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;
import com.battle.heroes.army.programs.UnitTargetPathFinder;
import com.battle.heroes.army.programs.computer.ComputerArcherProgram;
import com.battle.heroes.army.programs.computer.ComputerKnightProgram;
import com.battle.heroes.army.programs.computer.ComputerPikemanProgram;
import com.battle.heroes.army.programs.computer.ComputerSwordsmanProgram;
import com.battle.heroes.army.programs.user.UserArcherProgram;
import com.battle.heroes.army.programs.user.UserKnightProgram;
import com.battle.heroes.army.programs.user.UserPikemanProgram;
import com.battle.heroes.army.programs.user.UserSwordsmanProgram;
import com.battle.heroes.util.GameSpeedUtil;

import java.util.HashMap;
import java.util.List;

/** Юниты с теми же характеристиками, что и в игре. */
final class TestUnits {
    private TestUnits() {
    }

    static Unit unit(String name, String type, int health, int attack, int cost, int x, int y) {
        String attackType = type.equals("Archer") ? "Ranged combat" : "Close combat";
        return new Unit(name, type, health, attack, cost, attackType,
                new HashMap<>(), new HashMap<>(), x, y);
    }

    static Unit at(int x, int y) {
        return unit("Knight " + x + ":" + y, "Knight", 30, 5, 50, x, y);
    }

    static Unit deadAt(int x, int y) {
        Unit unit = at(x, y);
        unit.setHealth(0);
        unit.setAlive(false);
        return unit;
    }

    static List<Unit> gameTypes() {
        return List.of(
                unit("Knight", "Knight", 30, 5, 50, 0, 0),
                unit("Swordsman", "Swordsman", 20, 4, 40, 0, 0),
                unit("Pikeman", "Pikeman", 15, 3, 30, 0, 0),
                unit("Archer", "Archer", 10, 2, 20, 0, 0));
    }

    /** Назначает юнитам те же программы, что назначает игра, но без задержек анимации. */
    static void setPrograms(Army player, Army computer) {
        GameSpeedUtil speed = new GameSpeedUtil(0);
        SuitableForAttackUnitsFinder finder = new SuitableForAttackUnitsFinderImpl();
        UnitTargetPathFinder paths = new UnitTargetPathFinderImpl();
        for (Unit unit : player.getUnits()) {
            Program program = switch (unit.getUnitType()) {
                case "Archer" -> new UserArcherProgram(unit, player, computer, speed);
                case "Knight" -> new UserKnightProgram(unit, player, computer, speed, finder, paths);
                case "Pikeman" -> new UserPikemanProgram(unit, player, computer, speed, finder, paths);
                default -> new UserSwordsmanProgram(unit, player, computer, speed, finder, paths);
            };
            unit.setProgram(program);
        }
        for (Unit unit : computer.getUnits()) {
            Program program = switch (unit.getUnitType()) {
                case "Archer" -> new ComputerArcherProgram(unit, computer, player, speed);
                case "Knight" -> new ComputerKnightProgram(unit, computer, player, speed, finder, paths);
                case "Pikeman" -> new ComputerPikemanProgram(unit, computer, player, speed, finder, paths);
                default -> new ComputerSwordsmanProgram(unit, computer, player, speed, finder, paths);
            };
            unit.setProgram(program);
        }
    }
}
