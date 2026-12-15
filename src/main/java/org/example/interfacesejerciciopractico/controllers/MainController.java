package org.example.interfacesejerciciopractico.controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.example.interfacesejerciciopractico.common.AppContext;
import org.example.interfacesejerciciopractico.common.Formatos;
import org.example.interfacesejerciciopractico.common.SceneNavigator;
import org.example.interfacesejerciciopractico.data.DAO;
import org.example.interfacesejerciciopractico.models.Reparacion;
import org.example.interfacesejerciciopractico.models.TipoVehiculo;
import org.example.interfacesejerciciopractico.models.Vehiculo;

import java.math.BigDecimal;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controlador de la ventana principal.
 * <p>
 * Muestra en una tabla el listado de vehículos del taller con su matrícula,
 * tipo y propietario (H1), permite buscarlos por matrícula y filtrarlos por
 * tipo (H2) y dar de baja el vehículo seleccionado previa confirmación (H3).
 * Además muestra siempre un resumen con el número de vehículos de cada tipo y
 * el total facturado por el taller (H4). Desde ella se abre la ventana de alta
 * de vehículo (H5) y la ficha del vehículo seleccionado (H6).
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

    /** Campo de búsqueda por parte de la matrícula. */
    @FXML
    private TextField txtBuscar;

    /** Selector para filtrar por tipo de vehículo. */
    @FXML
    private ComboBox<String> comboTipo;

    /** Botón para abrir la ficha del vehículo seleccionado. */
    @FXML
    private Button btnFicha;

    /** Botón para dar de baja el vehículo seleccionado. */
    @FXML
    private Button btnEliminar;

    /** Etiqueta con el número de turismos. */
    @FXML
    private Label lblTurismos;

    /** Etiqueta con el número de furgonetas. */
    @FXML
    private Label lblFurgonetas;

    /** Etiqueta con el número de motos. */
    @FXML
    private Label lblMotos;

    /** Etiqueta con el total facturado por el taller. */
    @FXML
    private Label lblTotal;

    /** DAO utilizado para obtener los vehículos. */
    private final DAO<Vehiculo> vehiculoDAO;

    /** Lista observable con los vehículos que se muestran en la tabla. */
    private final ObservableList<Vehiculo> vehiculos = FXCollections.observableArrayList();

    /** Vista filtrada de {@link #vehiculos} que se muestra en la tabla. */
    private final FilteredList<Vehiculo> vehiculosFiltrados = new FilteredList<>(vehiculos);

    /** Opción del selector de tipo que muestra todos los vehículos. */
    private static final String TODOS = "Todos";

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
     * Configura las columnas de la tabla, carga en ella todos los vehículos
     * del DAO y prepara la búsqueda y el filtro por tipo para que la tabla se
     * actualice al momento mientras el usuario escribe o elige un tipo.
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
        table.setItems(vehiculosFiltrados);

        comboTipo.getItems().add(TODOS);
        for (TipoVehiculo tipo : TipoVehiculo.values()) {
            comboTipo.getItems().add(tipo.toString());
        }
        comboTipo.getSelectionModel().selectFirst();

        txtBuscar.textProperty().addListener((obs, oldText, newText) -> aplicarFiltro());
        comboTipo.valueProperty().addListener((obs, oldTipo, newTipo) -> aplicarFiltro());

        btnEliminar.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        btnFicha.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());

        table.setRowFactory(tabla -> {
            TableRow<Vehiculo> fila = new TableRow<>();
            fila.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !fila.isEmpty()) {
                    abrirFicha(fila.getItem());
                }
            });
            return fila;
        });

        vehiculos.addListener((ListChangeListener<Vehiculo>) change -> actualizarResumen());
        actualizarResumen();
    }

    /**
     * Recalcula el resumen del taller: número de vehículos de cada tipo y
     * total facturado (suma de los importes de todas las reparaciones).
     * <p>
     * Se calcula sobre todos los vehículos, no sobre los filtrados, para que
     * la búsqueda no altere la visión del negocio.
     * </p>
     */
    private void actualizarResumen() {
        lblTurismos.setText("Turismos: " + contarPorTipo(TipoVehiculo.TURISMO));
        lblFurgonetas.setText("Furgonetas: " + contarPorTipo(TipoVehiculo.FURGONETA));
        lblMotos.setText("Motos: " + contarPorTipo(TipoVehiculo.MOTO));

        BigDecimal total = vehiculos.stream()
                .flatMap(vehiculo -> vehiculo.getReparaciones().stream())
                .map(Reparacion::getImporte)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        lblTotal.setText("Total facturado: " + Formatos.EUROS.format(total));
    }

    /**
     * Cuenta cuántos vehículos hay del tipo indicado.
     *
     * @param tipo tipo de vehículo que se quiere contar
     * @return número de vehículos de ese tipo
     */
    private long contarPorTipo(TipoVehiculo tipo) {
        return vehiculos.stream()
                .filter(vehiculo -> vehiculo.getTipo() == tipo)
                .count();
    }

    /**
     * Aplica a la tabla la búsqueda por matrícula y el filtro por tipo.
     * <p>
     * La búsqueda no distingue mayúsculas ni minúsculas, ignora los espacios
     * de los extremos y encuentra cualquier matrícula que contenga el texto
     * escrito.
     * </p>
     */
    private void aplicarFiltro() {
        String texto = txtBuscar.getText().trim().toLowerCase();
        String tipo = comboTipo.getValue();

        vehiculosFiltrados.setPredicate(vehiculo -> {
            boolean coincideMatricula = vehiculo.getMatricula().toLowerCase().contains(texto);
            boolean coincideTipo = TODOS.equals(tipo) || vehiculo.getTipo().toString().equals(tipo);
            return coincideMatricula && coincideTipo;
        });
    }

    /**
     * Da de baja el vehículo seleccionado en la tabla.
     * <p>
     * Antes de borrar pide confirmación al usuario. El botón por defecto del
     * diálogo es «Cancelar», de modo que pulsar Intro no borra nada por error.
     * Si se confirma, el vehículo se elimina del DAO y de la tabla.
     * </p>
     *
     * @param actionEvent evento de acción generado al pulsar el botón eliminar
     */
    @FXML
    public void eliminar(ActionEvent actionEvent) {
        Vehiculo vehiculo = table.getSelectionModel().getSelectedItem();
        if (vehiculo == null) {
            return;
        }

        ButtonType btnSi = new ButtonType("Eliminar", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnNo = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "", btnSi, btnNo);
        alert.initOwner(table.getScene().getWindow());
        alert.setTitle("Baja de vehículo");
        alert.setHeaderText("¿Eliminar el vehículo " + vehiculo.getMatricula() + "?");
        alert.setContentText("Propietario: " + vehiculo.getPropietario()
                + "\nSe borrarán también sus " + vehiculo.getReparaciones().size()
                + " reparaciones. Esta acción no se puede deshacer.");
        ((Button) alert.getDialogPane().lookupButton(btnSi)).setDefaultButton(false);
        ((Button) alert.getDialogPane().lookupButton(btnNo)).setDefaultButton(true);

        Optional<ButtonType> respuesta = alert.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == btnSi) {
            vehiculoDAO.deleteById(vehiculo.getId());
            vehiculos.remove(vehiculo);
        }
    }

    /**
     * Abre la ventana de alta de vehículo.
     *
     * @param actionEvent evento de acción generado al pulsar el botón nuevo vehículo
     */
    @FXML
    public void nuevoVehiculo(ActionEvent actionEvent) {
        SceneNavigator.navigateToInjection("alta-view.fxml", "Taller AutoPlus - Alta de vehículo");
    }

    /**
     * Abre la ficha del vehículo seleccionado en la tabla.
     *
     * @param actionEvent evento de acción generado al pulsar el botón ver ficha
     */
    @FXML
    public void verFicha(ActionEvent actionEvent) {
        Vehiculo vehiculo = table.getSelectionModel().getSelectedItem();
        if (vehiculo != null) {
            abrirFicha(vehiculo);
        }
    }

    /**
     * Guarda el id del vehículo en el {@link AppContext} y navega a su ficha.
     *
     * @param vehiculo vehículo cuya ficha se quiere abrir
     */
    private void abrirFicha(Vehiculo vehiculo) {
        AppContext.getInstance().put("vehiculoId", vehiculo.getId());
        SceneNavigator.navigateToInjection("ficha-view.fxml", "Taller AutoPlus - Ficha de vehículo");
    }
}
