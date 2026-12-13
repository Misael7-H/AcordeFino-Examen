package cl.duoc.acordefino.controller;

import cl.duoc.acordefino.dao.PersistenciaException;
import cl.duoc.acordefino.exception.ReglaNegocioException;
import cl.duoc.acordefino.model.EstadoOrden;
import cl.duoc.acordefino.model.Guitarra;
import cl.duoc.acordefino.model.ICertificable;
import cl.duoc.acordefino.model.Instrumento;
import cl.duoc.acordefino.model.Saxofon;
import cl.duoc.acordefino.model.Violin;
import cl.duoc.acordefino.repository.AcordeFinoRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de la vista principal: tabla, búsqueda en tiempo real, filtro por tipo,
 * indicadores y acciones. Accede a los datos únicamente a través del Repository.
 */
public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final String TODOS = "Todos";
    private static final String[] CLASES_FILA = {"fila-ingresado", "fila-calibracion", "fila-control", "fila-entregado"};

    private final AcordeFinoRepository repositorio;

    private final ObservableList<Instrumento> datos = FXCollections.observableArrayList();
    private FilteredList<Instrumento> filtrados;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private TableView<Instrumento> tabla;
    @FXML private TableColumn<Instrumento, String> colCodigo;
    @FXML private TableColumn<Instrumento, String> colTipo;
    @FXML private TableColumn<Instrumento, String> colInstrumento;
    @FXML private TableColumn<Instrumento, String> colMusico;
    @FXML private TableColumn<Instrumento, EstadoOrden> colEstado;
    @FXML private TableColumn<Instrumento, String> colCosto;
    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;
    @FXML private Label lblMensaje;

    public MainController(AcordeFinoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @FXML
    private void initialize() {
        cbFiltroTipo.setItems(FXCollections.observableArrayList(
                TODOS, Guitarra.TIPO, Violin.TIPO, Saxofon.TIPO));
        cbFiltroTipo.setValue(TODOS);

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoOrden()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colInstrumento.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMarca() + " " + c.getValue().getModelo()));
        colMusico.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMusico().getNombreCompleto() + " (" + c.getValue().getMusico().getRut() + ")"));
        colEstado.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEstado()));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(formatearPesos(c.getValue().calcularCosto())));
        tabla.setPlaceholder(new Label("No hay instrumentos para mostrar."));

        // Cada fila se distingue por el estado del instrumento.
        tabla.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Instrumento item, boolean vacio) {
                super.updateItem(item, vacio);
                getStyleClass().removeAll(CLASES_FILA);
                if (!vacio && item != null) {
                    getStyleClass().add(claseDeFila(item.getEstado()));
                }
            }
        });

        // Lista observable -> lista filtrada -> lista ordenada -> tabla.
        filtrados = new FilteredList<>(datos, i -> true);
        SortedList<Instrumento> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        cbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());

        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Instrumento seleccionado = obtenerSeleccion("editar");
        if (seleccionado == null) {
            return;
        }
        if (seleccionado.getEstado().esUltimo()) {
            mostrarError("La orden " + seleccionado.getCodigoOrden() + " está ENTREGADO y no puede editarse.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        Instrumento seleccionado = obtenerSeleccion("eliminar");
        if (seleccionado == null) {
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar la orden " + seleccionado.getCodigoOrden() + " (" + seleccionado.getTipo() + ")?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.YES) {
            return;
        }

        try {
            repositorio.eliminar(seleccionado);
            cargarTabla();
            mostrarExito("Orden " + seleccionado.getCodigoOrden() + " eliminada correctamente.");
        } catch (ReglaNegocioException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Instrumento seleccionado = obtenerSeleccion("avanzar de estado");
        if (seleccionado == null) {
            return;
        }
        try {
            repositorio.avanzarEstado(seleccionado);
            cargarTabla();
            mostrarExito("La orden " + seleccionado.getCodigoOrden() + " avanzó a " + seleccionado.getEstado() + ".");
        } catch (ReglaNegocioException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    /** Muestra la prueba acústica y la etiqueta de la orden (comportamiento de ICertificable). */
    @FXML
    private void onVerPrueba() {
        Instrumento seleccionado = obtenerSeleccion("ver su prueba acústica");
        if (seleccionado == null) {
            return;
        }
        if (seleccionado instanceof ICertificable certificable) {
            Alert detalle = new Alert(Alert.AlertType.INFORMATION);
            detalle.setTitle("Prueba acústica y etiqueta");
            detalle.setHeaderText("Orden " + seleccionado.getCodigoOrden());
            detalle.setContentText(certificable.ejecutarPruebaAcustica() + "\n\nEtiqueta:\n"
                    + certificable.generarEtiquetaOrden());
            detalle.showAndWait();
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Abre el formulario (vista secundaria). Con instrumento null registra; con uno, lo edita. */
    private void abrirFormulario(Instrumento aEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainController.class.getResource("/cl/duoc/acordefino/view/form-view.fxml"));
            Parent raiz = loader.load();

            // Transferencia de datos hacia el controlador secundario.
            FormularioController formulario = loader.getController();
            formulario.inicializarDatos(repositorio, aEditar);

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.setTitle(aEditar == null ? "Registrar instrumento" : "Editar instrumento");
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            // Resultado de vuelta hacia el controlador principal.
            if (formulario.isGuardado()) {
                cargarTabla();
                mostrarExito(formulario.getMensajeResultado());
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    /** Vuelve a leer los instrumentos desde la base de datos y actualiza tabla e indicadores. */
    private void cargarTabla() {
        try {
            datos.setAll(repositorio.listar());
        } catch (PersistenciaException e) {
            datos.clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
        actualizarIndicadores();
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipo = cbFiltroTipo.getValue();
        filtrados.setPredicate(i -> coincideTipo(i, tipo) && coincideTexto(i, texto));
    }

    private boolean coincideTipo(Instrumento instrumento, String tipo) {
        return tipo == null || TODOS.equals(tipo) || instrumento.getTipo().equals(tipo);
    }

    /** Busca por código de orden o por los datos del músico (RUT, nombre o teléfono). */
    private boolean coincideTexto(Instrumento instrumento, String texto) {
        if (texto.isEmpty()) {
            return true;
        }
        String sinPuntos = texto.replace(".", "");
        return instrumento.getCodigoOrden().toLowerCase().contains(texto)
                || instrumento.getMusico().getRut().toLowerCase().contains(sinPuntos)
                || instrumento.getMusico().getNombreCompleto().toLowerCase().contains(texto)
                || instrumento.getMusico().getTelefono().contains(texto);
    }

    private void actualizarIndicadores() {
        lblCantidad.setText("Instrumentos registrados: " + datos.size());
        lblTotal.setText("Suma de costos estimados: " + formatearPesos(repositorio.sumarCostos(datos)));
    }

    private Instrumento obtenerSeleccion(String accion) {
        Instrumento seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un instrumento de la tabla para " + accion + ".");
        }
        return seleccionado;
    }

    private String claseDeFila(EstadoOrden estado) {
        return switch (estado) {
            case INGRESADO -> "fila-ingresado";
            case EN_CALIBRACION -> "fila-calibracion";
            case CONTROL_CALIDAD -> "fila-control";
            case ENTREGADO -> "fila-entregado";
        };
    }

    private String formatearPesos(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.getStyleClass().removeAll("mensaje-error", "mensaje-exito");
        lblMensaje.getStyleClass().add("mensaje-exito");
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.getStyleClass().removeAll("mensaje-error", "mensaje-exito");
        lblMensaje.getStyleClass().add("mensaje-error");
        lblMensaje.setText(mensaje);
    }
}
