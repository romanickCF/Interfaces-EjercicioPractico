package org.example.interfacesejerciciopractico.controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import org.example.interfacesejerciciopractico.data.DAO;
import org.example.interfacesejerciciopractico.models.Vehiculo;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador de la ventana principal.
 * <p>
 * Muestra en una tabla el listado de vehículos del taller con su matrícula,
 * tipo y propietario (H1).
 * </p>
 */
public class MainController implements Initializable {

    /** Tabla con el listado de vehículos. */
    @FXML
    private TableView<Vehiculo> table;

    /** Columna que muestra la matrícula del vehículo. */
    @FXML
    private TableColumn<Vehiculo, String> cMatricula;

    /** Columna que muestra el tipo del vehículo. */
    @FXML
    private TableColumn<Vehiculo, String> cTipo;

    /** Columna que muestra el propietario del vehículo. */
    @FXML
    private TableColumn<Vehiculo, String> cPropietario;

    /** DAO utilizado para obtener los vehículos. */
    private final DAO<Vehiculo> vehiculoDAO;

    /** Lista observable con los vehículos que se muestran en la tabla. */
    private final ObservableList<Vehiculo> vehiculos = FXCollections.observableArrayList();

    /**
     * Crea el controlador inyectando el DAO de vehículos.
     *
     * @param vehiculoDAO DAO de vehículos que se usará para consultar los datos
     */
    public MainController(DAO<Vehiculo> vehiculoDAO) {
        this.vehiculoDAO = vehiculoDAO;
    }

    /**
     * Se invoca automáticamente después de cargar el FXML.
     * <p>
     * Configura las columnas de la tabla y carga en ella todos los vehículos
     * del DAO.
     * </p>
     *
     * @param location  ubicación usada para resolver rutas relativas, o
     *                  {@code null} si no se conoce
     * @param resources recursos usados para localizar la vista, o {@code null}
     *                  si no está localizada
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cMatricula.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getMatricula()));
        cTipo.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getTipo().toString()));
        cPropietario.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getPropietario()));

        vehiculos.setAll(vehiculoDAO.findAll());
        table.setItems(vehiculos);
    }
}
