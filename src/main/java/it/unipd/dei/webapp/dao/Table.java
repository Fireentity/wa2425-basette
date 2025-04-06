package it.unipd.dei.webapp.dao;

import it.unipd.dei.webapp.util.CheckedFunction;
import org.intellij.lang.annotations.Language;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface Table {

    /**
     * Executes a SQL command that could modify the database and is not expected to return a ResultSet <br />
     * The return value should be wrapped in a try-with-resource block to avoid blocking resources
     *
     * @param sql        The SQL command to be prepared
     * @param parameters The SQL command values to be replaced in the prepared query
     * @return The statement, wrapped as a java.sql.Statement
     * @throws SQLException if there's an unexpected database error
     */
    default Statement update(Connection connection, @Language("SQL") String sql, Object... parameters) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        prepare(statement, parameters);
        statement.executeUpdate();
        return statement;
    }

    /**
     * Executes a SQL command that modifies the database generating new rows <br />
     * The return value should be wrapped in a try-with-resource block to avoid blocking resources
     *
     * @param sql        The SQL command to be prepared
     * @param parameters The SQL command values to be replaced in the prepared query
     * @return The resulting keys, wrapped as a ResultSet
     * @throws SQLException if there's an unexpected database error
     */
    default ResultSet updateReturnKeys(Connection connection, @Language("SQL") String sql, Object... parameters) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
        prepare(statement, parameters);
        statement.executeUpdate();
        return statement.getGeneratedKeys();
    }

    /**
     * Executes a SQL command that does not modify the database and returns a ResultSet <br />
     * The return value should be wrapped in a try-with-resource block to avoid blocking resources
     *
     * @param sql        The SQL command to be prepared
     * @param parameters The SQL command values to be replaced in the prepared query
     * @return The result, wrapped as a ResultSet
     * @throws SQLException if there's an unexpected database error
     */
    default ResultSet query(Connection connection, @Language("SQL") String sql, Object... parameters) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(
                sql,
                ResultSet.TYPE_SCROLL_INSENSITIVE,
                ResultSet.CONCUR_READ_ONLY
        );
        prepare(statement, parameters);
        return statement.executeQuery();
    }

    private void prepare(PreparedStatement statement, Object[] parameters) throws SQLException {
        for (int i = 0; i < parameters.length; i++) {
            statement.setObject(i + 1, parameters[i]);
        }
    }

    default <T, K> Map<K, T> mapToMap(
            ResultSet result,
            CheckedFunction<ResultSet, T, SQLException> mapToObjectFunction,
            CheckedFunction<ResultSet, K, SQLException> mapToKeyFunction
    ) throws SQLException {
        Map<K, T> map = new HashMap<>();

        result.beforeFirst();

        while (result.next()) {
            K key = mapToKeyFunction.apply(result);
            T value = mapToObjectFunction.apply(result);
            map.put(key, value);
        }

        return map;
    }

    default <T> List<T> mapToList(
            ResultSet result,
            CheckedFunction<ResultSet, T, SQLException> mapToObjectFunction
    ) throws SQLException {
        List<T> list = new ArrayList<>();

        result.beforeFirst();

        while (result.next()) {
            list.add(mapToObjectFunction.apply(result));
        }

        return list;
    }

    default <T> T mapToSingle(
            ResultSet result,
            CheckedFunction<ResultSet, T, SQLException> mapToObjectFunction
    ) throws SQLException {

        result.beforeFirst();

        if (!result.next()) {
            return null;
        }
        return mapToObjectFunction.apply(result);
    }
}
