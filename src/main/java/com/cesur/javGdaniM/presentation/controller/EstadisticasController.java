package com.cesur.javGdaniM.presentation.controller;

import com.cesur.javGdaniM.data.repositorio.OfertaJpaDAO;
import javafx.beans.binding.Bindings;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.text.DateFormatSymbols;
import java.util.List;
import java.util.Locale;

public class EstadisticasController {

    public static class FilaResumen {
        private final SimpleStringProperty etiqueta;
        private final SimpleLongProperty cantidad;

        public FilaResumen(String etiqueta, long cantidad) {
            this.etiqueta = new SimpleStringProperty(etiqueta);
            this.cantidad = new SimpleLongProperty(cantidad);
        }

        public String getEtiqueta() {
            return etiqueta.get();
        }

        public SimpleStringProperty etiquetaProperty() {
            return etiqueta;
        }

        public long getCantidad() {
            return cantidad.get();
        }

        public SimpleLongProperty cantidadProperty() {
            return cantidad;
        }
    }

    private static final String METRICA_EMPRESA = "Ofertas por empresa";
    private static final String METRICA_ESTADO = "Ofertas por estado";
    private static final String METRICA_MES = "Ofertas por mes de postulación";

    @FXML private ComboBox<String> comboMetrica;
    @FXML private Button btnActualizar;
    @FXML private Label lblPorcentajeExito;

    @FXML private BarChart<String, Number> graficoEstadisticas;
    @FXML private CategoryAxis ejeCategoria;
    @FXML private NumberAxis ejeCantidad;

    @FXML private TableView<FilaResumen> tablaResumen;
    @FXML private TableColumn<FilaResumen, String> colEtiqueta;
    @FXML private TableColumn<FilaResumen, Long> colCantidad;

    private final OfertaJpaDAO ofertaJpaDAO = new OfertaJpaDAO();
    private final ObservableList<FilaResumen> resumenObs = FXCollections.observableArrayList();
    private final DoubleProperty porcentajeExitoProp = new SimpleDoubleProperty(0.0);

    @FXML
    public void initialize() {
        configurarTabla();
        configurarComboMetrica();
        configurarBindings();
        refrescarEstadisticas();
    }

    private void configurarTabla() {
        colEtiqueta.setCellValueFactory(cell -> cell.getValue().etiquetaProperty());
        colCantidad.setCellValueFactory(cell -> cell.getValue().cantidadProperty().asObject());
        tablaResumen.setItems(resumenObs);
    }

    private void configurarComboMetrica() {
        comboMetrica.setItems(FXCollections.observableArrayList(
                METRICA_EMPRESA,
                METRICA_ESTADO,
                METRICA_MES
        ));
        comboMetrica.setValue(METRICA_EMPRESA);
        comboMetrica.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                cargarMetricaSeleccionada(newVal);
            }
        });
    }

    private void configurarBindings() {
        lblPorcentajeExito.textProperty().bind(
                Bindings.format(Locale.US, "Éxito: %.1f%%", porcentajeExitoProp)
        );
    }

    @FXML
    public void refrescarEstadisticas() {
        try {
            porcentajeExitoProp.set(ofertaJpaDAO.calcularPorcentajeExito());
            String metrica = comboMetrica.getValue() != null ? comboMetrica.getValue() : METRICA_EMPRESA;
            cargarMetricaSeleccionada(metrica);
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar estadísticas: " + e.getMessage());
        }
    }

    private void cargarMetricaSeleccionada(String metrica) {
        ObservableList<FilaResumen> filas = FXCollections.observableArrayList();
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName(metrica);

        switch (metrica) {
            case METRICA_ESTADO -> {
                ejeCategoria.setLabel("Estado");
                List<Object[]> datos = ofertaJpaDAO.contarOfertasPorEstado();
                for (Object[] fila : datos) {
                    String estado = fila[0] != null ? fila[0].toString() : "SIN_ESTADO";
                    long total = fila[1] != null ? ((Number) fila[1]).longValue() : 0L;
                    filas.add(new FilaResumen(estado, total));
                    serie.getData().add(new XYChart.Data<>(estado, total));
                }
            }
            case METRICA_MES -> {
                ejeCategoria.setLabel("Mes de postulación");
                DateFormatSymbols dfs = DateFormatSymbols.getInstance(new Locale("es", "ES"));
                String[] nombresMes = dfs.getMonths();
                List<Object[]> datos = ofertaJpaDAO.contarOfertasPorMesPostulacion();
                if (datos != null) {
                    for (Object[] fila : datos) {
                        int anio = fila[0] != null ? ((Number) fila[0]).intValue() : 0;
                        int mes = fila[1] != null ? ((Number) fila[1]).intValue() : 0;
                        long total = fila[2] != null ? ((Number) fila[2]).longValue() : 0L;
                        String nombreMes = (mes >= 1 && mes <= 12 && nombresMes[mes - 1] != null && !nombresMes[mes - 1].isBlank())
                                ? nombresMes[mes - 1].substring(0, 1).toUpperCase() + nombresMes[mes - 1].substring(1)
                                : "Mes " + mes;
                        String etiqueta = nombreMes + " " + anio;
                        filas.add(new FilaResumen(etiqueta, total));
                        serie.getData().add(new XYChart.Data<>(etiqueta, total));
                    }
                }
            }
            default -> {
                ejeCategoria.setLabel("Empresa");
                List<Object[]> datos = ofertaJpaDAO.contarOfertasPorEmpresa();
                for (Object[] fila : datos) {
                    String empresa = fila[0] != null ? fila[0].toString() : "Sin empresa";
                    long total = fila[1] != null ? ((Number) fila[1]).longValue() : 0L;
                    filas.add(new FilaResumen(empresa, total));
                    serie.getData().add(new XYChart.Data<>(empresa, total));
                }
            }
        }

        resumenObs.setAll(filas);
        graficoEstadisticas.getData().setAll(serie);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle("Estadísticas");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}