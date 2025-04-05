package it.unipd.dei.webapp.resource.entities;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonGenerator;
import it.unipd.dei.webapp.game.Direction;
import it.unipd.dei.webapp.resource.AbstractResource;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Objects;

/**
 * Concrete implementation of a rectangular tile.
 * Now implemented as a class and includes a boolean flag to indicate if it is a winning tile.
 */
public class Tile extends AbstractResource {

    private final Integer id;
    private final int width;
    private final int height;
    private final int x;
    private final int y;
    private final boolean winning;
    private final Integer boardMatchId;

    public Tile(Integer id, int width, int height, int x, int y, boolean winning, Integer boardMatchId) {
        this.id = id;
        this.width = width;
        this.height = height;
        this.x = x;
        this.y = y;
        this.winning = winning;
        this.boardMatchId = boardMatchId;
    }

    public int getBoardMatchId() {
        return boardMatchId;
    }

    public int getId() {
        return id;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean isWinning() {
        return winning;
    }

    /**
     * Moves this tile one unit in the specified direction while preserving the winning flag.
     */
    public Tile move(Direction direction) {
        return new Tile(id, width, height, x + direction.getX(), y + direction.getY(), winning, boardMatchId);
    }

    /**
     * Serializes the tile into a JSON object.
     */
    @Override
    public void toJSON(OutputStream out) throws IOException {
        if (out == null) {
            throw new IOException("Output stream cannot be null");
        }
        JsonFactory factory = new JsonFactory();
        try (JsonGenerator jg = factory.createGenerator(out)) {
            jg.writeStartObject();
            jg.writeNumberField("id", id);
            jg.writeNumberField("width", width);
            jg.writeNumberField("height", height);
            jg.writeNumberField("x", x);
            jg.writeNumberField("y", y);
            jg.writeBooleanField("winning", winning);
            jg.writeEndObject();
            jg.flush();
        } catch (Exception e) {
            throw new IOException("Error while writing JSON", e);
        }
    }

    @Override
    protected void writeJSON(OutputStream out) {

    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tile)) return false;
        Tile that = (Tile) o;
        return id == that.id &&
                width == that.width &&
                height == that.height &&
                x == that.x &&
                y == that.y &&
                winning == that.winning;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, width, height, x, y, winning);
    }

    @Override
    public String toString() {
        return "RectangularTile{" +
                "id=" + id +
                ", width=" + width +
                ", height=" + height +
                ", x=" + x +
                ", y=" + y +
                ", winning=" + winning +
                '}';
    }

    public int boardMatchIdResult() {
        return boardMatchId;
    }
}
