package it.unipd.dei.webapp.rest;

import it.unipd.dei.webapp.dao.GetBoardDAO;
import it.unipd.dei.webapp.dao.InsertMoveDAO;
import it.unipd.dei.webapp.dao.UpdateBoardDAO;
import it.unipd.dei.webapp.game.Direction;
import it.unipd.dei.webapp.resource.entities.Actions;
import it.unipd.dei.webapp.resource.entities.Message;
import it.unipd.dei.webapp.resource.entities.Move;
import it.unipd.dei.webapp.resource.entities.Tile;
import it.unipd.dei.webapp.util.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * A REST resource for moving a tile in the game.
 *
 * <p>
 * This resource expects a POST request with a JSON object representing a move.
 * The JSON should have the following structure:
 * <pre>
 * {
 *   "move": {
 *     "id": 123,                // Optional: may be null
 *     "direction": 1,           // 1=RIGHT, 2=LEFT, 3=TOP, 4=DOWN
 *     "tileId": 5,
 *     "matchId": 2
 *   }
 * }
 * </pre>
 * On success, the resource returns the move as a JSON object.
 * </p>
 *
 * <p>
 * The resource first inserts the move record into the database using {@link InsertMoveDAO}.
 * It then retrieves a dummy board configuration and searches for the tile to be moved.
 * The new position is computed using the {@code move} method of {@link Tile}. Before updating the
 * board, the new move is validated: if the new position is either out of bounds (negative coordinates)
 * or already occupied by another tile, an error is returned using the {@code ErrorCode.INVALID_MOVEMENT}
 * case.
 * </p>
 *
 * @see Move
 * @see InsertMoveDAO
 * @see UpdateBoardDAO
 * @see Tile
 */
public final class MoveTileRR extends AbstractRR {

    /**
     * Creates a new REST resource for moving a tile.
     *
     * @param req the HTTP request.
     * @param res the HTTP response.
     * @param con the connection to the database.
     */
    public MoveTileRR(final HttpServletRequest req, final HttpServletResponse res, Connection con) {
        super(Actions.MOVE_TILE, req, res, con);
    }

    @Override
    protected void doServe() throws IOException {
        Move move = null;
        Message m = null;
        try {
            // Deserialize the move object from the JSON request body.
            move = Move.fromJSON(req.getInputStream());

            // Insert the move record into the database.
            new InsertMoveDAO(con, move).access();

            // Retrieve a dummy board configuration.
            // For demonstration, we assume the board configuration is identified by "board1".
            List<Tile> board = new GetBoardDAO(con, move.getMatchId()).access().getOutputParam();

            // Look for the tile corresponding to the move's tileId.
            Tile currentTile = null;
            for (Tile t : board) {
                if (t.getId() == move.getTileId()) {
                    currentTile = t;
                    break;
                }
            }

            if (currentTile != null) {
                // Determine the movement direction from the move's direction code.
                Direction direction = Direction.fromCode(move.getDirection());
                // Compute the new tile position using the move method.
                Tile newTile = currentTile.move(direction);

                // Check if the movement is valid.
                if (!isMovementValid(board, currentTile, newTile)) {
                    // Log the invalid movement error.
                    LOGGER.warn("Invalid movement: tile %d cannot move to (%d,%d).", currentTile.getId(), newTile.getX(), newTile.getY());
                    m = new Message(ErrorCode.INVALID_MOVEMENT.getErrorMessage(),
                            String.valueOf(ErrorCode.INVALID_MOVEMENT.getErrorCode()),
                            "Movement leads to collision or out-of-bounds position.");
                    res.setStatus(ErrorCode.INVALID_MOVEMENT.getHTTPCode());
                    m.toJSON(res.getOutputStream());
                    return;
                }

                // Update the board tile's position in the database.
                // The matchId from the move represents the board's identifier.
                new UpdateBoardDAO(con, move.getMatchId(), move.getTileId(), newTile.getX(), newTile.getY()).access();
            } else {
                // Log a warning if the tile is not found in the board configuration.
                LOGGER.warn("Tile with id %d not found in board configuration.", move.getTileId());
            }

            // Log the successful move and board update.
            LOGGER.info("Move recorded and board updated for match %d, tile %d moved.", move.getMatchId(), move.getTileId());

            // Return the move object as JSON in the response.
            res.setStatus(HttpServletResponse.SC_OK);
            move.toJSON(res.getOutputStream());
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            // Handle cases where the move JSON format is incorrect.
            LOGGER.warn("Invalid format in move tile request.", e);
            m = new Message("Invalid format in move tile request.", "E4A7", e.getMessage());
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            m.toJSON(res.getOutputStream());
        } catch (SQLException e) {
            // Handle any SQL/database errors.
            LOGGER.error("Database error while processing move tile.", e);
            m = new Message("Database error while processing move tile.", "E5A1", e.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        } catch (IOException e) {
            // Handle input/output exceptions.
            LOGGER.error("I/O error while processing move tile request.", e);
            m = new Message("I/O error while processing move tile request.", "E5A1", e.getMessage());
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            m.toJSON(res.getOutputStream());
        }
    }

    /**
     * Checks if the movement from the current tile to the new tile is valid.
     *
     * <p>
     * A movement is considered valid if:
     * <ul>
     *   <li>The new coordinates are not negative.</li>
     *   <li>The new position is not already occupied by another tile.</li>
     * </ul>
     * </p>
     *
     * @param board the current board configuration.
     * @param currentTile the tile to be moved.
     * @param newTile the tile with the updated coordinates.
     * @return {@code true} if the movement is valid; {@code false} otherwise.
     */
    private boolean isMovementValid(List<Tile> board, Tile currentTile, Tile newTile) {
        // Check that new coordinates are not negative.
        if (newTile.getX() < 0 || newTile.getY() < 0) {
            return false;
        }
        // Check that no other tile occupies the new position.
        for (Tile t : board) {
            if (t.getId() != currentTile.getId()) {
                if (t.getX() == newTile.getX() && t.getY() == newTile.getY()) {
                    return false;
                }
            }
        }
        return true;
    }
}
