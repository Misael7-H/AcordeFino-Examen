package cl.duoc.acordefino.model;

/**
 * Comportamiento común de los instrumentos del taller: prueba acústica y
 * etiqueta de la orden.
 */
public interface ICertificable {

    /** @return diagnóstico técnico de calibración según las características del instrumento. */
    String ejecutarPruebaAcustica();

    /** @return resumen formateado de la orden para identificar el estuche en el taller. */
    String generarEtiquetaOrden();
}
