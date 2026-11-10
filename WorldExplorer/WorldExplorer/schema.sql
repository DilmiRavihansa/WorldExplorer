CREATE DATABASE IF NOT EXISTS worldexplorer_db CHARACTER SET utf8mb4;
USE worldexplorer_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    username VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    password_hash VARCHAR(255) CHARACTER SET ascii NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY users_username_unique (username)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS game_scores (
    round_id CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    user_id BIGINT UNSIGNED NOT NULL,
    game_mode VARCHAR(60) NOT NULL,
    quiz_points INT NOT NULL,
    bonus_points INT NOT NULL,
    total_points INT GENERATED ALWAYS AS (quiz_points + bonus_points) STORED,
    played_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (round_id),
    KEY scores_user_total (user_id, total_points),
    CONSTRAINT scores_user_fk FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE = InnoDB;

-- For a fresh installation, replace the placeholder before running this statement.
CREATE USER IF NOT EXISTS 'worldexplorer_app'@'localhost'
    IDENTIFIED BY 'REPLACE_WITH_LOCAL_APP_PASSWORD' REQUIRE SSL;

GRANT SELECT, INSERT ON worldexplorer_db.users TO 'worldexplorer_app'@'localhost';
GRANT SELECT, INSERT ON worldexplorer_db.game_scores TO 'worldexplorer_app'@'localhost';
