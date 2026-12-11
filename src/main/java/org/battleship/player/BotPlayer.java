package org.battleship.player;

import org.battleship.model.Board;
import org.battleship.model.Coordinate;
import org.battleship.service.PlacementValidator;
import org.battleship.strategy.FiringStrategy;

import java.util.Random;

/**
 * Игрок-бот, который расставляет корабли и выбирает выстрелы с помощью переданной стратегии.
 */
public class BotPlayer extends Player {
    private static final char[] DIRECTIONS = {'r', 'l', 'd', 'u'};
    private static final int[] FLEET = {4, 3, 3, 2, 2, 2, 1, 1, 1, 1};

    private final FiringStrategy strategy;
    private final PlacementValidator validator;

    public BotPlayer(int id, int boardSize, FiringStrategy strategy, PlacementValidator validator) {
        super(id, boardSize);
        this.strategy = strategy;
        this.validator = validator;
    }

    public FiringStrategy getStrategy() {
        return strategy;
    }

    /**
     * Автоматически расставляет стандартный флот на доске бота с учётом границ и правила ауры.
     */
    public void placeFleetRandomly(Random random) {
        int size = currBoard.getSize();
        for (int deck : FLEET) {
            boolean placed = false;
            int attempts = 0;

            while (!placed) {
                if (++attempts > 10_000) {
                    throw new IllegalStateException("Не удалось расставить флот за допустимое число попыток");
                }
                int row = random.nextInt(size);
                int col = random.nextInt(size);
                char dir = DIRECTIONS[random.nextInt(DIRECTIONS.length)];

                if (!validator.isOutOfBounds(currBoard, row, col, dir, deck)
                        && validator.canPlaceShip(currBoard, row, col, dir, deck)) {
                    currBoard.placeShip(row, col, dir, deck);
                    placed = true;
                }
            }
        }
    }

    /**
     * Выбирает координаты следующего выстрела по текущей стратегии.
     */
    public Coordinate chooseShot(Board targetBoard, Random random) {
        return strategy.nextShot(targetBoard, random);
    }
}