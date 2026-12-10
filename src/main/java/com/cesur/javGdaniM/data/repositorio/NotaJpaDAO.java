package com.cesur.javGdaniM.data.repositorio;

import com.cesur.javGdaniM.data.entidad.Nota;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import java.util.Optional;

public class NotaJpaDAO implements TransactionalDAO<Nota> {

    @Override
    public Optional<Nota> findById(Long id) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return findById(em, id);
        }
    }

    @Override
    public Optional<Nota> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(Nota.class, id));
    }

    @Override
    public List<Nota> findAll() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return findAll(em);
        }
    }

    @Override
    public List<Nota> findAll(EntityManager em) {
        return em.createQuery("SELECT n FROM Nota n ORDER BY n.fechaCreacion DESC", Nota.class)
                .getResultList();
    }

    @Override
    public Nota save(Nota obj) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            Nota guardada = save(em, obj);
            tx.commit();
            return guardada;
        }
    }

    @Override
    public Nota save(EntityManager em, Nota obj) {
        if (obj.getId() == null) {
            em.persist(obj);
            return obj;
        }
        return em.merge(obj);
    }

    @Override
    public void update(Nota entity) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            update(em, entity);
            tx.commit();
        }
    }

    @Override
    public void update(EntityManager em, Nota entity) {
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
        Nota nota = em.find(Nota.class, id);
        if (nota != null) {
            em.remove(nota);
        }
    }

    // HQL: listar notas de una oferta ordenadas por fecha de creación
    public List<Nota> findByOfertaId(Long ofertaId) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                            "SELECT n FROM Nota n WHERE n.oferta.id = :ofertaId ORDER BY n.fechaCreacion DESC",
                            Nota.class
                    ).setParameter("ofertaId", ofertaId)
                    .getResultList();
        }
    }
}