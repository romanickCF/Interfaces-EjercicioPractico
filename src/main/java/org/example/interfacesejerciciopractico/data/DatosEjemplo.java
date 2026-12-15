package org.example.interfacesejerciciopractico.data;

import org.example.interfacesejerciciopractico.models.Reparacion;
import org.example.interfacesejerciciopractico.models.TipoVehiculo;
import org.example.interfacesejerciciopractico.models.Vehiculo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Carga los datos de ejemplo con los que arranca la aplicación.
 * <p>
 * Como no hay persistencia, cada vez que se abre la aplicación se crean
 * 6 vehículos de los 3 tipos, algunos con reparaciones (Anexo A).
 * </p>
 */
public class DatosEjemplo {

    /**
     * Guarda los vehículos de ejemplo en el DAO indicado.
     *
     * @param dao DAO de vehículos donde se cargan los datos
     */
    public static void cargar(DAO<Vehiculo> dao) {
        Vehiculo v1 = crear("1234ABC", TipoVehiculo.TURISMO, LocalDate.of(2018, 6, 20), "Javier Ortega", "600555666");
        v1.addReparacion(new Reparacion(LocalDate.of(2025, 2, 14), "Cambio de frenos", new BigDecimal("180.50")));
        v1.addReparacion(new Reparacion(LocalDate.of(2025, 3, 2), "Revisión pre-ITV", new BigDecimal("65.00")));
        dao.save(v1);

        Vehiculo v2 = crear("5678BCD", TipoVehiculo.TURISMO, LocalDate.of(2020, 1, 15), "Lucía Martín Gómez", "611222333");
        v2.addReparacion(new Reparacion(LocalDate.of(2025, 5, 10), "Cambio de aceite y filtros", new BigDecimal("95.90")));
        dao.save(v2);

        Vehiculo v3 = crear("9012CDF", TipoVehiculo.FURGONETA, LocalDate.of(2017, 9, 3), "Transportes Ruiz", "955123456");
        v3.addReparacion(new Reparacion(LocalDate.of(2024, 11, 20), "Sustitución de embrague", new BigDecimal("720.00")));
        v3.addReparacion(new Reparacion(LocalDate.of(2025, 4, 8), "Cambio de neumáticos", new BigDecimal("340.00")));
        dao.save(v3);

        dao.save(crear("3456DFG", TipoVehiculo.FURGONETA, null, "Ana Belén Torres", null));

        Vehiculo v5 = crear("7890FGH", TipoVehiculo.MOTO, LocalDate.of(2022, 4, 12), "Carlos Pérez Díaz", "622444555");
        v5.addReparacion(new Reparacion(LocalDate.of(2025, 6, 1), "Cambio de cadena", new BigDecimal("75.30")));
        dao.save(v5);

        dao.save(crear("2468GHJ", TipoVehiculo.MOTO, LocalDate.of(2023, 7, 30), "Marta Sánchez León", "633777888"));
    }

    /**
     * Crea un vehículo sin reparaciones con los datos indicados.
     *
     * @param matricula          matrícula del vehículo
     * @param tipo               tipo de vehículo
     * @param fechaMatriculacion fecha de matriculación, o {@code null}
     * @param propietario        nombre y apellidos del propietario
     * @param telefono           teléfono solo con números, o {@code null}
     * @return el vehículo creado, todavía sin identificador
     */
    private static Vehiculo crear(String matricula, TipoVehiculo tipo, LocalDate fechaMatriculacion,
                                  String propietario, String telefono) {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setMatricula(matricula);
        vehiculo.setTipo(tipo);
        vehiculo.setFechaMatriculacion(fechaMatriculacion);
        vehiculo.setPropietario(propietario);
        vehiculo.setTelefono(telefono);
        return vehiculo;
    }
}
