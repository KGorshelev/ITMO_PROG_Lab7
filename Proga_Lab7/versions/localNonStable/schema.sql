DROP TABLE IF EXISTS lab_works;
DROP TABLE IF EXISTS users;
DROP TYPE IF EXISTS difficulty_enum;

CREATE TYPE difficulty_enum AS ENUM (
    'NORMAL',
    'VERY_HARD',
    'IMPOSSIBLE',
    'INSANE'
);

CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    password_hash TEXT NOT NULL
);

CREATE TABLE lab_works (
    id SERIAL PRIMARY KEY,
    name TEXT NOT NULL,
    coordinates_x REAL NOT NULL,
    coordinates_y INTEGER NOT NULL,
    creation_date TIMESTAMP WITH TIME ZONE NOT NULL,
    minimal_point REAL NOT NULL CHECK (minimal_point > 0),
    description TEXT NOT NULL,
    difficulty difficulty_enum, -- Может быть NULL
    discipline_name TEXT NOT NULL,
    discipline_practice_hours INTEGER NOT NULL,
    discipline_self_study_hours INTEGER NOT NULL,
    user_id INTEGER NOT NULL,

    CONSTRAINT fk_user
        FOREIGN KEY(user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);

ALTER TABLE lab_works ADD COLUMN key VARCHAR(255) UNIQUE NOT NULL;

