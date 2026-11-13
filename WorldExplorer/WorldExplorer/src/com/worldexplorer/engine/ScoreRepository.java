package com.worldexplorer.engine;

import java.util.List;

/** Persists rounds and reads rankings by player identity. */
public interface ScoreRepository {
    void addRound(String roundId, String player, String mode, int quizPoints, int bonusPoints);

    List<ScoreEntry> leaderboard(int limit, String player);
}
