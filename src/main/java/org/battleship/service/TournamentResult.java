package org.battleship.service;

public record TournamentResult(
        String strategyName,
        int gamesPlayed,
        double avgShotsToWin,
        int minShots,
        int maxShots
) {}