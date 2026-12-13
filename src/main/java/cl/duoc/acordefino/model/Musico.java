package cl.duoc.acordefino.model;

import cl.duoc.acordefino.util.Validador;

import java.util.Objects;

/**
 * Cliente/propietario de los instrumentos. Un músico puede tener varios instrumentos.
 */
public class Musico {

    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Musico(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = Validador.validarRut(rut);
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = Validador.validarTextoObligatorio(nombreCompleto, "Nombre completo", 100);
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = Validador.validarTelefono(telefono);
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Musico)) {
            return false;
        }
        return rut.equals(((Musico) otro).rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
