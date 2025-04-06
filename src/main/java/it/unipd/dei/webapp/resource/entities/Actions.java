package it.unipd.dei.webapp.resource.entities;

/**
 * Contains constants for the actions performed by the application.
 *
 * @author Nicola Ferro
 * @version 1.00
 * @since 1.00
 */
public final class Actions {

	public static final String MOVE_TILE = "STATEMENT_MOVE_TILE";
	public static final String START_GAME = "STATEMENT_START_GAME";
	public static final String AUTHENTICATE_USER = "STATEMENT_AUTHENTICATE_USER";

    private Actions() {
		throw new AssertionError(String.format("No instances of %s allowed.", Actions.class.getName()));
	}
}