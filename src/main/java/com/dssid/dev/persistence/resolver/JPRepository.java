package com.dssid.dev.persistence.resolver;

import java.util.List;

public interface JPRepository<T, ID> {

    T insert(T entity);

    List<T> findAll();

    Integer totalItensCardapio();

    T findById(ID id);

    boolean existsById(ID id);

    T update(T entity, ID id);

    void deleteById(ID id);
}
