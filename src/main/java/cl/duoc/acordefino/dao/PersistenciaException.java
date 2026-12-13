package cl.duoc.acordefino.dao;

/**
 * Error de acceso a la base de datos. Su mensaje se muestra en la ventana.
 */
public class PersistenciaException extends Exception {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
