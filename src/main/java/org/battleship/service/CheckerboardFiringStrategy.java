package org.battleship.service;

import org.battleship.model.Board;
import org.battleship.model.Cell;
import org.battleship.model.Coordinate;
import org.battleship.model.State;
import org.battleship.strategy.FiringStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CheckerboardFiringStrategy implements FiringStrategy {
    @Override
    public Coordinate nextShot(Board opponentBoard, Random random) {

        int size = opponentBoard.getSize();
        Cell[][] grid = opponentBoard.getGrid();
        List<Coordinate> parityCells = new ArrayList<>();
        List<Coordinate> fallbackCells = new ArrayList<>();

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                State state = grid[r][c].getState();
                if (state != State.HIT && state != State.MISS) {
                    Coordinate coord = new Coordinate(r, c);
                    fallbackCells.add(coord);
                    if ((r + c) % 2 == 0) {
                        parityCells.add(coord);
                    }
                }
            }
        }

        List<Coordinate> pool = parityCells.isEmpty() ? fallbackCells : parityCells;
        if (pool.isEmpty()) {
            throw new IllegalStateException("Нет доступных клеток для выстрела");
        }
        return pool.get(random.nextInt(pool.size()));
    }
}
