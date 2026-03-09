package com.dssid.dev.persistence.impl;

import com.dssid.dev.persistence.config.annotation.Id;
import com.dssid.dev.persistence.config.annotation.JPColumn;
import com.dssid.dev.persistence.resolver.JPRepository;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.sql.*;
import java.util.*;

import static com.dssid.dev.persistence.resolver.ResolverEntity.*;
import static com.dssid.dev.persistence.utils.Utils.convertValue;


public class RepositoryImpl<T, ID> implements JPRepository<T, ID> {

    private final Class<T> entityClass;
    private final Class<ID> identity;

    public RepositoryImpl(Class<T> entityClass, Class<ID> identity) {
        this.entityClass = entityClass;
        this.identity = identity;
    }

    @Override
    public T insert(T entity) {
        Object idGenerated = null;
        try (var insert = createPeparetmentInsert(entityClass, entityClass.cast(entity))) {
            var affectedRows  =  insert.executeUpdate();
            if(affectedRows == 0) {
                throw new RuntimeException("Falha ao inserir novo registro de %s".formatted(entityClass.getSimpleName()));
            }
            var rs = insert.getGeneratedKeys();
            if(rs.next()) {
                idGenerated = rs.getObject(1);
            }
        } catch (SQLException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        return getObjectSaved(entity, idGenerated);
    }


    @Override
    public T update(T entity, ID id) {
        Object idGenerated = null;
        try (var update = createPeparetmentUpdate(entityClass, entityClass.cast(entity), id)) {
           update.executeUpdate();

            return getObjectSaved(entity, id);
        } catch (SQLException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteById(ID id) {
        executeDelete(entityClass, id);
    }

    @Override
    public List<T> findAll() {
        try(var select = createPreparetmentSelect(entityClass, null)) {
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

    @Override
    public Integer totalItensCardapio() {
        var list = findAll();
        return list.size();
    }

    @Override
    public T findById(ID id) {
        try(var select = createPreparetmentSelect(entityClass, id)) {
            var rs = select.executeQuery();
            ResultSetMetaData metaData = rs.getMetaData();
            int qtdColumns = metaData.getColumnCount();
            T object = entityClass.getDeclaredConstructor().newInstance();
            while(rs.next()) {
                getObject(object, metaData, rs, qtdColumns);
            }
            return object;
        }catch (SQLException | InvocationTargetException | InstantiationException | IllegalAccessException |
                NoSuchMethodException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public boolean existsById(ID id) {
        var object =  findById(id);
        return object != null;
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

    private T getObjectSaved(T entity, Object idGenerated) {

        Field field = Arrays.stream(entity.getClass().getDeclaredFields())
                .filter(f -> f.isAnnotationPresent(Id.class))
                .findFirst().orElse(null);
        if(field != null){
            try {
                field.setAccessible(true);
                field.set(entity, convertValue(idGenerated, field.getType()));
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return entity;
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

}
