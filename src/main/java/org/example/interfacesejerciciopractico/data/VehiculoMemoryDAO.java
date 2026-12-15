package org.example.interfacesejerciciopractico.data;

import org.example.interfacesejerciciopractico.models.Vehiculo;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación del {@link DAO} de vehículos que guarda los datos en memoria.
 * <p>
 * Sustituye a la base de datos: los vehículos se almacenan en una lista y se
 * pierden al cerrar la aplicación. Asigna identificadores autoincrementales
 * al guardar, igual que haría una columna {@code AUTO_INCREMENT}.
 * </p>
 */
public class VehiculoMemoryDAO implements DAO<Vehiculo> {

    /** Lista en memoria con todos los vehículos del taller. */
    private final List<Vehiculo> vehiculos = new ArrayList<>();

    /** Siguiente identificador que se asignará al guardar un vehículo. */
    private Long siguienteId = 1L;

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Vehiculo> findById(Long id) {
        return vehiculos.stream()
                .filter(v -> v.getId().equals(id))
                .findFirst();
    }

    /**
     * Devuelve una copia de la lista de vehículos, para que quien la reciba
     * no pueda modificar los datos sin pasar por el DAO.
     *
     * @return nueva lista con todos los vehículos
     */
    @Override
    public List<Vehiculo> findAll() {
        return new ArrayList<>(vehiculos);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException si el vehículo es {@code null}
     */
    @Override
    public Vehiculo save(Vehiculo obj) {
        if (obj == null) {
            throw new IllegalArgumentException("El vehículo no puede ser nulo");
        }
        obj.setId(siguienteId++);
        vehiculos.add(obj);
        return obj;
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException si no existe ningún vehículo con ese id
     */
    @Override
    public void update(Vehiculo entity) {
        for (int i = 0; i < vehiculos.size(); i++) {
            if (vehiculos.get(i).getId().equals(entity.getId())) {
                vehiculos.set(i, entity);
                return;
            }
        }
        throw new IllegalArgumentException("No existe el vehículo con id " + entity.getId());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteById(Long id) {
        vehiculos.removeIf(v -> v.getId().equals(id));
    }
}
