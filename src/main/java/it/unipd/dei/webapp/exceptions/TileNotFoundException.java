package it.unipd.dei.webapp.exceptions;

public class TileNotFoundException extends RuntimeException {
    public TileNotFoundException(String message) {
        super(message);
    }
}
