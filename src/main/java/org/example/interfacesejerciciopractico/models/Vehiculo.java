package org.example.interfacesejerciciopractico.models;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Vehículo atendido por el taller (Anexo A).
 * <p>
 * Matrícula, tipo y propietario son obligatorios; la fecha de matriculación
 * y el teléfono son opcionales. Cada vehículo tiene cero o más reparaciones.
 * Los métodos de acceso se generan automáticamente mediante Lombok.
 * </p>
 */
@Data
public class Vehiculo {

    /** Identificador único asignado por el DAO al guardar el vehículo. */
    private Long id;

    /** Matrícula del vehículo, por ejemplo {@code 1234ABC}. */
    private String matricula;

    /** Tipo de vehículo: turismo, furgoneta o moto. */
    private TipoVehiculo tipo;

    /** Fecha de matriculación (opcional). */
    private LocalDate fechaMatriculacion;

    /** Nombre y apellidos del propietario. */
    private String propietario;

    /** Teléfono de contacto, solo con números (opcional). */
    private String telefono;

    /** Historial de reparaciones del vehículo. */
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Reparacion> reparaciones = new ArrayList<>();

    /**
     * Añade una reparación al historial del vehículo.
     *
     * @param reparacion reparación que se añade
     */
    public void addReparacion(Reparacion reparacion) {
        reparaciones.add(reparacion);
    }
}
