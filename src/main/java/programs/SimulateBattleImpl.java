package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

/**
 * Проводит бой по раундам, армии ходят по очереди, первым ходит игрок.
 * Сложность O(n log n) на раунд в худшем случае, O(n^2) на весь бой, где n это число юнитов.
 */
public class SimulateBattleImpl implements SimulateBattle {
    /** Столько раундов подряд без единой атаки считаем тупиком, чтобы бой не шёл бесконечно. */
    private static final int MAX_IDLE_ROUNDS = 10;

    private static final Comparator<Unit> BY_ATTACK_DESC =
            Comparator.comparingInt(Unit::getBaseAttack).reversed();

    private PrintBattleLog printBattleLog; // Позволяет логировать. Использовать после каждой атаки юнита

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        // Работаем с копиями: списки армий в это время читает поток отрисовки
        List<Unit> playerUnits = new ArrayList<>(playerArmy.getUnits());
        List<Unit> computerUnits = new ArrayList<>(computerArmy.getUnits());

        int idleRounds = 0;
        while (idleRounds < MAX_IDLE_ROUNDS) {
            prepareForRound(playerUnits);
            prepareForRound(computerUnits);
            if (playerUnits.isEmpty() || computerUnits.isEmpty()) {
                return;
            }
            idleRounds = playRound(playerUnits, computerUnits) ? 0 : idleRounds + 1;
        }
    }

    /** Убирает погибших и сортирует по атаке. Со второго раунда список уже упорядочен. */
    private void prepareForRound(List<Unit> units) {
        units.removeIf(unit -> !unit.isAlive());
        units.sort(BY_ATTACK_DESC);
    }

    /** Возвращает true, если за раунд была хотя бы одна атака. */
    private boolean playRound(List<Unit> playerUnits, List<Unit> computerUnits)
            throws InterruptedException {
        Deque<Unit> playerQueue = new ArrayDeque<>(playerUnits);
        Deque<Unit> computerQueue = new ArrayDeque<>(computerUnits);

        boolean attacked = false;
        while (!playerQueue.isEmpty() || !computerQueue.isEmpty()) {
            attacked |= makeMove(playerQueue);
            attacked |= makeMove(computerQueue);
        }
        return attacked;
    }

    /** Ход следующего живого юнита из очереди. Погибшие до своего хода пропускаются. */
    private boolean makeMove(Deque<Unit> queue) throws InterruptedException {
        Unit unit = queue.poll();
        while (unit != null && !unit.isAlive()) {
            unit = queue.poll();
        }
        if (unit == null) {
            return false;
        }

        Unit target = unit.getProgram().attack();
        if (printBattleLog != null) {
            printBattleLog.printBattleLog(unit, target);
        }
        return target != null && target != unit;
    }
}
