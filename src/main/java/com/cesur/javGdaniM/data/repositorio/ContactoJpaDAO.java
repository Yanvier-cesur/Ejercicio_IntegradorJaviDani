package com.cesur.javGdaniM.data.repositorio;

import com.cesur.javGdaniM.data.entidad.Contacto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import java.util.Optional;

public class ContactoJpaDAO implements TransactionalDAO<Contacto> {

    @Override
    public Optional<Contacto> findById(Long id) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return findById(em, id);
        }
    }

    @Override
    public Optional<Contacto> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(Contacto.class, id));
    }

    @Override
    public List<Contacto> findAll() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return findAll(em);
        }
    }

    @Override
    public List<Contacto> findAll(EntityManager em) {
        return em.createQuery("SELECT c FROM Contacto c JOIN FETCH c.empresa ORDER BY c.nombre ASC", Contacto.class)
                .getResultList();
    }

    @Override
    public Contacto save(Contacto obj) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            Contacto guardado = save(em, obj);
            tx.commit();
            return guardado;
        }
    }

    @Override
    public Contacto save(EntityManager em, Contacto obj) {
        if (obj.getId() == null) {
            em.persist(obj);
            return obj;
        }
        return em.merge(obj);
    }

    @Override
    public void update(Contacto entity) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            update(em, entity);
            tx.commit();
        }
    }

    @Override
    public void update(EntityManager em, Contacto entity) {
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
        Contacto contacto = em.find(Contacto.class, id);
        if (contacto != null) {
            em.remove(contacto);
        }
    }

    public List<Contacto> findByEmpresaId(Long empresaId) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                            "SELECT c FROM Contacto c WHERE c.empresa.id = :empresaId ORDER BY c.nombre ASC",
                            Contacto.class
                    ).setParameter("empresaId", empresaId)
                    .getResultList();
        }
    }
}