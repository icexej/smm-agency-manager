package com.smmagency.repository;

import java.util.List;
import java.util.Optional;

/** Generic CRUD contract shared by all repositories. */
public interface CrudRepository<T, ID> {

    List<T> findAll();

    Optional<T> findById(ID id);

    /** Inserts a new entity (id == null) or updates an existing one. */
    T save(T entity);

    void deleteById(ID id);

    boolean existsById(ID id);

    long count();
}
