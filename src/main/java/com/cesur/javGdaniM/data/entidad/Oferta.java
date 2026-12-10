package com.cesur.javGdaniM.data.entidad;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "oferta")
public class Oferta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_candidatura", nullable = false)
    private EstadoCandidatura estadoCandidatura;

    @Column(name = "fecha")
    private LocalDate fecha;

    @Column
    private String enlace;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column
    private double salario;

    @OneToMany(mappedBy = "oferta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Entrevista> entrevistas = new ArrayList<>();

    @OneToMany(mappedBy = "oferta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Nota> notas = new ArrayList<>();

    public Oferta() {
    }

    public Oferta(Long id, String titulo, Empresa empresa, EstadoCandidatura estadoCandidatura,
                  LocalDate fecha, String enlace, String descripcion, double salario) {
        this.id = id;
        this.titulo = titulo;
        this.empresa = empresa;
        this.estadoCandidatura = estadoCandidatura;
        this.fecha = fecha;
        this.enlace = enlace;
        this.descripcion = descripcion;
        this.salario = salario;
    }

    // Métodos helper para mantener sincronizada la relación bidireccional
    public void addEntrevista(Entrevista entrevista) {
        entrevistas.add(entrevista);
        entrevista.setOferta(this);
    }

    public void removeEntrevista(Entrevista entrevista) {
        entrevistas.remove(entrevista);
        entrevista.setOferta(null);
    }

    public void addNota(Nota nota) {
        notas.add(nota);
        nota.setOferta(this);
    }

    public void removeNota(Nota nota) {
        notas.remove(nota);
        nota.setOferta(null);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
    }

    public EstadoCandidatura getEstadoCandidatura() {
        return estadoCandidatura;
    }

    public void setEstadoCandidatura(EstadoCandidatura estadoCandidatura) {
        this.estadoCandidatura = estadoCandidatura;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getEnlace() {
        return enlace;
    }

    public void setEnlace(String enlace) {
        this.enlace = enlace;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getSalario() {
        return salario;
    }

    public void setSalario(double salario) {
        this.salario = salario;
    }

    public List<Entrevista> getEntrevistas() {
        return entrevistas;
    }

    public void setEntrevistas(List<Entrevista> entrevistas) {
        this.entrevistas = entrevistas;
    }

    public List<Nota> getNotas() {
        return notas;
    }

    public void setNotas(List<Nota> notas) {
        this.notas = notas;
    }
}