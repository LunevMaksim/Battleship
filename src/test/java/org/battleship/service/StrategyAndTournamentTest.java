package org.battleship.service;

import org.battleship.model.Board;
import org.battleship.model.Coordinate;
import org.battleship.model.State;
import org.battleship.player.BotPlayer;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class StrategyAndTournamentTest {

    @Test
    void randomStrategyNeverRepeatsShotsAndThrowsWhenFull() {
        Board board = new Board(5);
        RandomFiringStrategy strategy = new RandomFiringStrategy();
        Random random = new Random(123L);

        Set<Coordinate> shots = new HashSet<>();
        for (int i = 0; i < 25; i++) {
            Coordinate shot = strategy.nextShot(board, random);
            assertTrue(shots.add(shot), "Стратегия не должна стрелять в одну клетку дважды");
            board.getGrid()[shot.row()][shot.col()].setState(State.MISS);
        }

        assertEquals(25, shots.size());
        assertThrows(IllegalStateException.class, () -> strategy.nextShot(board, random));
    }

    @Test
    void checkerboardStrategyPrefersEvenParityCellsFirst() {
        Board board = new Board(4);
        CheckerboardFiringStrategy strategy = new CheckerboardFiringStrategy();
        Random random = new Random(42L);

        // На поле 4x4 ровно 8 клеток с (row + col) % 2 == 0
        for (int i = 0; i < 8; i++) {
            Coordinate shot = strategy.nextShot(board, random);
            assertEquals(0, (shot.row() + shot.col()) % 2,
                    "Первые 8 выстрелов должны идти по клеткам шахматного порядка");
            board.getGrid()[shot.row()][shot.col()].setState(State.MISS);
        }

        // Следующий выстрел должен переключиться на оставшиеся клетки
        Coordinate fallbackShot = strategy.nextShot(board, random);
        assertEquals(1, (fallbackShot.row() + fallbackShot.col()) % 2);
    }

    @Test
    void smartStrategyFinishesHitShipAlongLine() {
        Board board = new Board(10);
        SmartFiringStrategy strategy = new SmartFiringStrategy();
        Random random = new Random(7L);

        // Имитируем два попадания подряд по горизонтали
        board.getGrid()[2][3].setState(State.HIT);
        board.getGrid()[2][4].setState(State.HIT);

        Coordinate next = strategy.nextShot(board, random);

        assertEquals(2, next.row(), "При двух горизонтальных попаданиях добивание должно идти по той же строке");
        assertTrue(next.col() == 2 || next.col() == 5,
                "Ожидался выстрел слева (2,2) или справа (2,5) от раненых палуб");
    }

    @Test
    void botPlayerPlacesStandardFleetWithoutOverlap() {
        PlacementValidator validator = new PlacementValidator();
        BotPlayer bot = new BotPlayer(1, 10, new RandomFiringStrategy(), validator);
        bot.placeFleetRandomly(new Random(99L));

        int shipCells = 0;
        var grid = bot.getCurrBoard().getGrid();
        for (int r = 0; r < 10; r++) {
            for (int c = 0; c < 10; c++) {
                if (grid[r][c].getState() == State.PART_OF_SHIP) {
                    shipCells++;
                }
            }
        }

        // Стандартный флот: 1x4 + 2x3 + 3x2 + 4x1 = 20 палуб
        assertEquals(20, shipCells);
    }

    @Test
    void tournamentRunnerIsDeterministicForSameSeed() {
        TournamentRunner runner1 = new TournamentRunner(10, 42L);
        TournamentRunner runner2 = new TournamentRunner(10, 42L);

        TournamentResult res1 = runner1.runStrategy("Smart", new SmartFiringStrategy(), 50);
        TournamentResult res2 = runner2.runStrategy("Smart", new SmartFiringStrategy(), 50);

        assertEquals(res1, res2, "При одинаковом seed результаты турнира должны полностью совпадать");
        assertTrue(res1.avgShotsToWin() >= res1.minShots() && res1.avgShotsToWin() <= res1.maxShots());
    }
}