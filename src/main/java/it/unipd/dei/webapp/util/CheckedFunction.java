package it.unipd.dei.webapp.util;

/**
 * A task that returns a result but may throw an exception.
 * Implementors define a single method with one argument
 * {@code call}.
 */
@FunctionalInterface
public interface CheckedFunction<P, R, E extends Throwable> {

    R apply(P parameter) throws E;

}
