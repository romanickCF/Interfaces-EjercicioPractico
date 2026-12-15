package org.example.interfacesejerciciopractico.common;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.interfacesejerciciopractico.TallerApp;
import org.example.interfacesejerciciopractico.controllers.AltaController;
import org.example.interfacesejerciciopractico.controllers.FichaController;
import org.example.interfacesejerciciopractico.controllers.MainController;
import org.example.interfacesejerciciopractico.data.DAO;
import org.example.interfacesejerciciopractico.models.Vehiculo;

import java.io.IOException;

/**
 * Clase utilitaria para navegar entre las vistas FXML de la aplicación.
 * <p>
 * Mantiene una única referencia al {@link Stage} compartido y cambia la escena
 * mostrada en él cada vez que se solicita una nueva vista. Todos sus miembros
 * son estáticos, por lo que puede usarse desde cualquier punto sin necesidad de
 * crear una instancia.
 * </p>
 */
public class SceneNavigator {

    /** Escenario principal de la aplicación sobre el que se muestran las escenas. */
    private static Stage stage;

    /** DAO de vehículos compartido que se inyecta en los controladores. */
    private static DAO<Vehiculo> vehiculoDAO;

    /**
     * Registra el DAO de vehículos que se inyectará en los controladores.
     *
     * @param vehiculoDAO DAO de vehículos que usarán las vistas
     */
    public static void setDAO(DAO<Vehiculo> vehiculoDAO) {
        SceneNavigator.vehiculoDAO = vehiculoDAO;
    }

    /**
     * Registra el escenario que se utilizará en las siguientes navegaciones.
     *
     * @param stage el {@link Stage} principal de la aplicación
     */
    public static void setStage(Stage stage) {
        SceneNavigator.stage = stage;
    }

    /**
     * Carga la vista FXML indicada y la muestra en el escenario registrado,
     * creando su controlador mediante una factoría para poder inyectarle
     * dependencias en el constructor.
     *
     * @param fxml  nombre del fichero FXML a cargar (relativo a {@code views/})
     * @param title título de la ventana que se asignará al escenario
     * @throws RuntimeException si no se puede cargar el recurso FXML (envuelve
     *                          la {@link IOException})
     * @throws IllegalArgumentException si el fichero FXML no corresponde a
     *                                  ninguna vista soportada
     */
    public static void navigateToInjection(String fxml, String title) {
        FXMLLoader fxmlLoader = new FXMLLoader(TallerApp.class.getResource("views/" + fxml));

        fxmlLoader.setControllerFactory(type -> {
            switch (fxml) {
                case "main-view.fxml": return new MainController(vehiculoDAO);
                case "alta-view.fxml": return new AltaController(vehiculoDAO);
                case "ficha-view.fxml": return new FichaController(vehiculoDAO);
            }
            throw new IllegalArgumentException("Vista no soportada: " + fxml);
        });

        try {
            Scene scene = new Scene(fxmlLoader.load());
            stage.setTitle(title);
            stage.setScene(scene);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
