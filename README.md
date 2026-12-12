# AcordeFino — Reparación Musical

Aplicación de escritorio (JavaFX, MVC, DAO/Repository, MySQL) para registrar los instrumentos que ingresan
al taller, asociarlos a su músico, controlar el avance de la reparación y calcular el costo estimado.

## Requisitos
- JDK 17 o superior
- Maven 3.8+ (o el Maven integrado de IntelliJ)
- MySQL 8.0.16 o superior

## Puesta en marcha
1. Ejecutar `sql/acordefino.sql` en MySQL (crea la base `acordefino`, las tablas y datos ficticios).
2. Ajustar usuario y clave en `src/main/java/cl/duoc/acordefino/conexion/ConexionBD.java`.
3. Ejecutar la clase `Launcher` desde el IDE, o bien `mvn javafx:run`.

## Estructura
| Paquete | Contenido |
|---|---|
| `model` | Instrumento (abstracta), Guitarra, Violin, Saxofon, ICertificable, Musico, EstadoOrden |
| `util` / `exception` | Validador, ValidacionException, ReglaNegocioException |
| `conexion` | ConexionBD |
| `dao` | InstrumentoDAO, MusicoDAO, sus implementaciones y PersistenciaException |
| `repository` | AcordeFinoRepository (reglas R1, R2 y R3) |
| `controller` | MainController, FormularioController |
| `resources/.../view` y `css` | main-view.fxml, form-view.fxml, acordefino.css |

El modelo entidad-relación está en `docs/MER_AcordeFino.png`.
