package org.battleship.strategy;

import org.battleship.model.Board;
import org.battleship.model.Coordinate;

import java.util.Random;

public interface FiringStrategy {
    /**
     * Выбирает координаты следующего выстрела.
     *
     * @param opponentBoard поле противника (для оценки оставшихся кораблей/состояний)
     * @param random        общий генератор случайных чисел для воспроизводимости
     * @return координаты выстрела
     */
    Coordinate nextShot(Board opponentBoard, Random random);

}
