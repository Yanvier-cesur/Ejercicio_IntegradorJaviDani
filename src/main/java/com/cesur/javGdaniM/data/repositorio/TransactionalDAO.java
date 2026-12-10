package com.cesur.javGdaniM.data.repositorio;

import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

public interface TransactionalDAO<T> {
    Optional<T> findById(Long id);
    Optional<T> findById(EntityManager em, Long id);
    List<T> findAll();
    List<T> findAll(EntityManager em);
    T save(T obj);
    T save(EntityManager em, T obj);
    void update(T entity);
    void update(EntityManager em, T entity);
    void deleteById(Long id);
    void deleteById(EntityManager em, Long id);
}