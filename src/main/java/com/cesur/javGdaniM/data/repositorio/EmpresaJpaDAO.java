package com.cesur.javGdaniM.data.repositorio;

import com.cesur.javGdaniM.data.entidad.Empresa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import java.util.Optional;

public class EmpresaJpaDAO implements TransactionalDAO<Empresa> {

    @Override
    public Optional<Empresa> findById(Long id) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return findById(em, id);
        }
    }

    @Override
    public Optional<Empresa> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(Empresa.class, id));
    }

    @Override
    public List<Empresa> findAll() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return findAll(em);
        }
    }

    @Override
    public List<Empresa> findAll(EntityManager em) {
        return em.createQuery("SELECT e FROM Empresa e ORDER BY e.nombre ASC", Empresa.class)
                .getResultList();
    }

    @Override
    public Empresa save(Empresa obj) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            Empresa guardada = save(em, obj);
            tx.commit();
            return guardada;
        }
    }

    @Override
    public Empresa save(EntityManager em, Empresa obj) {
        if (obj.getId() == null) {
            em.persist(obj);
            return obj;
        }
        return em.merge(obj);
    }

    @Override
    public void update(Empresa entity) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            update(em, entity);
            tx.commit();
        }
    }

    @Override
    public void update(EntityManager em, Empresa entity) {
        em.merge(entity);
    }

    @Override
    public void deleteById(Long id) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            deleteById(em, id);
            tx.commit();
        }
    }

    @Override
    public void deleteById(EntityManager em, Long id) {
        Empresa empresa = em.find(Empresa.class, id);
        if (empresa != null) {
            em.remove(empresa);
        }
    }

    public List<Empresa> buscarPorNombre(String texto) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                            "SELECT e FROM Empresa e WHERE LOWER(e.nombre) LIKE LOWER(:texto) ORDER BY e.nombre ASC",
                            Empresa.class
                    ).setParameter("texto", "%" + texto + "%")
                    .getResultList();
        }
    }
}