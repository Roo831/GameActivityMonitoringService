-- Миграция 001: Создание таблицы activity_events
CREATE TABLE IF NOT EXISTS activity_events (
    id BIGSERIAL PRIMARY KEY,
    timestamp TIMESTAMP NOT NULL,
    action VARCHAR(50) NOT NULL,
    nickname VARCHAR(255) NOT NULL,
    game VARCHAR(50) NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_activity_game_nickname ON activity_events(game, nickname);
CREATE INDEX IF NOT EXISTS idx_activity_timestamp ON activity_events(timestamp);
CREATE INDEX IF NOT EXISTS idx_activity_game_timestamp ON activity_events(game, timestamp);

-- Миграция 002: Создание таблицы strong_signals
CREATE TABLE IF NOT EXISTS strong_signals (
    id BIGSERIAL PRIMARY KEY,
    gps_coordinates TEXT NOT NULL
);

-- Миграция 003: Создание таблицы strong_signals_players
CREATE TABLE IF NOT EXISTS strong_signals_players (
    signal_id BIGINT NOT NULL REFERENCES strong_signals(id) ON DELETE CASCADE,
    player_name VARCHAR(255) NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_signal_id ON strong_signals_players(signal_id);
