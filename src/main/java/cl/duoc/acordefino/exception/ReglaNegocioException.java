package cl.duoc.acordefino.exception;

/**
 * Se incumple una regla de negocio (límite por músico, capacidad por tipo,
 * avance de estado, código repetido, etc.). El mensaje indica el motivo.
 */
public class ReglaNegocioException extends Exception {

    private static final long serialVersionUID = 1L;

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
