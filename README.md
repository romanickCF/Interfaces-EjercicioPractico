# Taller AutoPlus

Aplicación de escritorio en **JavaFX** para que el personal del Taller AutoPlus (recepción, mecánicos y gerencia) gestione los vehículos que atiende y sus reparaciones.

Los datos **no se guardan**: viven solo en memoria mientras la aplicación está abierta. Al arrancar, la aplicación carga 6 vehículos de ejemplo (turismos, furgonetas y motos), algunos con reparaciones.

**Autor:** Romanick Raga — 2º DAM, CESUR

---

## Requisitos

- JDK 21 o superior
- Maven (incluido en el proyecto mediante el wrapper `mvnw`)
- Conexión a Internet la primera vez, para descargar las dependencias (JavaFX 21 y Lombok)

## Ejecución

**Desde IntelliJ IDEA**

1. Abrir la carpeta del proyecto (se detecta como proyecto Maven).
2. Recargar Maven si lo pide.
3. Ejecutar la clase `Launcher` (`src/main/java/org/example/interfacesejerciciopractico/Launcher.java`).

**Desde la terminal**, en la carpeta del proyecto:

```bash
# Windows
mvnw.cmd clean javafx:run

# Linux / macOS
./mvnw clean javafx:run
```

---

## Funcionalidades (historias de usuario)

| Ventana | Historia | Qué hace |
|---|---|---|
| Principal | **H1** Listado de vehículos | Tabla con matrícula, tipo y propietario de todos los vehículos. |
| Principal | **H2** Búsqueda | Búsqueda por parte de la matrícula y filtro por tipo; la tabla se actualiza al momento. |
| Principal | **H3** Baja de vehículo | Botón «Eliminar» (desactivado sin selección) que pide confirmación antes de borrar. |
| Principal | **H4** Resumen | Panel siempre visible con los vehículos de cada tipo y el total facturado. |
| Alta | **H5** Alta de vehículo | Formulario con validación: matrícula, tipo y propietario obligatorios; teléfono solo números. |
| Ficha | **H6** Ficha de vehículo | Datos completos del vehículo e historial de reparaciones (doble clic o «Ver ficha»). |
| Ficha | **H7** Registrar reparación | Alta de una reparación (fecha, motivo e importe) que aparece en el historial al momento. |
| Ficha | **H8** Ver totales | Número de reparaciones y coste total del vehículo. |

### Navegación

```
Ventana principal ──«Nuevo vehículo»──────────────► Alta de vehículo ──Guardar / Cancelar──► Principal
Ventana principal ──«Ver ficha» o doble clic──────► Ficha de vehículo ──Volver──────────────► Principal
```

### Diseño defensivo

- Botones «Ver ficha» y «Eliminar» desactivados si no hay ningún vehículo seleccionado.
- Confirmación antes de eliminar, con «Cancelar» como botón por defecto.
- Teléfono e importe solo admiten números; matrícula en mayúsculas y sin espacios; no se permiten matrículas repetidas.
- Las fechas se eligen en un calendario que no permite fechas futuras.
- Los errores de los formularios se muestran todos juntos y no se guarda nada hasta corregirlos.

---

## Arquitectura

```
src/main/java/org/example/interfacesejerciciopractico/
├── Launcher.java              ← punto de entrada (main)
├── TallerApp.java             ← Application: crea el DAO, carga los datos y abre la ventana principal
├── common/
│   ├── SceneNavigator.java    ← cambia de ventana e inyecta el DAO en los controladores
│   ├── AppContext.java        ← singleton para compartir datos entre ventanas (vehículo seleccionado)
│   └── Formatos.java          ← formato común de fechas e importes en euros
├── controllers/
│   ├── MainController.java    ← H1, H2, H3, H4
│   ├── AltaController.java    ← H5
│   └── FichaController.java   ← H6, H7, H8
├── data/
│   ├── DAO.java               ← interfaz genérica CRUD
│   ├── VehiculoMemoryDAO.java ← implementación en memoria (lista)
│   └── DatosEjemplo.java      ← datos con los que arranca la aplicación
└── models/
    ├── Vehiculo.java
    ├── Reparacion.java
    └── TipoVehiculo.java      ← Turismo, Furgoneta, Moto

src/main/resources/org/example/interfacesejerciciopractico/
├── style.css                  ← manual de estilo común
├── logo.png
└── views/
    ├── header-view.fxml       ← cabecera común (logo, nombre del taller y del alumno)
    ├── main-view.fxml
    ├── alta-view.fxml
    └── ficha-view.fxml
```

- **Interfaz:** vistas FXML + controladores. Los controladores solo muestran datos y validan lo que escribe el usuario.
- **Datos en memoria:** el `VehiculoMemoryDAO` es la única fuente de datos. Los controladores solo conocen la interfaz `DAO<Vehiculo>`, que reciben por el constructor (inyección de dependencias desde `SceneNavigator`).
- **Compartir datos entre ventanas:** todas las ventanas usan el mismo DAO, y el vehículo seleccionado se pasa a la ficha mediante `AppContext`.

## Manual de estilo

- Azul `#1F3A5F` para cabeceras y botones principales; amarillo `#F5B700` para acciones destacadas y elementos seleccionados.
- Títulos a 22 pt en negrita, subtítulos a 16 pt y texto a 14 pt.
- Logo propio con el nombre «Taller AutoPlus» en la cabecera de las tres ventanas (64 px de alto) y como icono de la ventana.
- Nombre del alumno visible en todas las ventanas, en un pie discreto.

---

## Uso de IA

Durante el desarrollo se ha utilizado inteligencia artificial como **apoyo**, en concreto para:

- **Ayuda** en el planteamiento y desarrollo del código, historia a historia.
- **Revisión de errores** en el código.

Todo el código ha sido revisado y probado por el autor. Los commits los ha realizado el autor.
