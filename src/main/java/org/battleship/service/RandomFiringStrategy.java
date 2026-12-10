package org.battleship.service;

import org.battleship.model.Board;
import org.battleship.model.Cell;
import org.battleship.model.Coordinate;
import org.battleship.model.State;
import org.battleship.strategy.FiringStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RandomFiringStrategy implements FiringStrategy {
    @Override
    public Coordinate nextShot(Board opponentBoard, Random random) {
        int size = opponentBoard.getSize();
        Cell[][] grid = opponentBoard.getGrid();
        List<Coordinate> candidates = new ArrayList<>();

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                State state = grid[i][j].getState();
                if (state != State.HIT && state != State.MISS){
                    candidates.add(new Coordinate(i, j));
                }
            }
        }

        if (candidates.isEmpty()) {
            throw new IllegalStateException("Нет доступных клеток для выстрела");
        }

        return candidates.get(random.nextInt(candidates.size()));
    }
}
