package it.unipd.dei.webapp.resource.entities;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import it.unipd.dei.webapp.resource.AbstractResource;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Represents a move made during a match.
 */
public class Move extends AbstractResource {

    private final Short direction;
    private final int tileId;
    private final int matchId;

    public Move(Short direction, int tileId, int matchId) {
        this.direction = direction;
        this.tileId = tileId;
        this.matchId = matchId;
    }

    public Short getDirection() {
        return direction;
    }

    public int getTileId() {
        return tileId;
    }

    public int getMatchId() {
        return matchId;
    }

    /**
     * Costruisce una mossa a partire da una rappresentazione JSON.
     * Si attende un JSON del tipo:
     * <pre>
     * {
     *   "move": {
     *     "id": 123,                // Può essere null
     *     "direction": 1,
     *     "tileId": 5,
     *     "matchId": 2
     *   }
     * }
     * </pre>
     *
     * @param in il flusso di input contenente il JSON.
     * @return un oggetto Move costruito a partire dai dati.
     * @throws IOException se si verifica un errore durante il parsing.
     */
    public static Move fromJSON(final InputStream in) throws IOException {
        Integer id = null;
        Short direction = null;
        int tileId = 0;
        int matchId = 0;

        try {
            final JsonParser jp = JSON_FACTORY.createParser(in);
            // Avanza finché non viene trovato il campo "move"
            while (jp.getCurrentToken() != JsonToken.FIELD_NAME || !"move".equals(jp.getCurrentName())) {
                if (jp.nextToken() == null) {
                    LOGGER.error("No move object found in the stream.");
                    throw new EOFException("Unable to parse JSON: no move object found.");
                }
            }
            // Entra nell'oggetto "move"
            while (jp.nextToken() != JsonToken.END_OBJECT) {
                if (jp.getCurrentToken() == JsonToken.FIELD_NAME) {
                    switch (jp.getCurrentName()) {
                        case "direction":
                            jp.nextToken();
                            direction = Short.parseShort(jp.getText());
                            break;
                        case "tileId":
                            jp.nextToken();
                            tileId = Integer.parseInt(jp.getText());
                            break;
                        case "matchId":
                            jp.nextToken();
                            matchId = Integer.parseInt(jp.getText());
                            break;
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.error("Unable to parse a Move object from JSON.", e);
            throw e;
        }
        return new Move(direction, tileId, matchId);
    }

    @Override
    protected void writeJSON(OutputStream out) throws IOException {
        JsonGenerator jg = JSON_FACTORY.createGenerator(out);
        jg.writeStartObject();
        jg.writeNumberField("direction", direction);
        jg.writeNumberField("tileId", tileId);
        jg.writeNumberField("matchId", matchId);
        jg.writeEndObject();
        jg.flush();
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((direction == null) ? 0 : direction.hashCode());
        result = prime * result + tileId;
        result = prime * result + matchId;
        return result;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        Move move = (Move) o;
        return getTileId() == move.getTileId() && getMatchId() == move.getMatchId() && getDirection().equals(move.getDirection());
    }

    @Override
    public String toString() {
        return "Move [direction=" + direction + ", tileId=" + tileId + ", matchId=" + matchId + "]";
    }
}
