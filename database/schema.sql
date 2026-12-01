CREATE DATABASE IF NOT EXISTS healthapp
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE healthapp;

CREATE TABLE IF NOT EXISTS users (
    id                  VARCHAR(36)  PRIMARY KEY,
    name                VARCHAR(100) NOT NULL,
    age                 INT          NOT NULL,
    gender              VARCHAR(10)  NOT NULL,
    height_cm           DOUBLE       NOT NULL,
    weight_kg           DOUBLE       NOT NULL,
    activity_level      VARCHAR(20)  NOT NULL,
    goal_type           VARCHAR(20)  NULL,
    goal_target_weight  DOUBLE       NULL
);

CREATE TABLE IF NOT EXISTS activities (
    id        VARCHAR(36)  PRIMARY KEY,
    user_id   VARCHAR(36)  NOT NULL,
    type      VARCHAR(20)  NOT NULL,
    name      VARCHAR(100) NOT NULL,
    minutes   INT          NOT NULL,
    log_date  DATE         NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS meals (
    id        VARCHAR(36) PRIMARY KEY,
    user_id   VARCHAR(36) NOT NULL,
    meal_type VARCHAR(20) NOT NULL,
    log_date  DATE        NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS food_items (
    id                 INT AUTO_INCREMENT PRIMARY KEY,
    meal_id            VARCHAR(36)  NOT NULL,
    name               VARCHAR(100) NOT NULL,
    calories_per_portion DOUBLE     NOT NULL,
    portions           DOUBLE       NOT NULL,
    FOREIGN KEY (meal_id) REFERENCES meals(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS water_logs (
    id         VARCHAR(36) PRIMARY KEY,
    user_id    VARCHAR(36) NOT NULL,
    volume_ml  INT         NOT NULL,
    log_date   DATE        NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS sleep_logs (
    id          VARCHAR(36) PRIMARY KEY,
    user_id     VARCHAR(36) NOT NULL,
    sleep_time  DATETIME    NOT NULL,
    wake_time   DATETIME    NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);