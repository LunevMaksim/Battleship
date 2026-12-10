package org.battleship.service;

import org.battleship.model.Board;
import org.battleship.model.Coordinate;
import org.battleship.model.State;
import org.battleship.strategy.FiringStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SmartFiringStrategy implements FiringStrategy {

    private static final int[][] DIRS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    @Override
    public Coordinate nextShot(Board opponentBoard, Random random) {
        int size = opponentBoard.getSize();
        var grid = opponentBoard.getGrid();

        // 1. Проверяем наличие открытых попаданий для добивания
        List<Coordinate> hits = new ArrayList<>();
        int remainingShipCells = 0;

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                State state = grid[r][c].getState();
                if (state == State.PART_OF_SHIP) {
                    remainingShipCells++;
                } else if (state == State.HIT) {
                    if (hasOpenNeighbor(grid, size, r, c)) {
                        hits.add(new Coordinate(r, c));
                    }
                }
            }
        }

        if (!hits.isEmpty()) {
            List<Coordinate> finishTargets = new ArrayList<>();
            for (Coordinate hit : hits) {
                for (int[] d : DIRS) {
                    int nr = hit.row() + d[0];
                    int nc = hit.col() + d[1];
                    if (inBounds(size, nr, nc)) {
                        State s = grid[nr][nc].getState();
                        if (s != State.HIT && s != State.MISS) {
                            finishTargets.add(new Coordinate(nr, nc));
                        }
                    }
                }
            }
            if (!finishTargets.isEmpty()) {
                return finishTargets.get(random.nextInt(finishTargets.size()));
            }
        }

        // 2. Поиск с учётом оставшихся кораблей/палуб
        int minShipSize = remainingShipCells <= 4 ? 1 : 2;
        List<Coordinate> preferred = new ArrayList<>();
        List<Coordinate> allAvailable = new ArrayList<>();

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                State state = grid[r][c].getState();
                if (state != State.HIT && state != State.MISS) {
                    Coordinate coord = new Coordinate(r, c);
                    allAvailable.add(coord);
                    if ((r + c) % 2 == 0 && hasSpaceForShip(grid, size, r, c, minShipSize)) {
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

    private boolean hasOpenNeighbor(org.battleship.model.Cell[][] grid, int size, int r, int c) {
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

    private boolean hasSpaceForShip(org.battleship.model.Cell[][] grid, int size, int r, int c, int len) {
        int horizontal = 1;
        for (int dc = 1; dc < len && inBounds(size, r, c + dc) && grid[r][c + dc].getState() != State.MISS; dc++) {
            horizontal++;
        }
        for (int dc = 1; dc < len && inBounds(size, r, c - dc) && grid[r][c - dc].getState() != State.MISS; dc++) {
            horizontal++;
        }

        int vertical = 1;
        for (int dr = 1; dr < len && inBounds(size, r + dr, c) && grid[r + dr][c].getState() != State.MISS; dr++) {
            vertical++;
        }
        for (int dr = 1; dr < len && inBounds(size, r - dr, c) && grid[r - dr][c].getState() != State.MISS; dr++) {
            vertical++;
        }

        return horizontal >= len || vertical >= len;
    }

    private boolean inBounds(int size, int r, int c) {
        return r >= 0 && r < size && c >= 0 && c < size;
    }
}