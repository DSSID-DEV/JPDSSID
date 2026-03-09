package com.dssid.dev.persistence.resolver;

import com.dssid.dev.config.YamlLoader;
import com.dssid.dev.database.MyConnection;
import com.dssid.dev.database.impl.MySQLConnection;
import com.dssid.dev.database.impl.PostgreSQLMyConnection;
import com.dssid.dev.database.impl.SQLConnection;
import com.dssid.dev.persistence.config.annotation.Id;
import com.dssid.dev.persistence.config.annotation.JPColumn;
import com.dssid.dev.persistence.config.annotation.JPTable;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class ResolverEntity {

    private static final String SET = "set ";
    private static final String REGEX = "([a-z])([A-Z]+)";
    private static final String TABLE = "table";
    private static final Map<String, String> entityMap = new HashMap<>();

    public static PreparedStatement createPeparetmentInsert(Class<?> entityClass, Object entity) throws SQLException, IllegalAccessException {
        var buildInsertSQL = buildInsertSQL(entityClass);
        var connection = openConnection();
        var ps = connection.prepareStatement(buildInsertSQL, Statement.RETURN_GENERATED_KEYS);
        int columnIndex = 0;
        for (Field field : entityClass.getDeclaredFields()) {
            field.setAccessible(true);
            if (!field.getName().equals("id")) {
                setParameters(field, entity, ++columnIndex, ps);
            }
        }
        return ps;
    }

    public static PreparedStatement createPeparetmentUpdate(Class<?> entityClass, Object entity, Object id) throws SQLException, IllegalAccessException {
        var buildUpdateSQL = buildUpdateSQL(entityClass);
        var connection = openConnection();
        var ps = connection.prepareStatement(buildUpdateSQL);
        int columnIndex = 0;

        for (Field field : entityClass.getDeclaredFields()) {
            field.setAccessible(true);
            if (!field.isAnnotationPresent(Id.class)) {
                setParameters(field, entity, ++columnIndex, ps);
            }
        }
        ps.setObject(++columnIndex, id);
        return ps;
    }

    public static PreparedStatement createPreparetmentSelect(Class<?> entityClass, Object id) throws SQLException {

        String buildSelectSQL = id != null ?
                buildSelectSQL(entityClass, true) :
                buildSelectSQL(entityClass, false);
        var connection = openConnection();
        var ps = connection.prepareStatement(buildSelectSQL);
        if(id != null) {
            ps.setObject(1, id);
        }
        return ps;
    }

    public static void executeDelete(Class<?> entityClass, Object identity) {
        String buildDeleteSQL = buildDeleteByIdSQL(entityClass);
        try (var connection = openConnection()){
            var ps = connection.prepareStatement(buildDeleteSQL);
            if(identity != null) {
                ps.setObject(1, identity);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static String buildDeleteByIdSQL(Class<?> entity) {
        StringBuilder deleteByIdBuilder = new StringBuilder();
        deleteByIdBuilder.append("delete from ")
                .append(getNameTable(entity))
                .append(" where ");
        String clause = Arrays.stream(entity.getDeclaredFields())
                .filter(field -> field.isAnnotationPresent(Id.class))
                .findFirst().get().getName();
        deleteByIdBuilder.append(clause)
                .append(" = ?");

        return deleteByIdBuilder.toString();
    }

    private static String buildSelectSQL(Class<?> entity, boolean byId) {
        StringBuilder selectBuilder = new StringBuilder();
        selectBuilder.append("select ");
        String columns = "";
        String clause = "";
        for(Field field : entity.getDeclaredFields()) {
            field.setAccessible(true);
            if(field.isAnnotationPresent(Id.class) && byId) {
                clause += field.getName() + " = ?";
            }
            columns += getColumn(field)+ ", ";
        }
        selectBuilder.append(columns.substring(0, columns.lastIndexOf(",")))
                .append(" from ")
                .append(getNameTable(entity));
        if (byId) {
            selectBuilder.append(" where ")
                    .append(clause);
        }
        return selectBuilder.toString();
    }

    public static Map<String, String> resolver(Class<?> clazz) {

        var tableName = clazz.isAnnotationPresent(JPTable.class) ? getTableName(clazz.getAnnotation(JPTable.class)) :
                getNameTableFromEntity(clazz.getName());

        entityMap.put(TABLE, tableName);

        Arrays.stream(clazz.getFields()).forEach(ResolverEntity::getColumnName);

        return entityMap;
    }

    private static String getColumn(Field field) {
        return (field.isAnnotationPresent(JPColumn.class)
                &&!getColumnName(field.getAnnotation(JPColumn.class)).isBlank()) ?
                        getColumnName(field.getAnnotation(JPColumn.class)) :
                convertToSnakeCase(field.getName());

    }

    private static void getColumnName(Field field) {
        String columnName = field.isAnnotationPresent(JPColumn.class) ?
                getColumnName(field.getAnnotation(JPColumn.class)) :
                convertToSnakeCase(field.getName());
        entityMap.put(field.getName(), columnName);
    }

    private static String getColumnName(JPColumn annotation) {
        return annotation.name();
    }

    private static String getNameTableFromEntity(String name) {
        return convertToSnakeCase(name);
    }

    private static String convertToSnakeCase(String name) {
        return name.replaceAll(REGEX, "$1_$2");
    }

    private static String getTableName(JPTable annotation) {
        return annotation.schema().isBlank() ?
                annotation.name() :
                annotation.schema()
                        .concat(".")
                        .concat(annotation.name());
    }

    private static void setParameters(Field field, Object entity, int columnIndex, PreparedStatement ps) throws IllegalAccessException, SQLException {
        var fieldName = field.getName();
        Class<?> type = field.getType();
        System.out.println(field.getName() + " = " + field.get(entity));
        setParameter(columnIndex, type, field.get(entity), ps);
    }

    private static String buildInsertSQL(Class<?> entity) {

        StringBuilder insertBuilder = new StringBuilder();
        insertBuilder.append("insert into ")
                .append(getNameTable(entity))
                .append(" ")
                .append("(");

        String columns = "";
        String parameters = "";

        for(Field field : entity.getDeclaredFields()) {
            field.setAccessible(true);
            if(!field.isAnnotationPresent(Id.class)) {
                columns += getColumn(field)+ ", ";
                parameters += "?, ";
            }
        }
        insertBuilder.append(columns.substring(0, columns.lastIndexOf(",")))
                .append(") values (")
                .append(parameters.substring(0, parameters.lastIndexOf(",")))
                .append(")");
        return insertBuilder.toString();
    }

    private static String buildUpdateSQL(Class<?> entity) {

        StringBuilder updateBuilder = new StringBuilder();
        updateBuilder.append("update ")
                .append(getNameTable(entity))
                .append(" ");

        String set = Arrays.stream(entity.getDeclaredFields())
                .filter(field -> !field.isAnnotationPresent(Id.class))
                .map(field ->   getColumn(field)).collect(Collectors.joining(" = ?, "));

        updateBuilder.append(SET.concat(set));
        updateBuilder.append(" = ? where ");

        String parameters = Arrays.stream(entity.getDeclaredFields()).filter(field -> field.isAnnotationPresent(Id.class))
                .map(Field::getName).findFirst().orElse(null).concat(" = ?");

        updateBuilder.append(parameters);
        return updateBuilder.toString();
    }


    private static String getNameTable(Class<?> entity) {
        return entity.isAnnotationPresent(JPTable.class) ? getTableName(entity.getAnnotation(JPTable.class)) :
                convertToSnakeCase(entity.getSimpleName());
    }

    private static Connection openConnection() throws SQLException {
        var banco = YamlLoader.carregar();
        MyConnection connection = null;
        if (banco.getDatabase().getName().equals("MySQL")) {
            connection = new MySQLConnection();
        } else if (banco.getDatabase().getName().equals("SQL")) {
            connection = new SQLConnection();
        } else if (banco.getDatabase().getName().equals("PostgreSQL")) {
            connection = new PostgreSQLMyConnection();
        } else {
            throw new RuntimeException("Não foi configurado nenhuma conexão de banco de dados!");
        }
        return connection.openConnection(banco);
    }
    private static void setParameter(int columnIndex,Class<?> type, Object value, PreparedStatement ps) throws SQLException {
        if (type.equals(Long.class) || type.equals(long.class)) {
            ps.setLong(columnIndex, value != null ? Long.parseLong(value.toString()) : null);
        } else if (type.equals(BigDecimal.class)) {
            ps.setBigDecimal(columnIndex, value != null ? (BigDecimal) value :  null);
        } else if (type.equals(Double.class) || type.equals(double.class)) {
            ps.setDouble(columnIndex, value != null ? Double.parseDouble(value.toString()) : 0.0);
        } else if (type.equals(Float.class) || type.equals(float.class)) {
            ps.setFloat(columnIndex, value != null ? Float.parseFloat(value.toString()) : null);
        } else if (type.equals(Integer.class) || type.equals(int.class)) {
            ps.setInt(columnIndex, value != null ? Integer.parseInt(value.toString()) : null);
        } else if(type.equals(LocalDate.class)) {
            ps.setDate(columnIndex, value != null ? Date.valueOf(LocalDate.parse(value.toString())) : null);
        } else if(type.equals(LocalDateTime.class)) {
            ps.setTimestamp(columnIndex, value != null ? Timestamp.valueOf(value.toString()) : null);
        } else if(type.equals(LocalTime.class)) {
            ps.setTime(columnIndex, value != null ? Time.valueOf(value.toString()) : null);
        } else if(type.equals(String.class) || type.equals(Character.class) || type.equals(char.class)) {
            ps.setString(columnIndex, value != null ? value.toString() : null);
        } else if(type.equals(Boolean.class) || type.equals(boolean.class)) {
            ps.setBoolean(columnIndex, value != null && Boolean.parseBoolean(value.toString()));
        } else if(type.isEnum()) {
            ps.setString(columnIndex, value != null ? String.valueOf(value) : null);
        } else {
            throw new RuntimeException("O tipo %s não está no escopo dessa persistência, reajustar código!".formatted(type.getName()));
        }
    }
}
