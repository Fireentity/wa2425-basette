package it.unipd.dei.webapp.rest.resources.implementation;

import it.unipd.dei.webapp.config.BoardConfig;
import it.unipd.dei.webapp.config.BoardMapConfig;
import it.unipd.dei.webapp.dao.implementation.StartMatchDAO;
import it.unipd.dei.webapp.providers.TableProvider;
import it.unipd.dei.webapp.resource.entities.Board;
import it.unipd.dei.webapp.resource.entities.Message;
import it.unipd.dei.webapp.resource.entities.User;
import it.unipd.dei.webapp.resource.requests.StartMatchRequest;
import it.unipd.dei.webapp.rest.resources.AbstractRR;
import it.unipd.dei.webapp.util.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Handles the REST resource for starting a new Klotski match.
 * <p>
 * This class processes POST requests containing a {@link StartMatchRequest} and
 * initializes a new game board for the user based on a selected configuration.
 * </p>
 *
 * <p>
 * If successful, a {@link Board} object is returned in the response body.
 * </p>
 */
public class StartMatchRR extends AbstractRR {

    /**
     * Provides access to database table interfaces.
     */
    private final TableProvider tableProvider;

    /**
     * Helper class that provides access to predefined board configurations mapped by name.
     */
    private final BoardMapConfig boardMapConfig;

    /**
     * Creates a new {@code StartMatchRR}.
     *
     * @param req             the HTTP request
     * @param res             the HTTP response
     * @param con             the database connection
     * @param tableProvider   provides access to database tables
     * @param boardMapConfig  configuration map for starting boards
     */
    public StartMatchRR(HttpServletRequest req,
                        HttpServletResponse res,
                        Connection con,
                        TableProvider tableProvider,
                        BoardMapConfig boardMapConfig) {
        super("START", req, res, con);
        this.tableProvider = tableProvider;
        this.boardMapConfig = boardMapConfig;
    }

    /**
     * Executes the logic to initialize a new game match for the authenticated user.
     * <p>
     * It reads the configuration name from the request body, fetches the matching
     * board settings, and creates a new board and match entry in the database.
     * </p>
     *
     * @throws IOException if an I/O or database access error occurs
     */
    @Override
    protected void doServe() throws IOException {
        try {
            // Parse the matchId from the request URI.
            StartMatchRequest request = StartMatchRequest.fromJSON(req.getInputStream());
            BoardConfig config = boardMapConfig.getBoard(request.getConfiguration()).orElseThrow();
            User user = (User) req.getSession(true).getAttribute("user");

            // Use ResetDAO to reset the board for the specified match.
            Board board = new StartMatchDAO(con, tableProvider, config, user.id())
                    .access()
                    .getOutputParam();

            if (board == null) {
                Message m = new Message("Reset failed: user not found for id " + user.id());
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                m.toJSON(res.getOutputStream());
                return;
            }

            LOGGER.info("Board reset successfully for match id {}", user.id());
            res.setStatus(HttpServletResponse.SC_OK);
            board.toJSON(res.getOutputStream());
        } catch (SQLException ex) {
            ErrorCode.INVALID_DATABASE_OPERATION.sendError(LOGGER, res, ex);
        } catch (Exception ex) {
            ErrorCode.UNEXPECTED_START_MATCH_ERROR.sendError(LOGGER, res, ex);
        }
    }
}