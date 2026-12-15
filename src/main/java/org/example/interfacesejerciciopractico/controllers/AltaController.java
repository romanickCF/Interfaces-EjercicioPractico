package org.example.interfacesejerciciopractico.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import org.example.interfacesejerciciopractico.common.SceneNavigator;
import org.example.interfacesejerciciopractico.data.DAO;
import org.example.interfacesejerciciopractico.models.TipoVehiculo;
import org.example.interfacesejerciciopractico.models.Vehiculo;

import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controlador de la ventana de alta de vehículo (H5).
 * <p>
 * Muestra un formulario con matrícula, tipo, fecha de matriculación,
 * propietario y teléfono. Matrícula, tipo y propietario son obligatorios y el
 * teléfono solo admite números. Si los datos son correctos, guarda el
 * vehículo y vuelve a la ventana principal.
 * </p>
 */
public class AltaController implements Initializable {

    /** Campo de texto con la matrícula. */
    @FXML
    private TextField txtMatricula;

    /** Selector del tipo de vehículo. */
    @FXML
    private ComboBox<TipoVehiculo> comboTipo;

    /** Selector de la fecha de matriculación. */
    @FXML
    private DatePicker dpFecha;

    /** Campo de texto con el nombre y apellidos del propietario. */
    @FXML
    private TextField txtPropietario;

    /** Campo de texto con el teléfono. */
    @FXML
    private TextField txtTelefono;

    /** Etiqueta donde se muestran los errores de validación. */
    @FXML
    private Label lblError;

    /** DAO utilizado para guardar los vehículos. */
    private final DAO<Vehiculo> vehiculoDAO;

    /**
     * Crea el controlador inyectando el DAO de vehículos.
     *
     * @param vehiculoDAO DAO de vehículos que se usará para guardar el alta
     */
    public AltaController(DAO<Vehiculo> vehiculoDAO) {
        this.vehiculoDAO = vehiculoDAO;
    }

    /**
     * Se invoca automáticamente después de cargar el FXML.
     * <p>
     * Rellena el selector de tipos y aplica las restricciones de entrada:
     * la matrícula se escribe en mayúsculas y sin espacios, el teléfono solo
     * admite hasta 9 dígitos y no se pueden elegir fechas futuras.
     * </p>
     *
     * @param location  ubicación usada para resolver rutas relativas, o
     *                  {@code null} si no se conoce
     * @param resources recursos usados para localizar la vista, o {@code null}
     *                  si no está localizada
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        comboTipo.getItems().setAll(TipoVehiculo.values());

        txtMatricula.setTextFormatter(new TextFormatter<String>(change -> {
            change.setText(change.getText().toUpperCase().replace(" ", ""));
            return change;
        }));

        txtTelefono.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("\\d{0,9}") ? change : null));

        dpFecha.setEditable(false);
        dpFecha.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate fecha, boolean empty) {
                super.updateItem(fecha, empty);
                setDisable(empty || fecha.isAfter(LocalDate.now()));
            }
        });
    }

    /**
     * Valida el formulario y, si es correcto, da de alta el vehículo y vuelve
     * a la ventana principal. Si hay errores, los muestra todos juntos y no
     * guarda nada.
     *
     * @param actionEvent evento de acción generado al pulsar el botón guardar
     */
    @FXML
    public void guardar(ActionEvent actionEvent) {
        List<String> errores = validar();
        if (!errores.isEmpty()) {
            lblError.setText(String.join("\n", errores));
            return;
        }

        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setMatricula(txtMatricula.getText().trim());
        vehiculo.setTipo(comboTipo.getValue());
        vehiculo.setFechaMatriculacion(dpFecha.getValue());
        vehiculo.setPropietario(txtPropietario.getText().trim());
        vehiculo.setTelefono(txtTelefono.getText().isEmpty() ? null : txtTelefono.getText());

        vehiculoDAO.save(vehiculo);
        SceneNavigator.navigateToInjection("main-view.fxml", "Taller AutoPlus");
    }

    /**
     * Comprueba los campos obligatorios y que la matrícula no esté repetida.
     *
     * @return lista con los mensajes de error; vacía si el formulario es correcto
     */
    private List<String> validar() {
        List<String> errores = new ArrayList<>();
        String matricula = txtMatricula.getText().trim();

        if (matricula.isEmpty()) {
            errores.add("La matrícula es obligatoria.");
        } else if (existeMatricula(matricula)) {
            errores.add("Ya existe un vehículo con la matrícula " + matricula + ".");
        }
        if (comboTipo.getValue() == null) {
            errores.add("El tipo es obligatorio.");
        }
        if (txtPropietario.getText().isBlank()) {
            errores.add("El propietario es obligatorio.");
        }
        return errores;
    }

    /**
     * Indica si ya hay un vehículo registrado con la matrícula indicada,
     * sin distinguir mayúsculas de minúsculas.
     *
     * @param matricula matrícula que se quiere comprobar
     * @return {@code true} si la matrícula ya existe; {@code false} en caso contrario
     */
    private boolean existeMatricula(String matricula) {
        return vehiculoDAO.findAll().stream()
                .anyMatch(vehiculo -> vehiculo.getMatricula().equalsIgnoreCase(matricula));
    }

    /**
     * Vuelve a la ventana principal sin guardar nada.
     *
     * @param actionEvent evento de acción generado al pulsar el botón cancelar
     */
    @FXML
    public void cancelar(ActionEvent actionEvent) {
        SceneNavigator.navigateToInjection("main-view.fxml", "Taller AutoPlus");
    }
}
