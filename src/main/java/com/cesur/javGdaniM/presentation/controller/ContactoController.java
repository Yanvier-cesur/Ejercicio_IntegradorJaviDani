package com.cesur.javGdaniM.presentation.controller;

import com.cesur.javGdaniM.data.entidad.Contacto;
import com.cesur.javGdaniM.data.entidad.Empresa;
import com.cesur.javGdaniM.data.repositorio.ContactoJpaDAO;
import com.cesur.javGdaniM.negocio.servicio.ServicioCandidatura;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;
import java.util.Objects;

public class ContactoController {

    @FXML private ComboBox<Empresa> comboFiltroEmpresa;
    @FXML private Button btnLimpiarFiltro;

    @FXML private TableView<Contacto> tablaContactos;
    @FXML private TableColumn<Contacto, Long> colId;
    @FXML private TableColumn<Contacto, String> colNombre;
    @FXML private TableColumn<Contacto, String> colEmpresa;
    @FXML private TableColumn<Contacto, String> colCargo;
    @FXML private TableColumn<Contacto, String> colEmail;
    @FXML private TableColumn<Contacto, String> colTelefono;

    @FXML private TextField txtNombre;
    @FXML private ComboBox<Empresa> comboEmpresa;
    @FXML private TextField txtCargo;
    @FXML private TextField txtEmail;
    @FXML private TextField txtTelefono;

    @FXML private Button btnGuardar;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;

    private final ServicioCandidatura servicio = new ServicioCandidatura();
    private final ContactoJpaDAO contactoJpaDAO = new ContactoJpaDAO();
    private final ObservableList<Contacto> contactosObs = FXCollections.observableArrayList();
    private final ObjectProperty<Contacto> contactoSeleccionadoProp = new SimpleObjectProperty<>(null);

    @FXML
    public void initialize() {
        configurarTabla();
        configurarCombos();
        configurarBindings();
        configurarSeleccion();
        refrescarEmpresas();
        refrescarContactos();
    }

    private void configurarTabla() {
        colId.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getId()));
        colNombre.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombre()));
        colEmpresa.setCellValueFactory(cell -> {
            Empresa emp = cell.getValue().getEmpresa();
            return new SimpleStringProperty(emp != null ? emp.getNombre() : "");
        });
        colCargo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCargo()));
        colEmail.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEmail()));
        colTelefono.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTelefono()));
        tablaContactos.setItems(contactosObs);
    }

    private void configurarCombos() {
        configurarCeldaEmpresa(comboEmpresa);
        configurarCeldaEmpresa(comboFiltroEmpresa);

        comboFiltroEmpresa.valueProperty().addListener((obs, oldEmp, newEmp) -> {
            if (newEmp == null || newEmp.getId() == null) {
                refrescarContactos();
            } else {
                contactosObs.setAll(contactoJpaDAO.findByEmpresaId(newEmp.getId()));
            }
        });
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

    private void configurarBindings() {
        contactoSeleccionadoProp.bind(tablaContactos.getSelectionModel().selectedItemProperty());
        BooleanBinding sinSeleccion = contactoSeleccionadoProp.isNull();

        btnActualizar.disableProperty().bind(sinSeleccion);
        btnEliminar.disableProperty().bind(sinSeleccion);
    }

    private void configurarSeleccion() {
        contactoSeleccionadoProp.addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                cargarContactoEnFormulario(newVal);
            }
        });
    }

    private void cargarContactoEnFormulario(Contacto contacto) {
        txtNombre.setText(contacto.getNombre());
        txtCargo.setText(contacto.getCargo());
        txtEmail.setText(contacto.getEmail());
        txtTelefono.setText(contacto.getTelefono());

        if (contacto.getEmpresa() != null && contacto.getEmpresa().getId() != null) {
            for (Empresa emp : comboEmpresa.getItems()) {
                if (Objects.equals(emp.getId(), contacto.getEmpresa().getId())) {
                    comboEmpresa.setValue(emp);
                    break;
                }
            }
        } else {
            comboEmpresa.setValue(null);
        }
    }

    private Contacto construirDesdeFormulario(Long idExistente) {
        String nombre = txtNombre.getText() != null ? txtNombre.getText().trim() : "";
        if (nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del contacto es obligatorio.");
        }
        Empresa empresa = comboEmpresa.getValue();
        if (empresa == null || empresa.getId() == null) {
            throw new IllegalArgumentException("Debes seleccionar una empresa.");
        }

        String email = txtEmail.getText() != null ? txtEmail.getText().trim() : "";
        if (!email.isBlank() && !email.contains("@")) {
            throw new IllegalArgumentException("El correo electrónico no tiene un formato válido.");
        }

        Contacto c = new Contacto();
        c.setId(idExistente);
        c.setNombre(nombre);
        c.setEmpresa(empresa);
        c.setCargo(txtCargo.getText() != null ? txtCargo.getText().trim() : "");
        c.setEmail(email);
        c.setTelefono(txtTelefono.getText() != null ? txtTelefono.getText().trim() : "");
        return c;
    }

    @FXML
    private void onGuardarContacto() {
        try {
            Contacto nuevo = construirDesdeFormulario(null);
            contactoJpaDAO.save(nuevo);
            refrescarContactos();
            onLimpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Contacto guardado correctamente.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, e.getMessage());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar el contacto: " + e.getMessage());
        }
    }

    @FXML
    private void onActualizarContacto() {
        Contacto seleccionado = contactoSeleccionadoProp.get();
        if (seleccionado == null || seleccionado.getId() == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selecciona primero un contacto.");
            return;
        }
        try {
            Contacto actualizado = construirDesdeFormulario(seleccionado.getId());
            contactoJpaDAO.update(actualizado);
            refrescarContactos();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Contacto actualizado correctamente.");
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, e.getMessage());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al actualizar el contacto: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminarContacto() {
        Contacto seleccionado = contactoSeleccionadoProp.get();
        if (seleccionado == null || seleccionado.getId() == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selecciona primero un contacto.");
            return;
        }
        try {
            contactoJpaDAO.deleteById(seleccionado.getId());
            refrescarContactos();
            onLimpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Contacto eliminado correctamente.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar el contacto: " + e.getMessage());
        }
    }

    @FXML
    private void onLimpiarFiltro() {
        comboFiltroEmpresa.setValue(null);
        refrescarContactos();
    }

    @FXML
    private void onLimpiarFormulario() {
        tablaContactos.getSelectionModel().clearSelection();
        txtNombre.clear();
        comboEmpresa.setValue(null);
        txtCargo.clear();
        txtEmail.clear();
        txtTelefono.clear();
    }

    public void refrescarEmpresas() {
        List<Empresa> empresas = servicio.obtenerEmpresas();
        comboEmpresa.setItems(FXCollections.observableArrayList(empresas));
        comboFiltroEmpresa.setItems(FXCollections.observableArrayList(empresas));
    }

    public void refrescarContactos() {
        Empresa filtro = comboFiltroEmpresa.getValue();
        if (filtro != null && filtro.getId() != null) {
            contactosObs.setAll(contactoJpaDAO.findByEmpresaId(filtro.getId()));
        } else {
            contactosObs.setAll(contactoJpaDAO.findAll());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle("Gestión de Contactos");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}