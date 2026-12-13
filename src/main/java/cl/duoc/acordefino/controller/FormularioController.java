package cl.duoc.acordefino.controller;

import cl.duoc.acordefino.dao.PersistenciaException;
import cl.duoc.acordefino.exception.ReglaNegocioException;
import cl.duoc.acordefino.exception.ValidacionException;
import cl.duoc.acordefino.model.Guitarra;
import cl.duoc.acordefino.model.Instrumento;
import cl.duoc.acordefino.model.Musico;
import cl.duoc.acordefino.model.Saxofon;
import cl.duoc.acordefino.model.Violin;
import cl.duoc.acordefino.repository.AcordeFinoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Controlador de la vista secundaria: formulario para registrar o editar un instrumento.
 * Recibe el Repository y el instrumento a editar desde el controlador principal.
 */
public class FormularioController {

    private AcordeFinoRepository repositorio;
    private Instrumento enEdicion;
    private boolean guardado;
    private String mensajeResultado = "";

    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private Label lblEstado;

    @FXML private CheckBox chkMusicoNuevo;
    @FXML private ComboBox<Musico> cbMusico;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;

    @FXML private VBox panelGuitarra;
    @FXML private ComboBox<String> cbTipoGuitarra;
    @FXML private TextField txtCuerdas;

    @FXML private VBox panelViolin;
    @FXML private ComboBox<String> cbTamano;
    @FXML private ComboBox<String> cbMadera;

    @FXML private VBox panelSaxofon;
    @FXML private ComboBox<String> cbAfinacion;
    @FXML private TextField txtZapatillas;

    @FXML private Label lblError;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Guitarra.TIPO, Violin.TIPO, Saxofon.TIPO));
        cbTipoGuitarra.setItems(FXCollections.observableArrayList(Guitarra.TIPOS_GUITARRA));
        cbTamano.setItems(FXCollections.observableArrayList(Violin.TAMANOS));
        cbMadera.setItems(FXCollections.observableArrayList(Violin.MADERAS));
        cbAfinacion.setItems(FXCollections.observableArrayList(Saxofon.AFINACIONES));

        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        chkMusicoNuevo.selectedProperty().addListener((obs, anterior, actual) -> actualizarModoMusico());

        lblEstado.setText("INGRESADO");
        actualizarCamposPorTipo();
        actualizarModoMusico();
    }

    /** Recibe los datos desde el controlador principal. Con aEditar null, el formulario registra. */
    public void inicializarDatos(AcordeFinoRepository repositorio, Instrumento aEditar) {
        this.repositorio = repositorio;
        this.enEdicion = aEditar;
        try {
            cbMusico.setItems(FXCollections.observableArrayList(repositorio.listarMusicos()));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
        if (aEditar != null) {
            cargarFormulario(aEditar);
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    public String getMensajeResultado() {
        return mensajeResultado;
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onGuardar() {
        try {
            boolean musicoNuevo = chkMusicoNuevo.isSelected();
            Instrumento instrumento = construirInstrumento(leerMusico());

            if (enEdicion == null) {
                repositorio.registrar(instrumento, musicoNuevo);
                mensajeResultado = "Orden " + instrumento.getCodigoOrden() + " registrada correctamente.";
            } else {
                repositorio.actualizar(instrumento, musicoNuevo);
                mensajeResultado = "Orden " + instrumento.getCodigoOrden() + " actualizada correctamente.";
            }
            guardado = true;
            cerrar();
        } catch (ValidacionException | ReglaNegocioException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    // ---------------------------------------------------------------- apoyo

    private Musico leerMusico() {
        if (chkMusicoNuevo.isSelected()) {
            return new Musico(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
        }
        Musico seleccionado = cbMusico.getValue();
        if (seleccionado == null) {
            throw new ValidacionException(
                    "Músico: seleccione uno de la lista o marque \"Registrar músico nuevo\".");
        }
        return seleccionado;
    }

    private Instrumento construirInstrumento(Musico musico) {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new ValidacionException("Tipo de instrumento: seleccione una opción.");
        }
        String codigo = (enEdicion == null) ? txtCodigo.getText() : enEdicion.getCodigoOrden();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        int anio = leerEntero(txtAnio.getText(), "Año de fabricación");

        if (Guitarra.TIPO.equals(tipo)) {
            String tipoGuitarra = cbTipoGuitarra.getValue();
            int cuerdas = leerEntero(txtCuerdas.getText(), "Cantidad de cuerdas");
            return (enEdicion == null)
                    ? new Guitarra(codigo, marca, modelo, anio, musico, tipoGuitarra, cuerdas)
                    : new Guitarra(enEdicion.getId(), codigo, marca, modelo, anio, enEdicion.getEstado(),
                            musico, tipoGuitarra, cuerdas);
        } else if (Violin.TIPO.equals(tipo)) {
            String tamano = cbTamano.getValue();
            String madera = cbMadera.getValue();
            return (enEdicion == null)
                    ? new Violin(codigo, marca, modelo, anio, musico, tamano, madera)
                    : new Violin(enEdicion.getId(), codigo, marca, modelo, anio, enEdicion.getEstado(),
                            musico, tamano, madera);
        }
        String afinacion = cbAfinacion.getValue();
        int zapatillas = leerEntero(txtZapatillas.getText(), "Zapatillas a reemplazar");
        return (enEdicion == null)
                ? new Saxofon(codigo, marca, modelo, anio, musico, afinacion, zapatillas)
                : new Saxofon(enEdicion.getId(), codigo, marca, modelo, anio, enEdicion.getEstado(),
                        musico, afinacion, zapatillas);
    }

    private int leerEntero(String texto, String campo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new ValidacionException(campo + ": debe ser un número entero.");
        }
    }

    private void cargarFormulario(Instrumento instrumento) {
        lblTitulo.setText("Editar instrumento");
        txtCodigo.setText(instrumento.getCodigoOrden());
        txtCodigo.setDisable(true); // el código no puede modificarse
        cbTipo.setValue(instrumento.getTipo());
        cbTipo.setDisable(true);
        txtMarca.setText(instrumento.getMarca());
        txtModelo.setText(instrumento.getModelo());
        txtAnio.setText(String.valueOf(instrumento.getAnioFabricacion()));
        lblEstado.setText(instrumento.getEstado().name());
        cbMusico.setValue(instrumento.getMusico());

        if (instrumento instanceof Guitarra guitarra) {
            cbTipoGuitarra.setValue(guitarra.getTipoGuitarra());
            txtCuerdas.setText(String.valueOf(guitarra.getCantidadCuerdas()));
        } else if (instrumento instanceof Violin violin) {
            cbTamano.setValue(violin.getTamanoFraccional());
            cbMadera.setValue(violin.getMaderaTapa());
        } else if (instrumento instanceof Saxofon saxofon) {
            cbAfinacion.setValue(saxofon.getAfinacion());
            txtZapatillas.setText(String.valueOf(saxofon.getZapatillasAReemplazar()));
        }
    }

    /** Al elegir el tipo, solo quedan habilitados los datos propios de ese tipo. */
    private void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        panelGuitarra.setDisable(!Guitarra.TIPO.equals(tipo));
        panelViolin.setDisable(!Violin.TIPO.equals(tipo));
        panelSaxofon.setDisable(!Saxofon.TIPO.equals(tipo));

        String prefijo = Guitarra.TIPO.equals(tipo) ? Guitarra.CODIGO_TIPO
                : Violin.TIPO.equals(tipo) ? Violin.CODIGO_TIPO
                : Saxofon.TIPO.equals(tipo) ? Saxofon.CODIGO_TIPO : "XXX";
        txtCodigo.setPromptText("AF-" + prefijo + "-000");
    }

    private void actualizarModoMusico() {
        boolean nuevo = chkMusicoNuevo.isSelected();
        cbMusico.setDisable(nuevo);
        txtRut.setDisable(!nuevo);
        txtNombre.setDisable(!nuevo);
        txtTelefono.setDisable(!nuevo);
    }

    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
    }

    private void cerrar() {
        ((Stage) lblTitulo.getScene().getWindow()).close();
    }
}
