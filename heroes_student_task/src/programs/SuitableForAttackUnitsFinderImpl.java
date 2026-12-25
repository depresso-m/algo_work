package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    /**
     * Возвращает юнитов, доступных для атаки.
     *
     * Из каждого ряда берём одного крайнего живого юнита:
     * с максимальным x для левой армии, с минимальным x для правой.
     *
     * Сложность: один проход по всем юнитам, O(N) = O(n*m).
     * Память O(1) без учёта списка результата.
     */
    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> result = new ArrayList<>();

        // пустой вход
        if (unitsByRow == null || unitsByRow.isEmpty()) {
            return result;
        }

        // проходим по каждому ряду
        for (List<Unit> row : unitsByRow) {
            if (row == null || row.isEmpty()) {
                continue;
            }

            Unit visibleUnit = null;

            // ищем крайнего живого юнита в ряду
            for (Unit unit : row) {
                if (unit == null) {
                    continue;
                }
                // мёртвый юнит не может быть целью
                if (!unit.isAlive()) {
                    continue;
                }

                if (visibleUnit == null) {
                    visibleUnit = unit;
                } else {
                    if (isLeftArmyTarget) {
                        // левая армия: крайний справа
                        if (unit.getxCoordinate() > visibleUnit.getxCoordinate()) {
                            visibleUnit = unit;
                        }
                    } else {
                        // правая армия: крайний слева
                        if (unit.getxCoordinate() < visibleUnit.getxCoordinate()) {
                            visibleUnit = unit;
                        }
                    }
                }
            }

            if (visibleUnit != null) {
                result.add(visibleUnit);
            }
        }

        return result;
    }
}

