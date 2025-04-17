package it.unipd.dei.webapp.parser;

/**
 * Functional interface representing a typed accessor for a field within an object.
 * <p>
 * This is a generic abstraction that retrieves a property ({@code P}) from an instance of type {@code T}.
 * It's commonly used in serialization/deserialization to extract field values from objects.
 * </p>
 *
 * @param <T> the type of the object containing the field.
 * @param <P> the type of the property (field) to be retrieved.
 */
@FunctionalInterface
public interface FieldSupplier<T,P> {


    /**
     * Retrieves the value of a specific field from the given object.
     *
     * @param instance the object instance to extract the field from.
     * @return the value of the field.
     */
    P getValue(T instance);
}
