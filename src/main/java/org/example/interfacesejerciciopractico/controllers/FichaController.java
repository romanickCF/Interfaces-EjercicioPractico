package org.example.interfacesejerciciopractico.controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import org.example.interfacesejerciciopractico.common.AppContext;
import org.example.interfacesejerciciopractico.common.Formatos;
import org.example.interfacesejerciciopractico.common.SceneNavigator;
import org.example.interfacesejerciciopractico.data.DAO;
import org.example.interfacesejerciciopractico.models.Reparacion;
import org.example.interfacesejerciciopractico.models.Vehiculo;

import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controlador de la ventana de ficha de vehículo (H6, H7 y H8).
 * <p>
 * Muestra todos los datos del vehículo seleccionado en la ventana principal y
 * su historial de reparaciones (fecha, motivo e importe), de la más reciente
 * a la más antigua. Permite registrar una reparación nueva, que aparece en el
 * historial al momento, y muestra el número de reparaciones y su coste total.
 * </p>
 */
public class FichaController implements Initializable {

    /** Texto que se muestra cuando un dato opcional no tiene valor. */
    private static final String SIN_DATO = "—";

    /** Etiqueta con la matrícula. */
    @FXML
    private Label lblMatricula;

    /** Etiqueta con el tipo. */
    @FXML
    private Label lblTipo;

    /** Etiqueta con la fecha de matriculación. */
    @FXML
    private Label lblFecha;

    /** Etiqueta con el propietario. */
    @FXML
    private Label lblPropietario;

    /** Etiqueta con el teléfono. */
    @FXML
    private Label lblTelefono;

    /** Tabla con el historial de reparaciones. */
    @FXML
    private TableView<Reparacion> tablaReparaciones;

    /** Columna con la fecha de la reparación. */
    @FXML
    private TableColumn<Reparacion, String> cFecha;

    /** Columna con el motivo de la reparación. */
    @FXML
    private TableColumn<Reparacion, String> cMotivo;

    /** Columna con el importe de la reparación. */
    @FXML
    private TableColumn<Reparacion, String> cImporte;

    /** Etiqueta con el número de reparaciones del vehículo. */
    @FXML
    private Label lblNumReparaciones;

    /** Etiqueta con el coste total de las reparaciones del vehículo. */
    @FXML
    private Label lblCosteTotal;

    /** Selector de la fecha de la nueva reparación. */
    @FXML
    private DatePicker dpFechaReparacion;

    /** Campo de texto con el motivo de la nueva reparación. */
    @FXML
    private TextField txtMotivo;

    /** Campo de texto con el importe de la nueva reparación. */
    @FXML
    private TextField txtImporte;

    /** Botón para añadir la nueva reparación. */
    @FXML
    private Button btnAnadir;

    /** Etiqueta donde se muestran los errores al registrar una reparación. */
    @FXML
    private Label lblErrorReparacion;

    /** DAO utilizado para obtener el vehículo. */
    private final DAO<Vehiculo> vehiculoDAO;

    /** Vehículo cuya ficha se está mostrando. */
    private Vehiculo vehiculo;

    /** Reparaciones del vehículo que se muestran en la tabla. */
    private final ObservableList<Reparacion> reparaciones = FXCollections.observableArrayList();

    /**
     * Crea el controlador inyectando el DAO de vehículos.
     *
     * @param vehiculoDAO DAO de vehículos que se usará para consultar el vehículo
     */
    public FichaController(DAO<Vehiculo> vehiculoDAO) {
        this.vehiculoDAO = vehiculoDAO;
    }

    /**
     * Se invoca automáticamente después de cargar el FXML.
     * <p>
     * Recupera del DAO el vehículo cuyo id se guardó en el {@link AppContext}
     * y muestra sus datos y su historial. Si el vehículo ya no existe, lo
     * indica en la ficha en lugar de fallar.
     * </p>
     *
     * @param location  ubicación usada para resolver rutas relativas, o
     *                  {@code null} si no se conoce
     * @param resources recursos usados para localizar la vista, o {@code null}
     *                  si no está localizada
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cFecha.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getFecha().format(Formatos.FECHA)));
        cMotivo.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getMotivo()));
        cImporte.setCellValueFactory(row -> new SimpleStringProperty(Formatos.EUROS.format(row.getValue().getImporte())));

        tablaReparaciones.setItems(new SortedList<>(reparaciones,
                Comparator.comparing(Reparacion::getFecha).reversed()));
        configurarFormularioReparacion();

        reparaciones.addListener((ListChangeListener<Reparacion>) change -> actualizarTotales());
        actualizarTotales();

        Long id = (Long) AppContext.getInstance().get("vehiculoId");
        vehiculo = id == null ? null : vehiculoDAO.findById(id).orElse(null);
        if (vehiculo == null) {
            lblMatricula.setText("Vehículo no encontrado");
            btnAnadir.setDisable(true);
            return;
        }

        lblMatricula.setText(vehiculo.getMatricula());
        lblTipo.setText(vehiculo.getTipo().toString());
        lblFecha.setText(vehiculo.getFechaMatriculacion() == null
                ? SIN_DATO : vehiculo.getFechaMatriculacion().format(Formatos.FECHA));
        lblPropietario.setText(vehiculo.getPropietario());
        lblTelefono.setText(vehiculo.getTelefono() == null ? SIN_DATO : vehiculo.getTelefono());

        reparaciones.setAll(vehiculo.getReparaciones());
    }

    /**
     * Recalcula el número de reparaciones y el coste total del vehículo a
     * partir de las reparaciones que se muestran en el historial.
     */
    private void actualizarTotales() {
        BigDecimal total = reparaciones.stream()
                .map(Reparacion::getImporte)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        lblNumReparaciones.setText("Reparaciones: " + reparaciones.size());
        lblCosteTotal.setText("Coste total: " + Formatos.EUROS.format(total));
    }

    /**
     * Prepara el formulario de nueva reparación con restricciones de entrada:
     * la fecha es hoy por defecto y no admite fechas futuras, el motivo tiene
     * como máximo 60 caracteres y el importe solo admite números con hasta dos
     * decimales (separados por coma o punto).
     */
    private void configurarFormularioReparacion() {
        dpFechaReparacion.setValue(LocalDate.now());
        dpFechaReparacion.setEditable(false);
        dpFechaReparacion.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate fecha, boolean empty) {
                super.updateItem(fecha, empty);
                setDisable(empty || fecha.isAfter(LocalDate.now()));
            }
        });

        txtMotivo.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= 60 ? change : null));

        txtImporte.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("\\d{0,6}([.,]\\d{0,2})?") ? change : null));
    }

    /**
     * Registra una reparación nueva para el vehículo de la ficha.
     * <p>
     * Si los datos son correctos, la añade al vehículo, la guarda mediante el
     * DAO, la muestra en el historial al momento y limpia el formulario. Si
     * hay errores, los muestra todos juntos y no guarda nada.
     * </p>
     *
     * @param actionEvent evento de acción generado al pulsar el botón añadir
     */
    @FXML
    public void anadirReparacion(ActionEvent actionEvent) {
        List<String> errores = validarReparacion();
        if (!errores.isEmpty()) {
            lblErrorReparacion.setText(String.join("\n", errores));
            return;
        }

        Reparacion reparacion = new Reparacion(
                dpFechaReparacion.getValue(),
                txtMotivo.getText().trim(),
                leerImporte());

        vehiculo.addReparacion(reparacion);
        vehiculoDAO.update(vehiculo);
        reparaciones.add(reparacion);

        lblErrorReparacion.setText("");
        txtMotivo.clear();
        txtImporte.clear();
        dpFechaReparacion.setValue(LocalDate.now());
    }

    /**
     * Comprueba que la fecha, el motivo y el importe de la nueva reparación
     * sean válidos.
     *
     * @return lista con los mensajes de error; vacía si los datos son correctos
     */
    private List<String> validarReparacion() {
        List<String> errores = new ArrayList<>();
        if (dpFechaReparacion.getValue() == null) {
            errores.add("La fecha es obligatoria.");
        }
        if (txtMotivo.getText().isBlank()) {
            errores.add("El motivo es obligatorio.");
        }
        BigDecimal importe = leerImporte();
        if (importe == null || importe.compareTo(BigDecimal.ZERO) <= 0) {
            errores.add("El importe es obligatorio y debe ser mayor que 0.");
        }
        return errores;
    }

    /**
     * Convierte el texto del importe en un {@link BigDecimal}, aceptando la
     * coma como separador decimal.
     *
     * @return el importe, o {@code null} si el campo está vacío o incompleto
     */
    private BigDecimal leerImporte() {
        String texto = txtImporte.getText().replace(',', '.');
        if (texto.isEmpty() || texto.equals(".")) {
            return null;
        }
        return new BigDecimal(texto);
    }

    /**
     * Vuelve a la ventana principal.
     *
     * @param actionEvent evento de acción generado al pulsar el botón volver
     */
    @FXML
    public void volver(ActionEvent actionEvent) {
        SceneNavigator.navigateToInjection("main-view.fxml", "Taller AutoPlus");
    }
}
