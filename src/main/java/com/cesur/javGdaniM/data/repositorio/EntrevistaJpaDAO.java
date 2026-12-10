package com.cesur.javGdaniM.data.repositorio;

import com.cesur.javGdaniM.data.entidad.Entrevista;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import java.util.Optional;

public class EntrevistaJpaDAO implements TransactionalDAO<Entrevista> {

    @Override
    public Optional<Entrevista> findById(Long id) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return findById(em, id);
        }
    }

    @Override
    public Optional<Entrevista> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(Entrevista.class, id));
    }

    @Override
    public List<Entrevista> findAll() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return findAll(em);
        }
    }

    @Override
    public List<Entrevista> findAll(EntityManager em) {
        return em.createQuery("SELECT i FROM Entrevista i JOIN FETCH i.oferta ORDER BY i.fecha DESC", Entrevista.class)
                .getResultList();
    }

    @Override
    public Entrevista save(Entrevista obj) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            Entrevista guardada = save(em, obj);
            tx.commit();
            return guardada;
        }
    }

    @Override
    public Entrevista save(EntityManager em, Entrevista obj) {
        if (obj.getId() == null) {
            em.persist(obj);
            return obj;
        }
        return em.merge(obj);
    }

    @Override
    public void update(Entrevista entity) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            update(em, entity);
            tx.commit();
        }
    }

    @Override
    public void update(EntityManager em, Entrevista entity) {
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
        Entrevista entrevista = em.find(Entrevista.class, id);
        if (entrevista != null) {
            em.remove(entrevista);
        }
    }
    public List<Entrevista> findByOfertaId(Long ofertaId) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                            "SELECT i FROM Entrevista i WHERE i.oferta.id = :ofertaId ORDER BY i.fecha ASC",
                            Entrevista.class
                    ).setParameter("ofertaId", ofertaId)
                    .getResultList();
        }
    }
}