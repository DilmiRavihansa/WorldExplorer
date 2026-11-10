package com.worldexplorer.engine;

import java.util.List;

/** Where final scores are stored. The engine only knows this interface, not the file format. */
public interface ScoreRepository {
    void add(String player, int score);

    default void addRound(String roundId, String player, String mode, int quizPoints, int bonusPoints) {
        add(player, quizPoints + bonusPoints);
    }

    default List<ScoreEntry> leaderboard(int n, String player) {
        return top(n);
    }

    /** Best scores, highest first. */
    List<ScoreEntry> top(int n);
}
