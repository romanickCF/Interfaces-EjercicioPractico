package org.example.interfacesejerciciopractico.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Reparación realizada a un vehículo (Anexo A).
 * <p>
 * Todos sus datos son obligatorios. Los métodos de acceso se generan
 * automáticamente mediante Lombok.
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reparacion {

    /** Fecha en la que se realizó la reparación. */
    private LocalDate fecha;

    /** Texto breve que describe la reparación, por ejemplo «Cambio de frenos». */
    private String motivo;

    /** Importe positivo de la reparación, en euros. */
    private BigDecimal importe;
}
