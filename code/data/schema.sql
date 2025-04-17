-- Drop the klotski schema if it exists (along with any dependent objects)
DROP SCHEMA IF EXISTS klotski CASCADE;

-- Create the klotski schema
CREATE SCHEMA klotski;
COMMENT ON SCHEMA klotski IS 'Schema for the Klotski game webapp';

-- Table: users
CREATE TABLE klotski.users
(
    id       SERIAL,
    email    VARCHAR(256) NOT NULL UNIQUE,
    password VARCHAR(256) NOT NULL,
    PRIMARY KEY (id)
);
COMMENT ON TABLE klotski.users IS 'Registered users with login credentials.';

-- Table: boards
-- This table stores the current board state for each match, which will be updated as tiles are moved.
CREATE TABLE klotski.boards
(
    id     SERIAL,
    width  INT NOT NULL,
    height INT NOT NULL,
    exit_x INT NOT NULL,
    exit_y INT NOT NULL,
    PRIMARY KEY (id)
);
COMMENT ON TABLE klotski.boards IS 'Current board state for each match, including dimensions and exit coordinates for the winning tile.';

-- Table: matches
CREATE TABLE klotski.matches
(
    id               SERIAL,
    finished         BOOLEAN NOT NULL DEFAULT FALSE,
    user_id          INT     NOT NULL,
    board_id         INT     NOT NULL,
    initial_board_id INT     NOT NULL,
    created_at       TIMESTAMP        DEFAULT CURRENT_TIMESTAMP, -- Aggiunta la colonna created_at
    PRIMARY KEY (id),
    FOREIGN KEY (user_id) REFERENCES klotski.users (id),
    FOREIGN KEY (board_id) REFERENCES klotski.boards (id),
    FOREIGN KEY (initial_board_id) REFERENCES klotski.boards (id)
);

COMMENT ON TABLE klotski.matches IS 'Game matches with status information.';

-- Table: board_tiles
-- This table stores the current positions and dimensions of the tiles on the board.
CREATE TABLE klotski.tiles
(
    id       SERIAL,
    board_id INT     NOT NULL,
    x        INT     NOT NULL,
    y        INT     NOT NULL,
    width    INT     NOT NULL,
    height   INT     NOT NULL,
    winning  BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id),
    FOREIGN KEY (board_id) REFERENCES klotski.boards (id)
);

CREATE UNIQUE INDEX unique_winning_per_board
    ON klotski.tiles (board_id)
    WHERE winning = true;
COMMENT ON TABLE klotski.tiles IS 'Current positions and dimensions of the rectangular tiles for each board.';

-- Table: moves
CREATE TABLE klotski.moves
(
    id        SERIAL,
    direction SMALLINT NOT NULL,
    tile_id   INT      NOT NULL,
    match_id  INT      NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (match_id) REFERENCES klotski.matches (id),
    FOREIGN KEY (tile_id) REFERENCES klotski.tiles (id)
);
COMMENT ON TABLE klotski.moves IS 'Moves made during a match. Each move stores the direction, tile identifier, and associated match.';
