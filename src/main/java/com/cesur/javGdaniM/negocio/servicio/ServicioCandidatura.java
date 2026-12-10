package com.cesur.javGdaniM.negocio.servicio;

import com.cesur.javGdaniM.data.entidad.Contacto;
import com.cesur.javGdaniM.data.entidad.Empresa;
import com.cesur.javGdaniM.data.entidad.Entrevista;
import com.cesur.javGdaniM.data.entidad.EstadoCandidatura;
import com.cesur.javGdaniM.data.entidad.Nota;
import com.cesur.javGdaniM.data.entidad.Oferta;
import com.cesur.javGdaniM.data.repositorio.ContactoJpaDAO;
import com.cesur.javGdaniM.data.repositorio.EmpresaJpaDAO;
import com.cesur.javGdaniM.data.repositorio.EntrevistaJpaDAO;
import com.cesur.javGdaniM.data.repositorio.JpaUtil;
import com.cesur.javGdaniM.data.repositorio.NotaJpaDAO;
import com.cesur.javGdaniM.data.repositorio.OfertaJpaDAO;
import com.cesur.javGdaniM.data.repositorio.RepositorioAplicacion;
import com.cesur.javGdaniM.data.repositorio.TransactionalDAO;
import com.cesur.javGdaniM.negocio.excepcion.FechaInvalidaException;
import com.cesur.javGdaniM.negocio.excepcion.IdNoEncontradoException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Servicio de negocio para la gestión de candidaturas (ofertas, empresas, entrevistas,
 * contactos y notas) respaldado por Hibernate/JPA mediante EntityManager.
 */
public class ServicioCandidatura {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final TransactionalDAO<Empresa> empresaDAO;
    private final TransactionalDAO<Oferta> ofertaDAO;
    private final TransactionalDAO<Entrevista> entrevistaDAO;
    private final TransactionalDAO<Contacto> contactoDAO;
    private final TransactionalDAO<Nota> notaDAO;

    public ServicioCandidatura() {
        this.empresaDAO = new EmpresaJpaDAO();
        this.ofertaDAO = new OfertaJpaDAO();
        this.entrevistaDAO = new EntrevistaJpaDAO();
        this.contactoDAO = new ContactoJpaDAO();
        this.notaDAO = new NotaJpaDAO();
    }

    public ServicioCandidatura(
            TransactionalDAO<Empresa> empresaDAO,
            TransactionalDAO<Oferta> ofertaDAO,
            TransactionalDAO<Entrevista> entrevistaDAO,
            TransactionalDAO<Contacto> contactoDAO,
            TransactionalDAO<Nota> notaDAO) {
        this.empresaDAO = empresaDAO;
        this.ofertaDAO = ofertaDAO;
        this.entrevistaDAO = entrevistaDAO;
        this.contactoDAO = contactoDAO;
        this.notaDAO = notaDAO;
    }



    public Oferta anadirCandidatura(String titulo, long empresaId, EstadoCandidatura estado, LocalDate fecha) {
        validarTitulo(titulo);
        LocalDate fechaEfectiva = fecha != null ? fecha : LocalDate.now();
        EstadoCandidatura estadoEfectivo = estado != null ? estado : EstadoCandidatura.PENDIENTE;

        Empresa empresa = empresaDAO.findById(empresaId)
                .orElseThrow(() -> new IdNoEncontradoException("No existe la empresa con ID " + empresaId));

        Oferta oferta = new Oferta();
        oferta.setTitulo(titulo.trim());
        oferta.setEmpresa(empresa);
        oferta.setEstadoCandidatura(estadoEfectivo);
        oferta.setFecha(fechaEfectiva);
        oferta.setEnlace("");
        oferta.setDescripcion("");
        oferta.setSalario(0.0);

        return ofertaDAO.save(oferta);
    }

    public Oferta anadirCandidatura(String titulo, long empresaId, EstadoCandidatura estado, String fechaStr) {
        return anadirCandidatura(titulo, empresaId, estado, parsearFecha(fechaStr));
    }

    /**
     * Crea una empresa y una oferta inicial en una sola transacción JPA.
     */
    public Oferta crearEmpresaYOferta(Empresa empresa, Oferta oferta) {
        if (empresa == null || empresa.getNombre() == null || empresa.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de la empresa es obligatorio.");
        }
        validarTitulo(oferta != null ? oferta.getTitulo() : null);

        if (empresa.getFechaRegistro() == null) {
            empresa.setFechaRegistro(LocalDate.now());
        }
        if (oferta.getFecha() == null) {
            oferta.setFecha(LocalDate.now());
        }
        if (oferta.getEstadoCandidatura() == null) {
            oferta.setEstadoCandidatura(EstadoCandidatura.PENDIENTE);
        }

        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            try {
                Empresa empresaGuardada = empresaDAO.save(em, empresa);
                oferta.setEmpresa(empresaGuardada);
                Oferta ofertaGuardada = ofertaDAO.save(em, oferta);
                tx.commit();
                return ofertaGuardada;
            } catch (Exception e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw new RuntimeException("Error al crear empresa y oferta; se ha realizado rollback.", e);
            }
        }
    }

    /**
     * Registra una entrevista y actualiza el estado de la oferta asociada en una misma transacción JPA.
     */
    public Entrevista registrarEntrevista(int ofertaId, LocalDate fecha, String tipo, String notas,
                                          String resultado, EstadoCandidatura nuevoEstadoOferta) {
        if (ofertaId <= 0) {
            throw new IdNoEncontradoException("El ID de oferta " + ofertaId + " no es válido.");
        }

        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            try {
                Oferta oferta = ofertaDAO.findById(em, (long) ofertaId)
                        .orElseThrow(() -> new IdNoEncontradoException("No existe la oferta con ID " + ofertaId));

                Entrevista entrevista = new Entrevista();
                entrevista.setOferta(oferta);
                entrevista.setFecha(fecha != null ? fecha : LocalDate.now());
                entrevista.setTipo(tipo);
                entrevista.setNotas(notas);
                entrevista.setResultado(resultado);

                Entrevista guardada = entrevistaDAO.save(em, entrevista);

                if (nuevoEstadoOferta != null) {
                    oferta.setEstadoCandidatura(nuevoEstadoOferta);
                    ofertaDAO.update(em, oferta);
                }

                tx.commit();
                return guardada;
            } catch (Exception e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                if (e instanceof RuntimeException re) {
                    throw re;
                }
                throw new RuntimeException("Error al registrar entrevista; se ha realizado rollback.", e);
            }
        }
    }

    public Oferta buscarPorId(int idBuscado) {
        return ofertaDAO.findById((long) idBuscado)
                .orElseThrow(() -> new IdNoEncontradoException("La candidatura con ID " + idBuscado + " no existe."));
    }

    public List<Oferta> obtenerTodas() {
        return ofertaDAO.findAll();
    }

    public List<Empresa> obtenerEmpresas() {
        return empresaDAO.findAll();
    }


    public Contacto crearContacto(Long empresaId, String nombre, String cargo, String email, String telefono) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del contacto es obligatorio.");
        }
        Empresa empresa = empresaDAO.findById(empresaId)
                .orElseThrow(() -> new IdNoEncontradoException("No existe la empresa con ID " + empresaId));

        Contacto contacto = new Contacto();
        contacto.setNombre(nombre.trim());
        contacto.setCargo(cargo != null ? cargo.trim() : "");
        contacto.setEmail(email != null ? email.trim() : "");
        contacto.setTelefono(telefono != null ? telefono.trim() : "");
        contacto.setEmpresa(empresa);

        return contactoDAO.save(contacto);
    }

    public List<Contacto> obtenerContactos() {
        return contactoDAO.findAll();
    }

    public List<Contacto> obtenerContactosPorEmpresa(Long empresaId) {
        if (contactoDAO instanceof ContactoJpaDAO dao) {
            return dao.findByEmpresaId(empresaId);
        }
        return contactoDAO.findAll().stream()
                .filter(c -> c.getEmpresa() != null && empresaId.equals(c.getEmpresa().getId()))
                .toList();
    }

    public void actualizarContacto(Contacto contacto) {
        if (contacto == null || contacto.getId() == null) {
            throw new IllegalArgumentException("El contacto y su ID son obligatorios para actualizar.");
        }
        contactoDAO.update(contacto);
    }

    public void eliminarContacto(Long contactoId) {
        contactoDAO.deleteById(contactoId);
    }



    public Nota crearNota(Long ofertaId, String contenido) {
        if (contenido == null || contenido.isBlank()) {
            throw new IllegalArgumentException("El contenido de la nota no puede estar vacío.");
        }
        Oferta oferta = ofertaDAO.findById(ofertaId)
                .orElseThrow(() -> new IdNoEncontradoException("No existe la oferta con ID " + ofertaId));

        Nota nota = new Nota();
        nota.setContenido(contenido.trim());
        nota.setFechaCreacion(LocalDateTime.now());
        nota.setOferta(oferta);

        return notaDAO.save(nota);
    }

    public List<Nota> obtenerNotas() {
        return notaDAO.findAll();
    }

    public List<Nota> obtenerNotasPorOferta(Long ofertaId) {
        if (notaDAO instanceof NotaJpaDAO dao) {
            return dao.findByOfertaId(ofertaId);
        }
        return notaDAO.findAll().stream()
                .filter(n -> n.getOferta() != null && ofertaId.equals(n.getOferta().getId()))
                .toList();
    }

    public void actualizarNota(Nota nota) {
        if (nota == null || nota.getId() == null) {
            throw new IllegalArgumentException("La nota y su ID son obligatorios para actualizar.");
        }
        notaDAO.update(nota);
    }

    public void eliminarNota(Long notaId) {
        notaDAO.deleteById(notaId);
    }



    /**
     * Devuelve filas [nombreEmpresa, cantidadOfertas].
     */
    public List<Object[]> obtenerOfertasPorEmpresa() {
        if (ofertaDAO instanceof OfertaJpaDAO dao) {
            return dao.contarOfertasPorEmpresa();
        }
        throw new IllegalStateException("El DAO de ofertas no soporta consultas HQL de estadísticas.");
    }

    /**
     * Devuelve filas [EstadoCandidatura, cantidadOfertas].
     */
    public List<Object[]> obtenerOfertasPorEstado() {
        if (ofertaDAO instanceof OfertaJpaDAO dao) {
            return dao.contarOfertasPorEstado();
        }
        throw new IllegalStateException("El DAO de ofertas no soporta consultas HQL de estadísticas.");
    }

    /**
     * Devuelve el porcentaje de éxito (ofertas ACEPTADO / total * 100).
     */
    public double obtenerPorcentajeExito() {
        if (ofertaDAO instanceof OfertaJpaDAO dao) {
            return dao.calcularPorcentajeExito();
        }
        throw new IllegalStateException("El DAO de ofertas no soporta consultas HQL de estadísticas.");
    }

    /**
     * Devuelve filas [anio, mes, cantidadOfertas] agrupadas por mes de postulación.
     */
    public List<Object[]> obtenerOfertasPorMesPostulacion() {
        if (ofertaDAO instanceof OfertaJpaDAO dao) {
            return dao.contarOfertasPorMesPostulacion();
        }
        throw new IllegalStateException("El DAO de ofertas no soporta consultas HQL de estadísticas.");
    }



    public int migrarDesdeCsv(String rutaCsv) {
        RepositorioAplicacion repoCsv = new RepositorioAplicacion(rutaCsv);
        List<Oferta> ofertasCsv = repoCsv.leerFichero(rutaCsv);
        List<Empresa> empresasExistentes = empresaDAO.findAll();

        int migradas = 0;
        for (Oferta ofertaCsv : ofertasCsv) {
            String nombreEmpresa = (ofertaCsv.getEmpresa() != null && ofertaCsv.getEmpresa().getNombre() != null
                    && !ofertaCsv.getEmpresa().getNombre().isBlank())
                    ? ofertaCsv.getEmpresa().getNombre().trim()
                    : "Empresa sin nombre";

            Empresa empresaDestino = empresasExistentes.stream()
                    .filter(e -> e.getNombre() != null && e.getNombre().equalsIgnoreCase(nombreEmpresa))
                    .findFirst()
                    .orElseGet(() -> {
                        Empresa nueva = new Empresa();
                        nueva.setNombre(nombreEmpresa);
                        nueva.setSector("");
                        nueva.setWeb("");
                        nueva.setFechaRegistro(ofertaCsv.getFecha() != null ? ofertaCsv.getFecha() : LocalDate.now());
                        Empresa guardada = empresaDAO.save(nueva);
                        empresasExistentes.add(guardada);
                        return guardada;
                    });

            Oferta nuevaOferta = new Oferta();
            nuevaOferta.setTitulo(ofertaCsv.getTitulo());
            nuevaOferta.setEmpresa(empresaDestino);
            nuevaOferta.setEstadoCandidatura(
                    ofertaCsv.getEstadoCandidatura() != null ? ofertaCsv.getEstadoCandidatura() : EstadoCandidatura.PENDIENTE
            );
            nuevaOferta.setFecha(ofertaCsv.getFecha() != null ? ofertaCsv.getFecha() : LocalDate.now());
            nuevaOferta.setEnlace(ofertaCsv.getEnlace() != null ? ofertaCsv.getEnlace() : "");
            nuevaOferta.setDescripcion(ofertaCsv.getDescripcion() != null ? ofertaCsv.getDescripcion() : "");
            nuevaOferta.setSalario(ofertaCsv.getSalario());

            Oferta guardadaOferta = ofertaDAO.save(nuevaOferta);
            migradas++;
        }
        return migradas;
    }

    private void validarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El título de la oferta no puede estar vacío.");
        }
    }

    private LocalDate parsearFecha(String fechaStr) {
        if (fechaStr == null || fechaStr.isBlank()) {
            throw new FechaInvalidaException("La fecha no puede estar vacía. Debe tener el formato dd/MM/yyyy.");
        }
        try {
            return LocalDate.parse(fechaStr.trim(), FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            throw new FechaInvalidaException(
                    "La fecha '" + fechaStr + "' no es válida. Debe tener el formato dd/MM/yyyy."
            );
        }
    }
}