package org.example.interfacesejerciciopractico;

import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.example.interfacesejerciciopractico.common.SceneNavigator;
import org.example.interfacesejerciciopractico.data.DatosEjemplo;
import org.example.interfacesejerciciopractico.data.VehiculoMemoryDAO;

/**
 * Clase principal de la aplicación JavaFX del Taller AutoPlus.
 * <p>
 * Crea el DAO en memoria con los datos de ejemplo, lo registra junto con el
 * {@link Stage} principal en el navegador de escenas, asigna el logo como
 * icono, fija un tamaño mínimo para que el contenido de las ventanas no se
 * corte y muestra la ventana principal.
 * </p>
 */
public class TallerApp extends Application {

    /**
     * Punto de entrada de JavaFX. Se ejecuta automáticamente al arrancar la
     * aplicación.
     *
     * @param stage escenario principal que proporciona JavaFX y sobre el que se
     *              mostrarán las distintas vistas
     */
    @Override
    public void start(Stage stage) {
        stage.getIcons().add(new Image(TallerApp.class.getResourceAsStream("logo.png")));
        VehiculoMemoryDAO vehiculoDAO = new VehiculoMemoryDAO();
        DatosEjemplo.cargar(vehiculoDAO);

        SceneNavigator.setStage(stage);
        SceneNavigator.setDAO(vehiculoDAO);
        SceneNavigator.navigateToInjection("main-view.fxml", "Taller AutoPlus");
        stage.setMinWidth(900);
        stage.setMinHeight(700);
        stage.show();
    }
}
