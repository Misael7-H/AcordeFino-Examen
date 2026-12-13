package cl.duoc.acordefino.model;

/**
 * Estados de una orden, en orden estricto. El número coincide con la columna
 * id_estado de la tabla estado_orden.
 */
public enum EstadoOrden {

    INGRESADO(1),
    EN_CALIBRACION(2),
    CONTROL_CALIDAD(3),
    ENTREGADO(4);

    private final int idBd;

    EstadoOrden(int idBd) {
        this.idBd = idBd;
    }

    public int getIdBd() {
        return idBd;
    }

    public boolean esUltimo() {
        return this == ENTREGADO;
    }

    /** @return el estado que sigue en el orden definido. */
    public EstadoOrden siguiente() {
        if (esUltimo()) {
            throw new IllegalStateException("ENTREGADO es el último estado.");
        }
        return values()[ordinal() + 1];
    }

    public static EstadoOrden desdeNombre(String nombre) {
        return valueOf(nombre);
    }
}
