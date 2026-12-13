package cl.duoc.acordefino.model;

import cl.duoc.acordefino.util.Validador;

import java.util.List;

/**
 * Guitarra. Costo: base $25.000; +$8.000 si es Eléctrica o Electroacústica;
 * +$1.500 por cada cuerda adicional sobre 6.
 */
public class Guitarra extends Instrumento implements ICertificable {

    public static final String TIPO = "Guitarra";
    public static final String CODIGO_TIPO = "GUI";
    public static final List<String> TIPOS_GUITARRA = List.of("Acústica", "Eléctrica", "Electroacústica");
    public static final int CUERDAS_MINIMO = 6;
    public static final int CUERDAS_MAXIMO = 12;

    private static final double COSTO_BASE = 25000;
    private static final double RECARGO_AMPLIFICADA = 8000;
    private static final double COSTO_CUERDA_ADICIONAL = 1500;

    private String tipoGuitarra;
    private int cantidadCuerdas;

    public Guitarra(String codigoOrden, String marca, String modelo, int anioFabricacion, Musico musico,
                    String tipoGuitarra, int cantidadCuerdas) {
        super(codigoOrden, marca, modelo, anioFabricacion, musico);
        setTipoGuitarra(tipoGuitarra);
        setCantidadCuerdas(cantidadCuerdas);
    }

    public Guitarra(int id, String codigoOrden, String marca, String modelo, int anioFabricacion,
                    EstadoOrden estado, Musico musico, String tipoGuitarra, int cantidadCuerdas) {
        super(id, codigoOrden, marca, modelo, anioFabricacion, estado, musico);
        setTipoGuitarra(tipoGuitarra);
        setCantidadCuerdas(cantidadCuerdas);
    }

    public String getTipoGuitarra() {
        return tipoGuitarra;
    }

    public void setTipoGuitarra(String tipoGuitarra) {
        this.tipoGuitarra = Validador.validarOpcion(tipoGuitarra, TIPOS_GUITARRA, "Tipo de guitarra");
    }

    public int getCantidadCuerdas() {
        return cantidadCuerdas;
    }

    public void setCantidadCuerdas(int cantidadCuerdas) {
        this.cantidadCuerdas = Validador.validarRango(cantidadCuerdas, CUERDAS_MINIMO, CUERDAS_MAXIMO,
                "Cantidad de cuerdas");
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getCodigoTipo() {
        return CODIGO_TIPO;
    }

    @Override
    public double calcularCosto() {
        double costo = COSTO_BASE;
        if (!"Acústica".equals(tipoGuitarra)) {
            costo += RECARGO_AMPLIFICADA;
        }
        if (cantidadCuerdas > CUERDAS_MINIMO) {
            costo += (cantidadCuerdas - CUERDAS_MINIMO) * COSTO_CUERDA_ADICIONAL;
        }
        return costo;
    }

    @Override
    public String ejecutarPruebaAcustica() {
        StringBuilder diagnostico = new StringBuilder("Prueba acústica de guitarra " + tipoGuitarra + ": ");
        if ("Acústica".equals(tipoGuitarra)) {
            diagnostico.append("revisar puente, tapa y alineación del mástil.");
        } else {
            diagnostico.append("revisar captadores, potenciómetros y salida de audio.");
        }
        if (cantidadCuerdas > CUERDAS_MINIMO) {
            diagnostico.append(" Ajustar tensión de las ").append(cantidadCuerdas)
                    .append(" cuerdas (encordado extendido).");
        } else {
            diagnostico.append(" Afinar las 6 cuerdas y verificar la entonación.");
        }
        return diagnostico.toString();
    }

    @Override
    public String generarEtiquetaOrden() {
        return etiquetaBase() + " | " + tipoGuitarra + ", " + cantidadCuerdas + " cuerdas";
    }
}
