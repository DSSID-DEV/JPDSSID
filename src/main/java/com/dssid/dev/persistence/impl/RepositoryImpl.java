package com.dssid.dev.persistence.impl;

import com.dssid.dev.persistence.config.annotation.JPColumn;
import com.dssid.dev.persistence.resolver.JPRepository;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.dssid.dev.persistence.resolver.ResolverEntity.*;


public class RepositoryImpl<T, ID> implements JPRepository<T, ID> {

    private final Class<T> entityClass;
    private final Class<ID> identity;

    public RepositoryImpl(Class<T> entityClass, Class<ID> identity) {
        this.entityClass = entityClass;
        this.identity = identity;
    }

    @Override
    public T insert(T entity) {

        try (var insert = createPeparetmentInsert(entityClass, entityClass.cast(entity))) {
            insert.executeUpdate();
            return entity;
        } catch (SQLException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<T> findAll() {
        try(var select = createPreparetmentSelect(entityClass, identity.cast(null))) {
            var rs = select.executeQuery();
            ResultSetMetaData metaData = rs.getMetaData();
            int qtdColumns = metaData.getColumnCount();
            List<T> list = new ArrayList<>();
            while(rs.next()) {
                T object = entityClass.getDeclaredConstructor().newInstance();
                getObject(object, metaData, rs, qtdColumns);
                list.add(object);
            }
            return list;
        }catch (SQLException | InvocationTargetException | InstantiationException | IllegalAccessException |
                NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

    private void getObject(T object, ResultSetMetaData metaData, ResultSet rs, int qtdColumns) throws SQLException {
        Map<String, String> attribute = new HashMap<>();
        for(int i = 1; i <= qtdColumns; i++) {
            var columnName = metaData.getColumnName(i);
            getNameAttribute(entityClass, columnName, attribute);
            Object value = rs.getObject(i);

            try {
                Field field = entityClass.getDeclaredField(attribute.get(columnName));
                if(field != null) {
                    field.setAccessible(true);
                    field.set(object, convertValue(value, field.getType()));
                }
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException(e);
            }

        }
    }

    private Object convertValue(Object value, Class<?> type) {
        if (type.equals(Long.class) || type.equals(long.class)) {
            return ((Number) value).longValue();
        } else if (type.equals(BigDecimal.class)) {
            return new BigDecimal(value.toString());
        } else if (type.equals(Double.class) || type.equals(double.class)) {
            return ((Number) value).doubleValue();
        } else if (type.equals(Float.class) || type.equals(float.class)) {
            return ((Number) value).floatValue();
        } else if (type.equals(Integer.class) || type.equals(int.class)) {
            return ((Number) value).intValue();
        } else if(type.equals(LocalDate.class)) {
            return LocalDate.parse(value.toString());
        } else if(type.equals(LocalDateTime.class)) {
            return LocalDateTime.parse(value.toString());
        } else if(type.equals(LocalTime.class)) {
            return LocalTime.parse(value.toString());
        } else if(type.equals(String.class) || type.equals(Character.class) || type.equals(char.class)) {
            return String.valueOf(value);
        } else if(type.equals(Boolean.class) || type.equals(boolean.class)) {
            return Boolean.parseBoolean(value.toString());
        } else if(type.isEnum()) {
            return Enum.valueOf((Class<Enum>) type, value.toString());
        } else {
            throw new RuntimeException("O tipo %s não está no escopo dessa persistência, reajustar código!".formatted(type.getName()));
        }
    }

    private void getNameAttribute(Class<T> entityClass, String columnName, Map<String, String> attribute) {
        for(var field: entityClass.getDeclaredFields()) {
            if (field.isAnnotationPresent(JPColumn.class) &&
                    field.getDeclaredAnnotation(JPColumn.class).name().equals(columnName)) {
                attribute.put(columnName, field.getName());
                return;
            } else if (field.getName().toLowerCase()
                    .equalsIgnoreCase(columnName.replaceAll("_", ""))) {
                attribute.put(columnName, field.getName());
                return;
            }
        }
    }



    @Override
    public Integer totalItensCardapio() {
        return 0;
    }

    @Override
    public T findById(ID id) {
        return null;
    }

    @Override
    public T update(T entity, ID id) {
        return null;
    }

    @Override
    public void delete(ID id) {

    }
}
