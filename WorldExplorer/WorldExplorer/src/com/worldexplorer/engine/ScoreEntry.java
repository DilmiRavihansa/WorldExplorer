package com.worldexplorer.engine;

/** One line of the leaderboard. */
public class ScoreEntry {
    private final String player;
    private final int score;
    private final int rank;

    public ScoreEntry(String player, int score) {
        this(player, score, 0);
    }

    public ScoreEntry(String player, int score, int rank) {
        this.rank = rank;
        this.player = player;
        this.score = score;
    }

    public String getPlayer() { return player; }
    public int getScore() { return score; }
    public int getRank() { return rank; }
}