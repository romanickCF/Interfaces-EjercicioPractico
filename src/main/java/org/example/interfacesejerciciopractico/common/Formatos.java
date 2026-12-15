package org.example.interfacesejerciciopractico.common;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formatos de presentación comunes a todas las ventanas.
 * <p>
 * Centraliza cómo se muestran fechas e importes para que sean iguales en
 * toda la aplicación.
 * </p>
 */
public class Formatos {

    /** Formato de moneda en euros con el estilo español (1.234,50 €). */
    public static final NumberFormat EUROS = NumberFormat.getCurrencyInstance(Locale.of("es", "ES"));

    /** Formato de fecha día/mes/año (14/02/2025). */
    public static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Constructor privado: clase de utilidad que no se instancia. */
    private Formatos() {
    }
}
