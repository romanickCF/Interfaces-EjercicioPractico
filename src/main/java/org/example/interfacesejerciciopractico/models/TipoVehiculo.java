package org.example.interfacesejerciciopractico.models;

/**
 * Tipos de vehículo que atiende el taller (Anexo A).
 * <p>
 * Se usa un enumerado en lugar de un texto libre para que solo puedan
 * elegirse los tres tipos permitidos.
 * </p>
 */
public enum TipoVehiculo {

    /** Coche de turismo. */
    TURISMO("Turismo"),

    /** Furgoneta. */
    FURGONETA("Furgoneta"),

    /** Motocicleta. */
    MOTO("Moto");

    /** Nombre del tipo tal y como se muestra en la interfaz. */
    private final String nombre;

    /**
     * Crea un tipo de vehículo con su nombre visible.
     *
     * @param nombre texto que se mostrará en tablas y desplegables
     */
    TipoVehiculo(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Devuelve el nombre visible del tipo, de modo que los controles de
     * JavaFX (ComboBox, tablas) lo muestran sin conversión adicional.
     *
     * @return el nombre del tipo, por ejemplo {@code "Turismo"}
     */
    @Override
    public String toString() {
        return nombre;
    }
}
