package cl.duoc.acordefino.exception;

/**
 * Dato inválido ingresado por el usuario. El mensaje indica qué debe corregir.
 */
public class ValidacionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
