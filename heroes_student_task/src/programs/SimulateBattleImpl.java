package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog; // логирование после каждой атаки

    /**
     * Проводит бой между армией игрока и армией компьютера.
     *
     * В каждом раунде живые юниты сортируются по убыванию атаки
     * и ходят по очереди, по одному из каждой армии за шаг.
     * Перед ходом проверяем, что юнит жив и у противника есть цели.
     * Атака идёт через unit.getProgram().attack(), после неё пишем в лог.
     *
     * Сложность: n — число юнитов; раунд O(n log n), раундов до O(n),
     * итого O(n^2 log n) времени и O(n) памяти.
     */
    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        if (playerArmy == null || computerArmy == null) {
            return;
        }
        if (playerArmy.getUnits() == null || computerArmy.getUnits() == null) {
            return;
        }

        // раунды, пока живы обе армии
        while (hasAliveUnits(playerArmy) && hasAliveUnits(computerArmy)) {
            List<Unit> playerQueue = getAliveUnitsSortedByAttack(playerArmy);
            List<Unit> computerQueue = getAliveUnitsSortedByAttack(computerArmy);

            int maxSize = Math.max(playerQueue.size(), computerQueue.size());
            boolean wasAction = false;

            for (int i = 0; i < maxSize; i++) {
                // ход игрока
                if (i < playerQueue.size()) {
                    Unit playerUnit = playerQueue.get(i);
                    if (makeTurn(playerUnit, computerArmy)) {
                        wasAction = true;
                    }
                }

                // ход компьютера
                if (i < computerQueue.size()) {
                    Unit computerUnit = computerQueue.get(i);
                    if (makeTurn(computerUnit, playerArmy)) {
                        wasAction = true;
                    }
                }
            }

            // если за раунд не было атак, бой заканчиваем
            if (!wasAction) {
                break;
            }
        }
    }

    // один ход юнита: true, если атака состоялась
    private boolean makeTurn(Unit attacker, Army enemyArmy) throws InterruptedException {
        if (attacker == null || !attacker.isAlive()) {
            return false;
        }

        // у противника не осталось живых юнитов
        if (!hasAliveUnits(enemyArmy)) {
            return false;
        }

        if (attacker.getProgram() == null) {
            return false;
        }

        Unit target = attacker.getProgram().attack();

        // лог пишем только при найденной цели
        if (target != null) {
            if (printBattleLog != null) {
                printBattleLog.printBattleLog(attacker, target);
            }
            return true;
        }

        return false;
    }

    // живые юниты армии по убыванию атаки
    private List<Unit> getAliveUnitsSortedByAttack(Army army) {
        List<Unit> aliveUnits = new ArrayList<>();
        List<Unit> units = army.getUnits();

        if (units == null) {
            return aliveUnits;
        }

        for (Unit unit : units) {
            if (unit != null && unit.isAlive()) {
                aliveUnits.add(unit);
            }
        }

        // сначала идут юниты с большей атакой
        aliveUnits.sort((u1, u2) -> Integer.compare(u2.getBaseAttack(), u1.getBaseAttack()));
        return aliveUnits;
    }

    private boolean hasAliveUnits(Army army) {
        if (army == null || army.getUnits() == null) {
            return false;
        }

        for (Unit unit : army.getUnits()) {
            if (unit != null && unit.isAlive()) {
                return true;
            }
        }

        return false;
    }
}