package com.cesur.javGdaniM.data.repositorio;

import com.cesur.javGdaniM.data.entidad.EstadoCandidatura;
import com.cesur.javGdaniM.data.entidad.Oferta;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class OfertaJpaDAO implements TransactionalDAO<Oferta> {

    @Override
    public Optional<Oferta> findById(Long id) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return findById(em, id);
        }
    }

    @Override
    public Optional<Oferta> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(Oferta.class, id));
    }

    @Override
    public List<Oferta> findAll() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return findAll(em);
        }
    }

    @Override
    public List<Oferta> findAll(EntityManager em) {
        return em.createQuery(
                "SELECT DISTINCT o FROM Oferta o JOIN FETCH o.empresa ORDER BY o.fecha DESC",
                Oferta.class
        ).getResultList();
    }

    @Override
    public Oferta save(Oferta obj) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            Oferta guardada = save(em, obj);
            tx.commit();
            return guardada;
        }
    }

    @Override
    public Oferta save(EntityManager em, Oferta obj) {
        if (obj.getId() == null) {
            em.persist(obj);
            return obj;
        }
        return em.merge(obj);
    }

    @Override
    public void update(Oferta entity) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            update(em, entity);
            tx.commit();
        }
    }

    @Override
    public void update(EntityManager em, Oferta entity) {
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
        Oferta oferta = em.find(Oferta.class, id);
        if (oferta != null) {
            em.remove(oferta);
        }
    }

    public List<Object[]> contarOfertasPorEmpresa() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                    "SELECT e.nombre, COUNT(o.id) FROM Empresa e LEFT JOIN e.ofertas o GROUP BY e.id, e.nombre ORDER BY COUNT(o.id) DESC",
                    Object[].class
            ).getResultList();
        }
    }

    public List<Object[]> contarOfertasPorEstado() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                    "SELECT o.estadoCandidatura, COUNT(o.id) FROM Oferta o GROUP BY o.estadoCandidatura",
                    Object[].class
            ).getResultList();
        }
    }

    public double calcularPorcentajeExito() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            Long total = em.createQuery("SELECT COUNT(o.id) FROM Oferta o", Long.class)
                    .getSingleResult();
            if (total == null || total == 0) {
                return 0.0;
            }
            Long aceptadas = em.createQuery(
                            "SELECT COUNT(o.id) FROM Oferta o WHERE o.estadoCandidatura = :estado",
                            Long.class
                    ).setParameter("estado", EstadoCandidatura.ACEPTADO)
                    .getSingleResult();

            return (aceptadas * 100.0) / total;
        }
    }

    public List<Object[]> contarOfertasPorMesPostulacion() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                    "SELECT YEAR(o.fecha), MONTH(o.fecha), COUNT(o.id) " +
                            "FROM Oferta o " +
                            "WHERE o.fecha IS NOT NULL " +
                            "GROUP BY YEAR(o.fecha), MONTH(o.fecha) " +
                            "ORDER BY YEAR(o.fecha) DESC, MONTH(o.fecha) DESC",
                    Object[].class
            ).getResultList();
        }
    }

    public List<Oferta> search(Long empresaId, EstadoCandidatura estado, Double salarioMin, LocalDate desdeFecha) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            StringBuilder jpql = new StringBuilder(
                    "SELECT DISTINCT o FROM Oferta o JOIN FETCH o.empresa WHERE 1=1"
            );

            if (empresaId != null) {
                jpql.append(" AND o.empresa.id = :empresaId");
            }
            if (estado != null) {
                jpql.append(" AND o.estadoCandidatura = :estado");
            }
            if (salarioMin != null) {
                jpql.append(" AND o.salario >= :salarioMin");
            }
            if (desdeFecha != null) {
                jpql.append(" AND o.fecha >= :desdeFecha");
            }

            jpql.append(" ORDER BY o.fecha DESC");

            TypedQuery<Oferta> query = em.createQuery(jpql.toString(), Oferta.class);

            if (empresaId != null) {
                query.setParameter("empresaId", empresaId);
            }
            if (estado != null) {
                query.setParameter("estado", estado);
            }
            if (salarioMin != null) {
                query.setParameter("salarioMin", salarioMin);
            }
            if (desdeFecha != null) {
                query.setParameter("desdeFecha", desdeFecha);
            }

            return query.getResultList();
        }
    }
}