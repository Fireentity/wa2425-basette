package it.unipd.dei.webapp.util;

/**
 * A task that returns a result but may throw an exception.
 * Implementors define a single method with one argument
 * {@code call}.
 * @param <P> the type of the input to the function.
 * @param <R> the type of the result of the function.
 * @param <E> the type of exception that may be thrown.
 */
@FunctionalInterface
public interface CheckedFunction<P, R, E extends Throwable> {

    /**
     * Applies this function to the given argument.
     *
     * @param parameter the input parameter.
     * @return the function result.
     * @throws E if an exception occurs during execution.
     */
    R apply(P parameter) throws E;

}
