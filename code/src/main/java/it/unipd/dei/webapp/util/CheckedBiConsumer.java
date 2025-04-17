package it.unipd.dei.webapp.util;

/**
 * A task that does not return a result but may throw an exception.
 * Implementors define a single method with one argument
 * {@code call}.
 */
@FunctionalInterface
public interface CheckedBiConsumer<T,V, E extends Throwable> {

    /**
     * Executes or throws an exception if unable to do so.
     *
     * @throws Exception if unable to compute
     */
    void accept(T object1, V object2) throws E;

}
