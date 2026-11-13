package com.worldexplorer.engine;

/** What the engine needs from a source of country questions (REST Countries today, anything tomorrow). */
public interface QuestionProvider {
    /** Builds one question, or returns null if it could not (see getLastError). */
    Game getRandomGame(String mode, int numOptions);

    /** Human readable reason for the last failure. */
    String getLastError();
}
