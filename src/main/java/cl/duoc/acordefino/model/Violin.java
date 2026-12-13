package cl.duoc.acordefino.model;

import cl.duoc.acordefino.util.Validador;

import java.util.List;

/**
 * Violín. Costo: base $35.000; +$5.000 si el tamaño es 4/4; +$10.000 si la tapa es de Ébano.
 */
public class Violin extends Instrumento implements ICertificable {

    public static final String TIPO = "Violin";
    public static final String CODIGO_TIPO = "VIO";
    public static final List<String> TAMANOS = List.of("1/4", "1/2", "3/4", "4/4");
    public static final List<String> MADERAS = List.of("Abeto", "Arce", "Ébano");

    private static final double COSTO_BASE = 35000;
    private static final double RECARGO_TAMANO_COMPLETO = 5000;
    private static final double RECARGO_EBANO = 10000;

    private String tamanoFraccional;
    private String maderaTapa;

    public Violin(String codigoOrden, String marca, String modelo, int anioFabricacion, Musico musico,
                  String tamanoFraccional, String maderaTapa) {
        super(codigoOrden, marca, modelo, anioFabricacion, musico);
        setTamanoFraccional(tamanoFraccional);
        setMaderaTapa(maderaTapa);
    }

    public Violin(int id, String codigoOrden, String marca, String modelo, int anioFabricacion,
                  EstadoOrden estado, Musico musico, String tamanoFraccional, String maderaTapa) {
        super(id, codigoOrden, marca, modelo, anioFabricacion, estado, musico);
        setTamanoFraccional(tamanoFraccional);
        setMaderaTapa(maderaTapa);
    }

    public String getTamanoFraccional() {
        return tamanoFraccional;
    }

    public void setTamanoFraccional(String tamanoFraccional) {
        this.tamanoFraccional = Validador.validarOpcion(tamanoFraccional, TAMANOS, "Tamaño fraccional");
    }

    public String getMaderaTapa() {
        return maderaTapa;
    }

    public void setMaderaTapa(String maderaTapa) {
        this.maderaTapa = Validador.validarOpcion(maderaTapa, MADERAS, "Madera de la tapa");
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
        if ("4/4".equals(tamanoFraccional)) {
            costo += RECARGO_TAMANO_COMPLETO;
        }
        if ("Ébano".equals(maderaTapa)) {
            costo += RECARGO_EBANO;
        }
        return costo;
    }

    @Override
    public String ejecutarPruebaAcustica() {
        String diagnostico = "Prueba acústica de violín " + tamanoFraccional + ": revisar alma, puente y "
                + "cejilla; tapa de " + maderaTapa + ".";
        if ("Ébano".equals(maderaTapa)) {
            diagnostico += " La madera densa exige controlar posibles grietas por humedad.";
        }
        if (!"4/4".equals(tamanoFraccional)) {
            diagnostico += " Instrumento de tamaño reducido: verificar ajuste de clavijas finas.";
        }
        return diagnostico;
    }

    @Override
    public String generarEtiquetaOrden() {
        return etiquetaBase() + " | " + tamanoFraccional + ", tapa " + maderaTapa;
    }
}
