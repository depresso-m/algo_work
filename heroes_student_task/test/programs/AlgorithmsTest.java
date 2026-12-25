package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.Program;
import com.battle.heroes.util.GameSpeedUtil;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Простые студенческие тесты для проверки особых случаев всех 4 алгоритмов.
 */
class AlgorithmsTest {

    private Unit makeUnit(String name, String type, int health, int attack, int cost, int x, int y) {
        return new Unit(name, type, health, attack, cost, "melee",
                new HashMap<>(), new HashMap<>(), x, y);
    }

    // ---------- SuitableForAttackUnitsFinderImpl ----------

    @Test
    void suitableUnitsLeftArmyChoosesRightmostInEachRow() {
        Unit a = makeUnit("a", "archer", 10, 5, 10, 0, 0);
        Unit b = makeUnit("b", "archer", 10, 5, 10, 1, 0);
        Unit c = makeUnit("c", "swordsman", 10, 5, 10, 0, 1);
        Unit d = makeUnit("d", "knight", 10, 5, 10, 2, 2);

        List<List<Unit>> rows = Arrays.asList(
                Arrays.asList(a, b),
                Collections.singletonList(c),
                Collections.singletonList(d)
        );

        SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();
        List<Unit> result = finder.getSuitableUnits(rows, true);

        assertEquals(3, result.size());
        assertTrue(result.contains(b));
        assertTrue(result.contains(c));
        assertTrue(result.contains(d));
    }

    @Test
    void suitableUnitsRightArmyChoosesLeftmostInEachRow() {
        Unit a = makeUnit("a", "archer", 10, 5, 10, 24, 0);
        Unit b = makeUnit("b", "archer", 10, 5, 10, 25, 0);
        Unit c = makeUnit("c", "swordsman", 10, 5, 10, 26, 1);

        List<List<Unit>> rows = Arrays.asList(
                Arrays.asList(a, b),
                Collections.singletonList(c),
                Collections.emptyList()
        );

        SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();
        List<Unit> result = finder.getSuitableUnits(rows, false);

        assertEquals(2, result.size());
        assertTrue(result.contains(a));
        assertTrue(result.contains(c));
    }

    @Test
    void suitableUnitsEmptyAndDeadCases() {
        SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();
        assertTrue(finder.getSuitableUnits(null, true).isEmpty());
        assertTrue(finder.getSuitableUnits(Collections.emptyList(), false).isEmpty());

        Unit dead = makeUnit("dead", "archer", 10, 5, 10, 0, 0);
        dead.setAlive(false);
        assertTrue(finder.getSuitableUnits(Collections.singletonList(Collections.singletonList(dead)), true).isEmpty());
    }

    // ---------- GeneratePresetImpl ----------

    @Test
    void generateRespectsLimitsAndSortsByEfficiency() {
        // лучник: атака/цена = 10/10 = 1.0, здоровье/цена = 10/10 = 1.0
        Unit archer = makeUnit("archer", "archer", 10, 10, 10, 0, 0);
        // мечник: атака/цена = 12/20 = 0.6
        Unit swordsman = makeUnit("swordsman", "swordsman", 20, 12, 20, 0, 0);
        // всадник: атака/цена = 9/10 = 0.9
        Unit knight = makeUnit("knight", "knight", 15, 9, 10, 0, 0);

        List<Unit> templates = Arrays.asList(swordsman, archer, knight);
        GeneratePresetImpl generator = new GeneratePresetImpl();

        Army army = generator.generate(templates, 1500);

        assertNotNull(army);
        assertTrue(army.getPoints() <= 1500);

        int archers = 0;
        int knights = 0;
        int swords = 0;
        for (Unit u : army.getUnits()) {
            switch (u.getUnitType()) {
                case "archer" -> archers++;
                case "knight" -> knights++;
                case "swordsman" -> swords++;
                default -> fail("неожиданный тип юнита");
            }
        }

        // жадный алгоритм должен сначала взять 11 лучников, потом 11 всадников
        assertEquals(11, archers);
        assertEquals(11, knights);
        assertTrue(swords > 0);
        assertTrue(archers <= 11 && knights <= 11 && swords <= 11);
        assertEquals(army.getPoints(), army.getUnits().stream().mapToInt(Unit::getCost).sum());
    }

    @Test
    void generateEmptyInputReturnsEmptyArmy() {
        GeneratePresetImpl generator = new GeneratePresetImpl();
        Army army = generator.generate(null, 1500);
        assertNotNull(army);
        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    @Test
    void generateTooSmallBudgetReturnsEmptyArmy() {
        Unit archer = makeUnit("archer", "archer", 10, 10, 100, 0, 0);
        GeneratePresetImpl generator = new GeneratePresetImpl();
        Army army = generator.generate(Collections.singletonList(archer), 50);
        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    // ---------- UnitTargetPathFinderImpl ----------

    @Test
    void targetPathFindsShortestWayOnEmptyField() {
        Unit attacker = makeUnit("attacker", "swordsman", 10, 5, 10, 0, 0);
        Unit target = makeUnit("target", "archer", 10, 5, 10, 2, 2);
        // на пустом поле с диагоналями кратчайший путь = 2 шага + старт = 3 точки
        UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();
        List<Edge> path = finder.getTargetPath(attacker, target, Arrays.asList(attacker, target));

        assertEquals(3, path.size());
        assertEquals(0, path.get(0).getX());
        assertEquals(0, path.get(0).getY());
        assertEquals(2, path.get(2).getX());
        assertEquals(2, path.get(2).getY());
    }

    @Test
    void targetPathReturnsEmptyWhenTargetIsBlocked() {
        Unit attacker = makeUnit("attacker", "swordsman", 10, 5, 10, 0, 0);
        Unit target = makeUnit("target", "archer", 10, 5, 10, 2, 0);
        List<Unit> blockers = new ArrayList<>();
        blockers.add(attacker);
        blockers.add(target);
        // окружаем цель со всех 8 сторон
        int[] dx = {-1, -1, -1, 0, 0, 1, 1, 1};
        int[] dy = {-1, 0, 1, -1, 1, -1, 0, 1};
        for (int i = 0; i < dx.length; i++) {
            blockers.add(makeUnit("block" + i, "pikeman", 10, 1, 10, 2 + dx[i], 0 + dy[i]));
        }

        UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();
        assertTrue(finder.getTargetPath(attacker, target, blockers).isEmpty());
    }

    @Test
    void targetPathSameStartAndEnd() {
        Unit attacker = makeUnit("attacker", "swordsman", 10, 5, 10, 5, 5);
        UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();
        List<Edge> path = finder.getTargetPath(attacker, attacker, Collections.singletonList(attacker));
        assertEquals(1, path.size());
        assertEquals(5, path.get(0).getX());
        assertEquals(5, path.get(0).getY());
    }

    // ---------- SimulateBattleImpl ----------

    /** Простая программа бхода для теста: бьём первого живого врага и убиваем его. */
    private static class TestProgram extends Program {
        private final Army enemyArmy;

        TestProgram(Unit unit, Army allyArmy, Army enemyArmy) {
            super(unit, allyArmy, enemyArmy, new GameSpeedUtil(0));
            this.enemyArmy = enemyArmy;
        }

        @Override
        public Unit attack() throws InterruptedException {
            for (Unit enemy : enemyArmy.getUnits()) {
                if (enemy != null && enemy.isAlive()) {
                    enemy.setAlive(false);
                    return enemy;
                }
            }
            return null;
        }
    }

    /** Программа для теста: наносит урон = baseAttack и убивает, если HP <= 0. */
    private static class DamageProgram extends Program {
        private final Army enemyArmy;

        DamageProgram(Unit unit, Army allyArmy, Army enemyArmy) {
            super(unit, allyArmy, enemyArmy, new GameSpeedUtil(0));
            this.enemyArmy = enemyArmy;
        }

        @Override
        public Unit attack() throws InterruptedException {
            for (Unit enemy : enemyArmy.getUnits()) {
                if (enemy != null && enemy.isAlive()) {
                    enemy.setHealth(enemy.getHealth() - this.unit.getBaseAttack());
                    if (enemy.getHealth() <= 0) {
                        enemy.setAlive(false);
                    }
                    return enemy;
                }
            }
            return null;
        }
    }

    private void wireProgram(Army ally, Army enemy) {
        for (Unit u : ally.getUnits()) {
            u.setProgram(new TestProgram(u, ally, enemy));
        }
    }

    @Test
    void simulateEndsWhenOneArmyDiesAndLogsEveryAttack() throws Exception {
        Unit p1 = makeUnit("p1", "swordsman", 10, 20, 10, 24, 0);
        Unit p2 = makeUnit("p2", "pikeman", 10, 10, 10, 24, 1);
        Unit c1 = makeUnit("c1", "archer", 10, 15, 10, 2, 0);

        Army player = new Army(new ArrayList<>(Arrays.asList(p1, p2)));
        Army computer = new Army(new ArrayList<>(Collections.singletonList(c1)));

        wireProgram(player, computer);
        wireProgram(computer, player);

        SimulateBattleImpl battle = new SimulateBattleImpl();
        List<String> log = new ArrayList<>();

        // подставляем логгер через рефлексию, как это делает игра
        Field logField = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        logField.setAccessible(true);
        logField.set(battle, (PrintBattleLog) (attacker, target) -> log.add(attacker.getName() + "->" + target.getName()));

        battle.simulate(player, computer);

        // в первом раунде сильный игрок p1 убивает c1, дальше логи не идут
        assertEquals(1, log.size());
        assertEquals("p1->c1", log.get(0));
        assertFalse(c1.isAlive());
    }

    @Test
    void simulateHandlesDeadUnitsAndNullTargetsWithoutHang() throws Exception {
        Unit p1 = makeUnit("p1", "swordsman", 10, 20, 10, 24, 0);
        p1.setAlive(false); // уже мертв до начала боя
        Unit c1 = makeUnit("c1", "archer", 10, 15, 10, 2, 0);
        c1.setProgram(null); // нет программы -> атака не выполняется

        Army player = new Army(new ArrayList<>(Collections.singletonList(p1)));
        Army computer = new Army(new ArrayList<>(Collections.singletonList(c1)));

        SimulateBattleImpl battle = new SimulateBattleImpl();
        assertDoesNotThrow(() -> battle.simulate(player, computer));
    }

    @Test
    void simulateRunsSeveralRoundsUntilEnemyDies() throws Exception {
        // у обоих по 30 HP, атака 10 и 15 => за один удар не убьёт, нужен не один раунд
        Unit p1 = makeUnit("p1", "swordsman", 30, 15, 10, 24, 0);
        Unit c1 = makeUnit("c1", "archer", 30, 10, 10, 2, 0);

        Army player = new Army(new ArrayList<>(Collections.singletonList(p1)));
        Army computer = new Army(new ArrayList<>(Collections.singletonList(c1)));

        for (Unit u : player.getUnits()) {
            u.setProgram(new DamageProgram(u, player, computer));
        }
        for (Unit u : computer.getUnits()) {
            u.setProgram(new DamageProgram(u, computer, player));
        }

        SimulateBattleImpl battle = new SimulateBattleImpl();
        List<String> log = new ArrayList<>();
        Field logField = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        logField.setAccessible(true);
        logField.set(battle, (PrintBattleLog) (attacker, target) -> log.add(attacker.getName() + "->" + target.getName()));

        battle.simulate(player, computer);

        // p1 сильнее, должен победить; логов больше 2, значит было несколько раундов
        assertFalse(c1.isAlive());
        assertTrue(p1.isAlive());
        assertTrue(log.size() >= 3);
    }

    @Test
    void simulateHandlesDeathsInSameRound() throws Exception {
        // p1 убьёт c1, а c2 в этот же раунд убьёт p1
        Unit p1 = makeUnit("p1", "swordsman", 10, 20, 10, 24, 0);
        Unit c1 = makeUnit("c1", "archer", 10, 10, 10, 2, 0);
        Unit c2 = makeUnit("c2", "pikeman", 10, 20, 10, 2, 1);

        Army player = new Army(new ArrayList<>(Collections.singletonList(p1)));
        Army computer = new Army(new ArrayList<>(Arrays.asList(c1, c2)));

        for (Unit u : player.getUnits()) {
            u.setProgram(new DamageProgram(u, player, computer));
        }
        for (Unit u : computer.getUnits()) {
            u.setProgram(new DamageProgram(u, computer, player));
        }

        SimulateBattleImpl battle = new SimulateBattleImpl();
        List<String> log = new ArrayList<>();
        Field logField = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        logField.setAccessible(true);
        logField.set(battle, (PrintBattleLog) (attacker, target) -> log.add(attacker.getName() + "->" + target.getName()));

        battle.simulate(player, computer);

        assertFalse(p1.isAlive());
        assertFalse(c1.isAlive());
        assertTrue(c2.isAlive());
        assertTrue(log.contains("p1->c1"));
        assertTrue(log.contains("c2->p1"));
    }
}
