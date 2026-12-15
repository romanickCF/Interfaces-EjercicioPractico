package org.example.interfacesejerciciopractico;

import javafx.application.Application;
import javafx.stage.Stage;
import org.example.interfacesejerciciopractico.common.SceneNavigator;

/**
 * Clase principal de la aplicación JavaFX del Taller AutoPlus.
 * <p>
 * Registra el {@link Stage} principal en el navegador de escenas y muestra la
 * ventana principal.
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
        SceneNavigator.setStage(stage);
        SceneNavigator.navigateToInjection("main-view.fxml", "Taller AutoPlus");
        stage.show();
    }
}
