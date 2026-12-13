package cl.duoc.acordefino.util;

import cl.duoc.acordefino.exception.ValidacionException;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Validaciones reutilizables. Cada método rechaza el dato inválido con una
 * ValidacionException cuyo mensaje indica qué debe corregir el usuario.
 */
public final class Validador {

    private static final Pattern PATRON_CODIGO = Pattern.compile("^AF-(GUI|VIO|SAX)-\\d{3}$");
    private static final Pattern PATRON_RUT = Pattern.compile("^\\d{7,8}[0-9K]$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^\\d{9}$");

    private Validador() {
    }

    /** Texto obligatorio (no nulo ni vacío). Devuelve el texto sin espacios sobrantes. */
    public static String validarTextoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException(campo + ": no puede estar vacío.");
        }
        return valor.trim();
    }

    /** Sobrecarga: además del texto obligatorio, controla un largo máximo. */
    public static String validarTextoObligatorio(String valor, String campo, int largoMaximo) {
        String limpio = validarTextoObligatorio(valor, campo);
        if (limpio.length() > largoMaximo) {
            throw new ValidacionException(campo + ": no puede superar los " + largoMaximo + " caracteres.");
        }
        return limpio;
    }

    public static int validarRango(int valor, int minimo, int maximo, String campo) {
        if (valor < minimo || valor > maximo) {
            throw new ValidacionException(campo + ": debe estar entre " + minimo + " y " + maximo + ".");
        }
        return valor;
    }

    public static String validarOpcion(String valor, List<String> opciones, String campo) {
        if (valor == null || !opciones.contains(valor)) {
            throw new ValidacionException(campo + ": seleccione una opción válida (" + String.join(", ", opciones) + ").");
        }
        return valor;
    }

    /** Valida el formato AF-XXX-000 y que el prefijo corresponda al tipo (GUI, VIO o SAX). */
    public static String validarCodigoOrden(String codigo, String codigoTipo) {
        String limpio = validarTextoObligatorio(codigo, "Código de orden");
        if (!PATRON_CODIGO.matcher(limpio).matches()) {
            throw new ValidacionException("Código de orden: use el formato AF-XXX-000 "
                    + "(XXX = GUI, VIO o SAX en mayúsculas y 3 dígitos). Ej.: AF-GUI-014.");
        }
        if (!limpio.startsWith("AF-" + codigoTipo + "-")) {
            throw new ValidacionException("Código de orden: para este tipo de instrumento debe comenzar con AF-"
                    + codigoTipo + "-.");
        }
        return limpio;
    }

    /** Valida un RUT chileno con su dígito verificador y lo devuelve como 12345678-5. */
    public static String validarRut(String rut) {
        String limpio = validarTextoObligatorio(rut, "RUT").replace(".", "").replace("-", "").toUpperCase();
        if (!PATRON_RUT.matcher(limpio).matches()) {
            throw new ValidacionException("RUT: formato inválido. Ej.: 12.345.678-5.");
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char digito = limpio.charAt(limpio.length() - 1);
        if (calcularDigitoVerificador(cuerpo) != digito) {
            throw new ValidacionException("RUT: el dígito verificador no corresponde.");
        }
        return cuerpo + "-" + digito;
    }

    private static char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return (char) ('0' + resto);
    }

    public static String validarTelefono(String telefono) {
        String limpio = validarTextoObligatorio(telefono, "Teléfono");
        if (!PATRON_TELEFONO.matcher(limpio).matches()) {
            throw new ValidacionException("Teléfono: debe tener exactamente 9 dígitos numéricos.");
        }
        return limpio;
    }
}
