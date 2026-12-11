package org.battleship.service;

import org.battleship.model.Board;
import org.battleship.model.Cell;
import org.battleship.model.Coordinate;
import org.battleship.model.State;
import org.battleship.strategy.FiringStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Стратегия с режимом добивания раненых кораблей и учётом оставшихся кораблей.
 * Не обращается к скрытым палубам противника напрямую — работает только по открытым результатам (HIT / MISS).
 */
public class SmartFiringStrategy implements FiringStrategy {

    private static final int[][] DIRS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
    // Стандартный набор кораблей на поле 10x10: всего 20 палуб (4+3+3+2+2+2+1+1+1+1)
    private static final int TOTAL_SHIP_CELLS = 20;

    @Override
    public Coordinate nextShot(Board opponentBoard, Random random) {
        int size = opponentBoard.getSize();
        Cell[][] grid = opponentBoard.getGrid();

        List<Coordinate> hits = new ArrayList<>();
        int hitCount = 0;

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                State state = grid[r][c].getState();
                if (state == State.HIT) {
                    hitCount++;
                    if (hasUnexploredNeighbor(grid, size, r, c)) {
                        hits.add(new Coordinate(r, c));
                    }
                }
            }
        }

        // 1. Режим добивания: если есть раненые клетки с непосещёнными соседями
        if (!hits.isEmpty()) {
            List<Coordinate> targetCells = collectTargetCells(grid, size, hits);
            if (!targetCells.isEmpty()) {
                return targetCells.get(random.nextInt(targetCells.size()));
            }
        }

        // 2. Оценка оставшихся палуб и выбор шага поиска
        int estimatedRemainingCells = Math.max(0, TOTAL_SHIP_CELLS - hitCount);
        // Когда осталось мало палуб, могли остаться однопалубные корабли — шаг можно сузить
        int stepParity = estimatedRemainingCells <= 4 ? 1 : 2;
        int minShipLength = estimatedRemainingCells <= 4 ? 1 : 2;

        List<Coordinate> preferred = new ArrayList<>();
        List<Coordinate> allAvailable = new ArrayList<>();

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                State state = grid[r][c].getState();
                if (state != State.HIT && state != State.MISS) {
                    Coordinate coord = new Coordinate(r, c);
                    allAvailable.add(coord);

                    boolean matchesParity = (stepParity == 1) || ((r + c) % 2 == 0);
                    if (matchesParity && hasFreeLine(grid, size, r, c, minShipLength)) {
                        preferred.add(coord);
                    }
                }
            }
        }

        if (!preferred.isEmpty()) {
            return preferred.get(random.nextInt(preferred.size()));
        }
        if (allAvailable.isEmpty()) {
            throw new IllegalStateException("Нет доступных клеток для выстрела");
        }
        return allAvailable.get(random.nextInt(allAvailable.size()));
    }

    private List<Coordinate> collectTargetCells(Cell[][] grid, int size, List<Coordinate> hits) {
        List<Coordinate> priorityTargets = new ArrayList<>();
        List<Coordinate> fallbackTargets = new ArrayList<>();

        for (Coordinate hit : hits) {
            int r = hit.row();
            int c = hit.col();

            boolean hasHorizontalHit = (inBounds(size, r, c - 1) && grid[r][c - 1].getState() == State.HIT)
                    || (inBounds(size, r, c + 1) && grid[r][c + 1].getState() == State.HIT);
            boolean hasVerticalHit = (inBounds(size, r - 1, c) && grid[r - 1][c].getState() == State.HIT)
                    || (inBounds(size, r + 1, c) && grid[r + 1][c].getState() == State.HIT);

            for (int[] d : DIRS) {
                int nr = r + d[0];
                int nc = c + d[1];
                if (!inBounds(size, nr, nc)) continue;

                State ns = grid[nr][nc].getState();
                if (ns != State.HIT && ns != State.MISS) {
                    Coordinate candidate = new Coordinate(nr, nc);
                    fallbackTargets.add(candidate);

                    // Если уже понятна ориентация корабля (горизонталь или вертикаль), бьём вдоль неё
                    boolean isHorizontalStep = (d[0] == 0);
                    boolean isVerticalStep = (d[1] == 0);
                    if ((hasHorizontalHit && isHorizontalStep) || (hasVerticalHit && isVerticalStep)) {
                        priorityTargets.add(candidate);
                    }
                }
            }
        }

        return priorityTargets.isEmpty() ? fallbackTargets : priorityTargets;
    }

    private boolean hasUnexploredNeighbor(Cell[][] grid, int size, int r, int c) {
        for (int[] d : DIRS) {
            int nr = r + d[0];
            int nc = c + d[1];
            if (inBounds(size, nr, nc)) {
                State s = grid[nr][nc].getState();
                if (s != State.HIT && s != State.MISS) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean hasFreeLine(Cell[][] grid, int size, int r, int c, int length) {
        int horiz = 1;
        for (int dc = 1; dc < length && inBounds(size, r, c + dc) && grid[r][c + dc].getState() != State.MISS; dc++) {
            horiz++;
        }
        for (int dc = 1; dc < length && inBounds(size, r, c - dc) && grid[r][c - dc].getState() != State.MISS; dc++) {
            horiz++;
        }

        int vert = 1;
        for (int dr = 1; dr < length && inBounds(size, r + dr, c) && grid[r + dr][c].getState() != State.MISS; dr++) {
            vert++;
        }
        for (int dr = 1; dr < length && inBounds(size, r - dr, c) && grid[r - dr][c].getState() != State.MISS; dr++) {
            vert++;
        }

        return horiz >= length || vert >= length;
    }

    private boolean inBounds(int size, int r, int c) {
        return r >= 0 && r < size && c >= 0 && c < size;
    }
}