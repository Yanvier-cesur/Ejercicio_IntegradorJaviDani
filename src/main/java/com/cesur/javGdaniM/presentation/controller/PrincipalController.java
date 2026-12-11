package com.cesur.javGdaniM.presentation.controller;

import com.cesur.javGdaniM.data.entidad.Empresa;
import com.cesur.javGdaniM.data.entidad.EstadoCandidatura;
import com.cesur.javGdaniM.data.entidad.Nota;
import com.cesur.javGdaniM.data.entidad.Oferta;
import com.cesur.javGdaniM.data.repositorio.OfertaJpaDAO;
import com.cesur.javGdaniM.negocio.excepcion.FechaInvalidaException;
import com.cesur.javGdaniM.negocio.excepcion.IdNoEncontradoException;
import com.cesur.javGdaniM.negocio.servicio.ServicioCandidatura;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

public class PrincipalController {

    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private TabPane tabPanePrincipal;
    @FXML private Tab tabContactos;
    @FXML private Tab tabEstadisticas;
    @FXML private ContactoController vistaContactosController;
    @FXML private EstadisticasController vistaEstadisticasController;

    @FXML private Button btnMigrarCsv;
    @FXML private ComboBox<Empresa> comboFiltroEmpresa;
    @FXML private ComboBox<EstadoCandidatura> comboFiltroEstado;
    @FXML private TextField txtFiltroSalarioMin;
    @FXML private DatePicker dateFiltroDesde;
    @FXML private Button btnFiltrar;
    @FXML private Button btnLimpiarFiltros;

    @FXML private TableView<Oferta> tablaOfertas;
    @FXML private TableColumn<Oferta, Long> colId;
    @FXML private TableColumn<Oferta, String> colTitulo;
    @FXML private TableColumn<Oferta, String> colEmpresa;
    @FXML private TableColumn<Oferta, EstadoCandidatura> colEstado;
    @FXML private TableColumn<Oferta, LocalDate> colFecha;
    @FXML private TableColumn<Oferta, Double> colSalario;

    @FXML private TextField txtTitulo;
    @FXML private ComboBox<Empresa> comboEmpresa;
    @FXML private ComboBox<EstadoCandidatura> comboEstado;
    @FXML private DatePicker dateFecha;
    @FXML private TextField txtSalario;
    @FXML private TextField txtEnlace;
    @FXML private TextArea txtDescripcion;

    @FXML private TitledPane panelNotas;
    @FXML private ListView<Nota> listaNotas;
    @FXML private TextField txtNuevaNota;
    @FXML private Button btnAgregarNota;
    @FXML private Button btnEliminarNota;

    @FXML private Button btnGuardar;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;
    @FXML private Button btnEntrevistas;

    private final ServicioCandidatura servicio = new ServicioCandidatura();
    private final OfertaJpaDAO ofertaJpaDAO = new OfertaJpaDAO();
    private final ObservableList<Oferta> ofertasObs = FXCollections.observableArrayList();
    private final ObservableList<Nota> notasObs = FXCollections.observableArrayList();
    private final ObjectProperty<Oferta> ofertaSeleccionadaProp = new SimpleObjectProperty<>(null);

    @FXML
    public void initialize() {
        configurarTabla();
        configurarCombos();
        configurarNotas();
        configurarBindings();
        configurarSeleccionTabla();
        configurarNavegacionPestanas();
        refrescarEmpresas();
        refrescarOfertas(servicio.obtenerTodas());
    }

    private void configurarNavegacionPestanas() {
        if (tabPanePrincipal == null) {
            return;
        }
        tabPanePrincipal.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab == tabContactos && vistaContactosController != null) {
                vistaContactosController.refrescarEmpresas();
                vistaContactosController.refrescarContactos();
            } else if (newTab == tabEstadisticas && vistaEstadisticasController != null) {
                vistaEstadisticasController.refrescarEstadisticas();
            }
        });
    }

    private void configurarTabla() {
        colId.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getId()));
        colTitulo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTitulo()));
        colEmpresa.setCellValueFactory(cell -> {
            Empresa emp = cell.getValue().getEmpresa();
            return new SimpleStringProperty(emp != null ? emp.getNombre() : "");
        });
        colEstado.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getEstadoCandidatura()));
        colFecha.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getFecha()));
        colSalario.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getSalario()));
        tablaOfertas.setItems(ofertasObs);
    }

    private void configurarCombos() {
        ObservableList<EstadoCandidatura> estados = FXCollections.observableArrayList(EstadoCandidatura.values());
        comboEstado.setItems(estados);
        comboFiltroEstado.setItems(estados);

        configurarCeldaEmpresa(comboEmpresa);
        configurarCeldaEmpresa(comboFiltroEmpresa);
    }

    private void configurarCeldaEmpresa(ComboBox<Empresa> combo) {
        combo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Empresa item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNombre());
            }
        });
        combo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Empresa item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNombre());
            }
        });
    }

    private void configurarNotas() {
        listaNotas.setItems(notasObs);
        listaNotas.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Nota nota, boolean empty) {
                super.updateItem(nota, empty);
                if (empty || nota == null) {
                    setText(null);
                } else {
                    String fecha = nota.getFechaCreacion() != null
                            ? nota.getFechaCreacion().format(FORMATO_FECHA_HORA)
                            : "";
                    setText(fecha.isBlank() ? nota.getContenido() : "[" + fecha + "] " + nota.getContenido());
                }
            }
        });
        panelNotas.textProperty().bind(
                Bindings.concat("Notas de la oferta (", Bindings.size(notasObs), ")")
        );
    }

    private void configurarBindings() {
        ofertaSeleccionadaProp.bind(tablaOfertas.getSelectionModel().selectedItemProperty());
        BooleanBinding sinOfertaSeleccionada = ofertaSeleccionadaProp.isNull();

        btnActualizar.disableProperty().bind(sinOfertaSeleccionada);
        btnEliminar.disableProperty().bind(sinOfertaSeleccionada);
        btnEntrevistas.disableProperty().bind(sinOfertaSeleccionada);

        btnAgregarNota.disableProperty().bind(
                sinOfertaSeleccionada.or(txtNuevaNota.textProperty().isEmpty())
        );
        btnEliminarNota.disableProperty().bind(
                listaNotas.getSelectionModel().selectedItemProperty().isNull()
        );
    }

    private void configurarSeleccionTabla() {
        ofertaSeleccionadaProp.addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                cargarOfertaEnFormulario(newVal);
            } else {
                notasObs.clear();
            }
        });
    }

    private void cargarOfertaEnFormulario(Oferta oferta) {
        txtTitulo.setText(oferta.getTitulo());
        comboEstado.setValue(oferta.getEstadoCandidatura());
        dateFecha.setValue(oferta.getFecha());
        txtSalario.setText(oferta.getSalario() > 0 ? String.valueOf(oferta.getSalario()) : "");
        txtEnlace.setText(oferta.getEnlace());
        txtDescripcion.setText(oferta.getDescripcion());

        refrescarNotasOferta(oferta.getId());

        if (oferta.getEmpresa() != null && oferta.getEmpresa().getId() != null) {
            for (Empresa emp : comboEmpresa.getItems()) {
                if (Objects.equals(emp.getId(), oferta.getEmpresa().getId())) {
                    comboEmpresa.setValue(emp);
                    break;
                }
            }
        } else {
            comboEmpresa.setValue(null);
        }
    }

    private void refrescarNotasOferta(Long ofertaId) {
        if (ofertaId == null) {
            notasObs.clear();
            return;
        }
        notasObs.setAll(servicio.obtenerNotasPorOferta(ofertaId));
    }

    @FXML
    private void onAgregarNota() {
        Oferta seleccionada = ofertaSeleccionadaProp.get();
        if (seleccionada == null || seleccionada.getId() == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selecciona primero una oferta.");
            return;
        }
        String contenido = txtNuevaNota.getText() != null ? txtNuevaNota.getText().trim() : "";
        if (contenido.isBlank()) {
            mostrarAlerta(Alert.AlertType.WARNING, "La nota no puede estar vacía.");
            return;
        }
        try {
            servicio.crearNota(seleccionada.getId(), contenido);
            txtNuevaNota.clear();
            refrescarNotasOferta(seleccionada.getId());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar la nota: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminarNota() {
        Nota notaSel = listaNotas.getSelectionModel().getSelectedItem();
        Oferta seleccionada = ofertaSeleccionadaProp.get();
        if (notaSel == null || notaSel.getId() == null) {
            return;
        }
        try {
            servicio.eliminarNota(notaSel.getId());
            if (seleccionada != null) {
                refrescarNotasOferta(seleccionada.getId());
            }
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar la nota: " + e.getMessage());
        }
    }

    private double parsearSalario(String texto) {
        if (texto == null || texto.isBlank()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(texto.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El salario debe ser un número válido.");
        }
    }

    @FXML
    private void onGuardarOferta() {
        try {
            String titulo = txtTitulo.getText() != null ? txtTitulo.getText().trim() : "";
            Empresa empresa = comboEmpresa.getValue();
            if (empresa == null || empresa.getId() == null) {
                throw new IllegalArgumentException("Debes seleccionar una empresa.");
            }
            EstadoCandidatura estado = comboEstado.getValue();
            LocalDate fecha = dateFecha.getValue() != null ? dateFecha.getValue() : LocalDate.now();
            double salario = parsearSalario(txtSalario.getText());
            String enlace = txtEnlace.getText() != null ? txtEnlace.getText().trim() : "";
            String descripcion = txtDescripcion.getText() != null ? txtDescripcion.getText().trim() : "";

            Oferta creada = servicio.anadirCandidatura(titulo, empresa.getId(), estado, fecha);

            boolean tieneDetallesExtra = salario > 0.0 || !enlace.isBlank() || !descripcion.isBlank();
            if (tieneDetallesExtra) {
                creada.setSalario(salario);
                creada.setEnlace(enlace);
                creada.setDescripcion(descripcion);
                ofertaJpaDAO.update(creada);
            }

            String notaInicial = txtNuevaNota.getText() != null ? txtNuevaNota.getText().trim() : "";
            if (!notaInicial.isBlank() && creada.getId() != null) {
                servicio.crearNota(creada.getId(), notaInicial);
            }

            refrescarOfertas(servicio.obtenerTodas());
            onLimpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Oferta guardada correctamente.");
        } catch (FechaInvalidaException | IdNoEncontradoException | IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, e.getMessage());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar la oferta: " + e.getMessage());
        }
    }

    @FXML
    private void onActualizarOferta() {
        Oferta seleccionada = ofertaSeleccionadaProp.get();
        if (seleccionada == null || seleccionada.getId() == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selecciona primero una oferta de la tabla.");
            return;
        }
        try {
            String titulo = txtTitulo.getText() != null ? txtTitulo.getText().trim() : "";
            if (titulo.isBlank()) {
                throw new IllegalArgumentException("El título de la oferta es obligatorio.");
            }
            Empresa empresa = comboEmpresa.getValue();
            if (empresa == null) {
                throw new IllegalArgumentException("Debes seleccionar una empresa.");
            }
            EstadoCandidatura estado = comboEstado.getValue() != null
                    ? comboEstado.getValue()
                    : EstadoCandidatura.PENDIENTE;
            LocalDate fecha = dateFecha.getValue() != null ? dateFecha.getValue() : LocalDate.now();
            double salario = parsearSalario(txtSalario.getText());

            Oferta actualizada = new Oferta();
            actualizada.setId(seleccionada.getId());
            actualizada.setTitulo(titulo);
            actualizada.setEmpresa(empresa);
            actualizada.setEstadoCandidatura(estado);
            actualizada.setFecha(fecha);
            actualizada.setSalario(salario);
            actualizada.setEnlace(txtEnlace.getText() != null ? txtEnlace.getText().trim() : "");
            actualizada.setDescripcion(txtDescripcion.getText() != null ? txtDescripcion.getText().trim() : "");

            ofertaJpaDAO.update(actualizada);

            refrescarOfertas(servicio.obtenerTodas());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Oferta actualizada correctamente.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, e.getMessage());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al actualizar la oferta: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminarOferta() {
        Oferta seleccionada = ofertaSeleccionadaProp.get();
        if (seleccionada == null || seleccionada.getId() == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selecciona primero una oferta de la tabla.");
            return;
        }
        try {
            servicio.buscarPorId(Math.toIntExact(seleccionada.getId()));
            ofertaJpaDAO.deleteById(seleccionada.getId());
            refrescarOfertas(servicio.obtenerTodas());
            onLimpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Oferta eliminada correctamente.");
        } catch (IdNoEncontradoException | IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, e.getMessage());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar la oferta: " + e.getMessage());
        }
    }

    @FXML
    private void onFiltrar() {
        try {
            Long empresaId = comboFiltroEmpresa.getValue() != null ? comboFiltroEmpresa.getValue().getId() : null;
            EstadoCandidatura estado = comboFiltroEstado.getValue();
            LocalDate desdeFecha = dateFiltroDesde.getValue();

            Double salarioMin = null;
            String salTexto = txtFiltroSalarioMin.getText() != null ? txtFiltroSalarioMin.getText().trim() : "";
            if (!salTexto.isBlank()) {
                salarioMin = Double.parseDouble(salTexto.replace(",", "."));
            }

            List<Oferta> filtradas = ofertaJpaDAO.search(empresaId, estado, salarioMin, desdeFecha);
            refrescarOfertas(filtradas);
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "El filtro de salario mínimo debe ser numérico.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al filtrar ofertas: " + e.getMessage());
        }
    }

    @FXML
    private void onLimpiarFiltros() {
        comboFiltroEmpresa.setValue(null);
        comboFiltroEstado.setValue(null);
        txtFiltroSalarioMin.clear();
        dateFiltroDesde.setValue(null);
        refrescarOfertas(servicio.obtenerTodas());
    }

    @FXML
    private void onLimpiarFormulario() {
        tablaOfertas.getSelectionModel().clearSelection();
        txtTitulo.clear();
        comboEmpresa.setValue(null);
        comboEstado.setValue(null);
        dateFecha.setValue(null);
        txtSalario.clear();
        txtEnlace.clear();
        txtDescripcion.clear();
        txtNuevaNota.clear();
        notasObs.clear();
    }

    @FXML
    private void onMigrarCsv() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar CSV de candidaturas");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos CSV", "*.csv"));
        File archivo = fileChooser.showOpenDialog(btnMigrarCsv.getScene().getWindow());
        if (archivo == null) {
            return;
        }
        try {
            int migradas = servicio.migrarDesdeCsv(archivo.getAbsolutePath());
            refrescarEmpresas();
            refrescarOfertas(servicio.obtenerTodas());
            mostrarAlerta(Alert.AlertType.INFORMATION,
                    "Migración desde CSV completada. Ofertas importadas: " + migradas);
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error durante la migración CSV: " + e.getMessage());
        }
    }

    @FXML
    private void onAbrirEntrevistas() {
        Oferta seleccionada = ofertaSeleccionadaProp.get();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selecciona una oferta para gestionar sus entrevistas.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/entrevistas.fxml"));
            Parent root = loader.load();

            EntrevistaController controller = loader.getController();
            controller.setOferta(seleccionada);

            Stage stage = new Stage();
            stage.setTitle("Entrevistas — " + seleccionada.getTitulo());
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(btnEntrevistas.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.showAndWait();

            refrescarOfertas(servicio.obtenerTodas());
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo abrir la ventana de entrevistas: " + e.getMessage());
        }
    }

    private void refrescarEmpresas() {
        List<Empresa> empresas = servicio.obtenerEmpresas();
        comboEmpresa.setItems(FXCollections.observableArrayList(empresas));
        comboFiltroEmpresa.setItems(FXCollections.observableArrayList(empresas));
    }

    private void refrescarOfertas(List<Oferta> ofertas) {
        ofertasObs.setAll(ofertas);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle("Gestión de Candidaturas");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}