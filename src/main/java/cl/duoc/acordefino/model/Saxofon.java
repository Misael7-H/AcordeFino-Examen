package cl.duoc.acordefino.model;

import cl.duoc.acordefino.util.Validador;

import java.util.List;

/**
 * Saxofón. Costo: base $45.000; +$2.500 por cada zapatilla a reemplazar.
 */
public class Saxofon extends Instrumento implements ICertificable {

    public static final String TIPO = "Saxofon";
    public static final String CODIGO_TIPO = "SAX";
    public static final List<String> AFINACIONES = List.of("Alto", "Tenor", "Soprano", "Barítono");
    public static final int ZAPATILLAS_MINIMO = 0;
    public static final int ZAPATILLAS_MAXIMO = 25;

    private static final double COSTO_BASE = 45000;
    private static final double COSTO_ZAPATILLA = 2500;

    private String afinacion;
    private int zapatillasAReemplazar;

    public Saxofon(String codigoOrden, String marca, String modelo, int anioFabricacion, Musico musico,
                   String afinacion, int zapatillasAReemplazar) {
        super(codigoOrden, marca, modelo, anioFabricacion, musico);
        setAfinacion(afinacion);
        setZapatillasAReemplazar(zapatillasAReemplazar);
    }

    public Saxofon(int id, String codigoOrden, String marca, String modelo, int anioFabricacion,
                   EstadoOrden estado, Musico musico, String afinacion, int zapatillasAReemplazar) {
        super(id, codigoOrden, marca, modelo, anioFabricacion, estado, musico);
        setAfinacion(afinacion);
        setZapatillasAReemplazar(zapatillasAReemplazar);
    }

    public String getAfinacion() {
        return afinacion;
    }

    public void setAfinacion(String afinacion) {
        this.afinacion = Validador.validarOpcion(afinacion, AFINACIONES, "Afinación");
    }

    public int getZapatillasAReemplazar() {
        return zapatillasAReemplazar;
    }

    public void setZapatillasAReemplazar(int zapatillasAReemplazar) {
        this.zapatillasAReemplazar = Validador.validarRango(zapatillasAReemplazar, ZAPATILLAS_MINIMO,
                ZAPATILLAS_MAXIMO, "Zapatillas a reemplazar");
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
        return COSTO_BASE + zapatillasAReemplazar * COSTO_ZAPATILLA;
    }

    @Override
    public String ejecutarPruebaAcustica() {
        if (zapatillasAReemplazar == 0) {
            return "Prueba acústica de saxofón " + afinacion + ": sin zapatillas por reemplazar; "
                    + "verificar hermeticidad de las llaves y afinación general.";
        }
        return "Prueba acústica de saxofón " + afinacion + ": reemplazar " + zapatillasAReemplazar
                + " zapatilla(s) y comprobar hermeticidad con prueba de fugas.";
    }

    @Override
    public String generarEtiquetaOrden() {
        return etiquetaBase() + " | " + afinacion + ", " + zapatillasAReemplazar + " zapatilla(s)";
    }
}
