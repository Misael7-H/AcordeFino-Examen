package cl.duoc.acordefino.model;

import cl.duoc.acordefino.exception.ReglaNegocioException;
import cl.duoc.acordefino.exception.ValidacionException;
import cl.duoc.acordefino.util.Validador;

/**
 * Datos comunes de todos los instrumentos que ingresan al taller.
 * <p>
 * El identificador (id) vale 0 mientras el registro no se ha guardado. El código de
 * orden se define al crear el objeto y no tiene método set: no puede modificarse.
 */
public abstract class Instrumento {

    public static final int ANIO_MINIMO = 1920;
    public static final int ANIO_MAXIMO = 2026;

    private int id;
    private final String codigoOrden;
    private String marca;
    private String modelo;
    private int anioFabricacion;
    private EstadoOrden estado;
    private Musico musico;

    /** Constructor para un instrumento nuevo: nace en estado INGRESADO y sin id. */
    protected Instrumento(String codigoOrden, String marca, String modelo, int anioFabricacion, Musico musico) {
        this(0, codigoOrden, marca, modelo, anioFabricacion, EstadoOrden.INGRESADO, musico);
    }

    /** Constructor para un instrumento ya guardado (id y estado conocidos). */
    protected Instrumento(int id, String codigoOrden, String marca, String modelo, int anioFabricacion,
                          EstadoOrden estado, Musico musico) {
        setId(id);
        // getCodigoTipo() devuelve una constante de la subclase, por lo que es seguro llamarlo aquí.
        this.codigoOrden = Validador.validarCodigoOrden(codigoOrden, getCodigoTipo());
        setMarca(marca);
        setModelo(modelo);
        setAnioFabricacion(anioFabricacion);
        setEstado(estado);
        setMusico(musico);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new ValidacionException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigoOrden() {
        return codigoOrden;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = Validador.validarTextoObligatorio(marca, "Marca", 50);
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = Validador.validarTextoObligatorio(modelo, "Modelo", 50);
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public void setAnioFabricacion(int anioFabricacion) {
        this.anioFabricacion = Validador.validarRango(anioFabricacion, ANIO_MINIMO, ANIO_MAXIMO,
                "Año de fabricación");
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public void setEstado(EstadoOrden estado) {
        if (estado == null) {
            throw new ValidacionException("El estado no puede estar vacío.");
        }
        this.estado = estado;
    }

    public Musico getMusico() {
        return musico;
    }

    public void setMusico(Musico musico) {
        if (musico == null) {
            throw new ValidacionException("Músico propietario: debe seleccionar o registrar un músico.");
        }
        this.musico = musico;
    }

    /** Regla R1: el estado solo puede cambiar al siguiente del orden definido. */
    public void avanzarEstado() throws ReglaNegocioException {
        if (estado.esUltimo()) {
            throw new ReglaNegocioException("La orden " + codigoOrden
                    + " ya está en el último estado (ENTREGADO) y no puede avanzar.");
        }
        this.estado = estado.siguiente();
    }

    /** Resumen común de la orden, usado por las etiquetas de cada tipo. */
    protected String etiquetaBase() {
        return String.format("[%s] %s %s %s (%d) | Dueño: %s | Estado: %s",
                codigoOrden, getTipo(), marca, modelo, anioFabricacion, musico.getNombreCompleto(), estado);
    }

    /** @return tipo del instrumento: "Guitarra", "Violin" o "Saxofon". */
    public abstract String getTipo();

    /** @return las 3 letras que identifican al tipo dentro del código de orden (GUI, VIO o SAX). */
    public abstract String getCodigoTipo();

    /** @return costo estimado de reparación/calibración, en pesos. Cada tipo aplica su propia regla. */
    public abstract double calcularCosto();
}
