package org.example.interfacesejerciciopractico.controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import org.example.interfacesejerciciopractico.common.AppContext;
import org.example.interfacesejerciciopractico.common.Formatos;
import org.example.interfacesejerciciopractico.common.SceneNavigator;
import org.example.interfacesejerciciopractico.data.DAO;
import org.example.interfacesejerciciopractico.models.Reparacion;
import org.example.interfacesejerciciopractico.models.Vehiculo;

import java.net.URL;
import java.util.Comparator;
import java.util.ResourceBundle;

/**
 * Controlador de la ventana de ficha de vehículo (H6).
 * <p>
 * Muestra todos los datos del vehículo seleccionado en la ventana principal y
 * su historial de reparaciones (fecha, motivo e importe), de la más reciente
 * a la más antigua.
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

        Long id = (Long) AppContext.getInstance().get("vehiculoId");
        vehiculo = id == null ? null : vehiculoDAO.findById(id).orElse(null);
        if (vehiculo == null) {
            lblMatricula.setText("Vehículo no encontrado");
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
     * Vuelve a la ventana principal.
     *
     * @param actionEvent evento de acción generado al pulsar el botón volver
     */
    @FXML
    public void volver(ActionEvent actionEvent) {
        SceneNavigator.navigateToInjection("main-view.fxml", "Taller AutoPlus");
    }
}
