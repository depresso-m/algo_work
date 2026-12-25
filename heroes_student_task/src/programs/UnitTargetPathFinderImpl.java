package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    /**
     * Ищет кратчайший путь от атакующего до цели на поле 27x21.
     *
     * A* по сетке: 8 направлений, цена шага 1, живые юниты — препятствия.
     * Старт и цель не блокируются. Эвристика — расстояние Чебышёва.
     *
     * Сложность: V = W*H клеток, каждая обрабатывается за O(log V) с очередью.
     * Итого O((W*H) * log(W*H)) времени и O(W*H) памяти.
     */
    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        List<Edge> emptyPath = new ArrayList<>();

        if (attackUnit == null || targetUnit == null) {
            return emptyPath;
        }

        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        // координаты вне поля
        if (!isInside(startX, startY) || !isInside(targetX, targetY)) {
            return emptyPath;
        }

        // уже стоим на цели
        if (startX == targetX && startY == targetY) {
            List<Edge> samePoint = new ArrayList<>();
            samePoint.add(new Edge(startX, startY));
            return samePoint;
        }

        // отмечаем клетки с живыми юнитами
        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        if (existingUnitList != null) {
            for (Unit unit : existingUnitList) {
                if (unit == null || !unit.isAlive()) {
                    continue;
                }

                int x = unit.getxCoordinate();
                int y = unit.getyCoordinate();
                if (!isInside(x, y)) {
                    continue;
                }

                // старт и цель не блокируем
                if (x == startX && y == startY) {
                    continue;
                }
                if (x == targetX && y == targetY) {
                    continue;
                }

                blocked[x][y] = true;
            }
        }

        int[][] dist = new int[WIDTH][HEIGHT];
        int[][] parentX = new int[WIDTH][HEIGHT];
        int[][] parentY = new int[WIDTH][HEIGHT];
        boolean[][] visited = new boolean[WIDTH][HEIGHT];

        for (int x = 0; x < WIDTH; x++) {
            Arrays.fill(dist[x], Integer.MAX_VALUE);
            Arrays.fill(parentX[x], -1);
            Arrays.fill(parentY[x], -1);
        }

        // очередь по приоритету f = g + h
        PriorityQueue<int[]> open = new PriorityQueue<>(Comparator.comparingInt(node -> node[2]));

        dist[startX][startY] = 0;
        int startF = heuristic(startX, startY, targetX, targetY);
        open.add(new int[]{startX, startY, startF});

        // 8 направлений, включая диагонали
        int[] dx = {-1, -1, -1, 0, 0, 1, 1, 1};
        int[] dy = {-1, 0, 1, -1, 1, -1, 0, 1};

        while (!open.isEmpty()) {
            int[] current = open.poll();
            int x = current[0];
            int y = current[1];

            // пропускаем старую запись из очереди
            if (visited[x][y]) {
                continue;
            }

            // цель найдена
            if (x == targetX && y == targetY) {
                return buildPath(parentX, parentY, startX, startY, targetX, targetY);
            }

            visited[x][y] = true;

            for (int i = 0; i < dx.length; i++) {
                int nx = x + dx[i];
                int ny = y + dy[i];

                if (!isInside(nx, ny)) {
                    continue;
                }
                if (visited[nx][ny] || blocked[nx][ny]) {
                    continue;
                }

                int newDist = dist[x][y] + 1;
                if (newDist < dist[nx][ny]) {
                    dist[nx][ny] = newDist;
                    parentX[nx][ny] = x;
                    parentY[nx][ny] = y;

                    int f = newDist + heuristic(nx, ny, targetX, targetY);
                    open.add(new int[]{nx, ny, f});
                }
            }
        }

        // путь не найден
        return emptyPath;
    }

    private boolean isInside(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    // расстояние Чебышёва до цели
    private int heuristic(int x, int y, int targetX, int targetY) {
        int dx = Math.abs(x - targetX);
        int dy = Math.abs(y - targetY);
        return Math.max(dx, dy);
    }

    private List<Edge> buildPath(int[][] parentX, int[][] parentY,
                                 int startX, int startY,
                                 int targetX, int targetY) {
        List<Edge> path = new ArrayList<>();
        int x = targetX;
        int y = targetY;

        // идём по родителям от цели к старту
        while (x != -1 && y != -1) {
            path.add(new Edge(x, y));
            if (x == startX && y == startY) {
                break;
            }

            int px = parentX[x][y];
            int py = parentY[x][y];
            x = px;
            y = py;
        }

        Collections.reverse(path);

        // путь должен начинаться со старта
        if (path.isEmpty() || path.get(0).getX() != startX || path.get(0).getY() != startY) {
            return new ArrayList<>();
        }

        return path;
    }
}
