/*
22. Морской бой

1. Стратегия стрельбы как интерфейс минимум с тремя реализациями:
а) случайная
b) «в шахматном порядке»
c) с добиванием и учётом оставшихся кораблей.
2. Турнир на тысячу партий, таблица среднего числа выстрелов до победы

*\
*/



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
