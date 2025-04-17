package it.unipd.dei.webapp.resource.entities;

/**
 * Contains constants for the actions performed by the application.
 *
 * @author Nicola Ferro
 * @version 1.00
 * @since 1.00
 */
public final class Actions {

	public static final String RESET_MATCH = "RESET_MATCH";
	public static final String LOGIN = "LOGIN";
	public static final String REPLAY_MOVES = "REPLAY_MOVES";
	public static final String MOVE_TILE = "MOVE_TILE";
	public static final String GET_TILES = "GET_TILES";
	public static final String GET_MATCHES = "GET_MATCHES";
	public static final String START_MATCH = "START_MATCH";
	public static final String LOGIN_USER = "LOGIN_USER";
	public static final String GET_BOARD_CONFIGURATION = "GET_BOARD_CONFIGURATION";
	public static final String GET_BOARD = "GET_BOARD";
	public static final String UNDO_MOVE = "UNDO_MOVE";

    private Actions() {
		throw new AssertionError(String.format("No instances of %s allowed.", Actions.class.getName()));
	}
}