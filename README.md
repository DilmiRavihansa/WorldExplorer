# World Explorer

World Explorer is a Java Swing geography quiz with three modes covering countries, capitals, and flags.

## Run with MySQL

Use JDK 17 or later and MySQL Server 8.0. Open the MySQL connection in Workbench with a schema administrator account. Open `WorldExplorer/WorldExplorer/schema.sql` using **File → Open SQL Script**. On a fresh setup, replace the password placeholder with the password for the MySQL service account, then execute the script with the lightning-bolt button. An existing account keeps its current password. The game uses the `worldexplorer_db` schema and the `worldexplorer_app` account over TLS by default.

Open `WorldExplorer/WorldExplorer/pom.xml` as a Maven project in IntelliJ so it loads MySQL Connector/J. Create a run configuration for `com.worldexplorer.peripherals.screens.LoginGUI`, use the directory containing `pom.xml` as the working directory, and set `WORLD_EXPLORER_DB_PASSWORD` to the MySQL service account password in the run configuration. For a local launch without environment variables, create `mysql.local.properties` next to `pom.xml` with a `db.password=your_mysql_password` line. Git ignores this file. The environment variable takes precedence when both are set. You can also set `WORLD_EXPLORER_DB_USER` or `WORLD_EXPLORER_DB_URL` if your local setup differs.

Choose **Create an account**, enter a username and password, then sign in. The game stores each round with separate quiz and bonus points. The leaderboard shows each player's highest round total, with alphabetical ordering for ties. It shows the top ten and includes your own position if it is lower. Accounts and scores from the old local files are separate from the MySQL records.

Set `RESTCOUNTRIES_API_KEY` in the run configuration or set `api.key` in `WorldExplorer/WorldExplorer/src/config.properties`. This file also controls the round length, timer, and bonus frequency.

## Game flow

1. Create an account and sign in, or resume a valid remembered session.
2. Select a mode. The game loads a question in the background and starts the timer when the question is visible.
3. Choose an answer or let the timer expire. Correct geography answers earn 10 points. Every 50 points increases the level, with up to six answer options.
4. If the round continues after the configured number of geography questions, the game offers a Fish API bonus when available. A correct bonus answer earns 20 points by default.
5. Finish the round to see your score, accuracy, and ranking. You can replay or select another mode.

## Coursework themes

- **Low coupling and high cohesion.** `GameEngine` manages a round through the `QuestionProvider`, `BonusProvider`, and `ScoreRepository` interfaces. `AuthService` uses `UserRepository` for account storage. `LoginGUI` wires the implementations together.
- **Event-driven programming.** Swing listeners report clicks and selections to `GameGUI`. Timer events handle countdowns and answer feedback. `SwingWorker` completion events deliver questions to the window.
- **Interoperability.** `GameServer` reads REST Countries JSON over HTTP. `FishServer` decodes the Fish API's CSV and Base64 image data. The repositories use JDBC to exchange account and score data with MySQL.
- **Virtual identity.** The player's username identifies their account across sign-in, remembered sessions, and the leaderboard. `AuthService` verifies passwords against salted PBKDF2 hashes, and MySQL links scores to the account's user ID.
