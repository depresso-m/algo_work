package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    /**
     * Собирает армию компьютера из типов юнитов.
     *
     * Сортируем типы по атаке/стоимости, при равенстве — по здоровью/стоимости.
     * Для каждого типа берём до 11 юнитов, пока хватает очков.
     *
     * Сложность: t — число типов, k — число юнитов в армии.
     * Сортировка O(t log t), набор O(t + k), итого O(t log t + k).
     * Память O(k). Это укладывается в требуемую O(n*m).
     */
    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army computerArmy = new Army();
        List<Unit> selectedUnits = new ArrayList<>();

        // нет данных — возвращаем пустую армию
        if (unitList == null || unitList.isEmpty() || maxPoints <= 0) {
            computerArmy.setUnits(selectedUnits);
            computerArmy.setPoints(0);
            return computerArmy;
        }

        // копируем список, чтобы не менять исходный
        List<Unit> templates = new ArrayList<>(unitList);

        // сортируем по атаке/стоимости, затем по здоровью/стоимости
        templates.sort((a, b) -> {
            double attackRateA = (double) a.getBaseAttack() / a.getCost();
            double attackRateB = (double) b.getBaseAttack() / b.getCost();

            if (Double.compare(attackRateB, attackRateA) != 0) {
                return Double.compare(attackRateB, attackRateA);
            }

            double healthRateA = (double) a.getHealth() / a.getCost();
            double healthRateB = (double) b.getHealth() / b.getCost();
            if (Double.compare(healthRateB, healthRateA) != 0) {
                return Double.compare(healthRateB, healthRateA);
            }

            // при равенстве берём более дешёвый тип
            return Integer.compare(a.getCost(), b.getCost());
        });

        int remainingPoints = maxPoints;
        int totalPoints = 0;

        // набираем юниты, пока хватает очков
        for (Unit template : templates) {
            if (template == null || template.getCost() <= 0) {
                continue;
            }

            // не больше 11 юнитов одного типа
            int canByPoints = remainingPoints / template.getCost();
            int countToAdd = Math.min(11, canByPoints);

            for (int i = 0; i < countToAdd; i++) {
                // имя юнита: тип и номер
                String name = template.getUnitType() + " " + (i + 1);
                Unit newUnit = new Unit(
                        name,
                        template.getUnitType(),
                        template.getHealth(),
                        template.getBaseAttack(),
                        template.getCost(),
                        template.getAttackType(),
                        template.getAttackBonuses(),
                        template.getDefenceBonuses(),
                        0,
                        0
                );

                selectedUnits.add(newUnit);
                remainingPoints -= template.getCost();
                totalPoints += template.getCost();
            }
        }

        computerArmy.setUnits(selectedUnits);
        computerArmy.setPoints(totalPoints);
        return computerArmy;
    }
}