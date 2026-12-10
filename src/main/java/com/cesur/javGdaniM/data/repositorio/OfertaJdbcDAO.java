// HQL: búsqueda con filtros opcionales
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

        var query = em.createQuery(jpql.toString(), Oferta.class);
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