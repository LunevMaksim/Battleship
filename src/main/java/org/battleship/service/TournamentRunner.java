package org.battleship.service;

import org.battleship.model.Coordinate;
import org.battleship.model.State;
import org.battleship.player.BotPlayer;
import org.battleship.strategy.FiringStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Проводит серию симуляций (турнир) для оценки стратегий стрельбы
 * по среднему числу выстрелов до победы при фиксированном seed.
 */
public class TournamentRunner {

    private final int boardSize;
    private final long baseSeed;
    private final PlacementValidator validator;

    public TournamentRunner(int boardSize, long baseSeed) {
        this.boardSize = boardSize;
        this.baseSeed = baseSeed;
        this.validator = new PlacementValidator();
    }

    public TournamentResult runStrategy(String name, FiringStrategy strategy, int gamesCount) {
        int totalShotsToWin = 0;
        int minShots = Integer.MAX_VALUE;
        int maxShots = Integer.MIN_VALUE;

        for (int game = 0; game < gamesCount; game++) {
            // Отдельный детерминированный генератор на каждую партию для полной воспроизводимости
            Random random = new Random(baseSeed + game);

            BotPlayer attacker = new BotPlayer(1, boardSize, strategy, validator);
            BotPlayer defender = new BotPlayer(2, boardSize, new RandomFiringStrategy(), validator);

            attacker.placeFleetRandomly(random);
            defender.placeFleetRandomly(random);

            int shots = playSingleSoloSimulation(attacker, defender, random);
            totalShotsToWin += shots;
            minShots = Math.min(minShots, shots);
            maxShots = Math.max(maxShots, shots);
        }

        double avg = (double) totalShotsToWin / gamesCount;
        return new TournamentResult(name, gamesCount, avg, minShots, maxShots);
    }

    /**
     * Считает число выстрелов, которое потребовалось атакующему для потопления всего флота защитника.
     */
    private int playSingleSoloSimulation(BotPlayer attacker, BotPlayer defender, Random random) {
        int shots = 0;
        var defenderGrid = defender.getCurrBoard().getGrid();
        var knowledgeGrid = attacker.getKnowledge().getKnowledgeBoard().getGrid();

        while (defender.hasAliveShips()) {
            Coordinate shot = attacker.chooseShot(defender.getCurrBoard(), random);
            shots++;

            int r = shot.row();
            int c = shot.col();
            State actual = defenderGrid[r][c].getState();

            if (actual == State.PART_OF_SHIP) {
                defenderGrid[r][c].setState(State.HIT);
                knowledgeGrid[r][c].setState(State.HIT);
            } else {
                if (actual == State.EMPTY_SPACE) {
                    defenderGrid[r][c].setState(State.MISS);
                }
                knowledgeGrid[r][c].setState(State.MISS);
            }
        }
        return shots;
    }

    public void printTable(List<TournamentResult> results) {
        System.out.println("\n=== РЕЗУЛЬТАТЫ ТУРНИРА ===");
        System.out.printf(Locale.US, "| %-28s | %-7s | %-22s | %-7s | %-7s |%n",
                "Стратегия", "Партий", "Среднее выстрелов", "Мин", "Макс");
        System.out.println("|------------------------------|---------|------------------------|---------|---------|");
        for (TournamentResult r : results) {
            System.out.printf(Locale.US, "| %-28s | %-7d | %-22.2f | %-7d | %-7d |%n",
                    r.strategyName(), r.gamesPlayed(), r.avgShotsToWin(), r.minShots(), r.maxShots());
        }
    }

    public static void main(String[] args) {
        TournamentRunner runner = new TournamentRunner(10, 42L);
        List<TournamentResult> results = new ArrayList<>();
        results.add(runner.runStrategy("Random", new RandomFiringStrategy(), 1000));
        results.add(runner.runStrategy("Checkerboard", new CheckerboardFiringStrategy(), 1000));
        results.add(runner.runStrategy("Smart (Hunt+Remaining)", new SmartFiringStrategy(), 1000));
                runner.printTable(results);
    }
}