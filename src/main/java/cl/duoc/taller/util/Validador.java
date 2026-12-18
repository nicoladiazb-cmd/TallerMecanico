package cl.duoc.taller.util;

/** Validaciones de formularios que se reutilizan en varios controladores. */
public final class Validador {

    private Validador() {
    }

    public static boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }

    /** Revisa que el texto sea un numero entero dentro de un rango. */
    public static boolean esEntero(String texto, int minimo, int maximo) {
        try {
            int numero = Integer.parseInt(texto.trim());
            return numero >= minimo && numero <= maximo;
        } catch (NumberFormatException e) { // el usuario escribio letras
            return false;
        }
    }

    /** Patentes chilenas: ABCD12 o AB1234 (autos), ABC12 o ABC123 (motos). */
    public static boolean esPatente(String patente) {
        return patente.matches("[A-Z]{4}[0-9]{2}|[A-Z]{2}[0-9]{4}|[A-Z]{3}[0-9]{2,3}");
    }

    /** Telefono de 9 digitos. */
    public static boolean esTelefono(String telefono) {
        return telefono.matches("[0-9]{9}");
    }

    /** Deja el RUT sin puntos, sin espacios y con la K en mayuscula. */
    public static String limpiarRut(String rut) {
        return rut.replace(".", "").trim().toUpperCase();
    }

    /** Revisa el formato del RUT y su digito verificador (modulo 11). */
    public static boolean esRut(String rut) {
        if (!rut.matches("[0-9]{7,8}-[0-9K]")) {
            return false;
        }
        String numero = rut.substring(0, rut.indexOf('-'));
        char verificador = rut.charAt(rut.length() - 1);

        int suma = 0;
        int factor = 2;
        // Se recorre de derecha a izquierda multiplicando por 2,3,4,5,6,7,2,3...
        for (int i = numero.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(numero.charAt(i)) * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resto = 11 - suma % 11;
        char esperado;
        if (resto == 11) {
            esperado = '0';
        } else if (resto == 10) {
            esperado = 'K';
        } else {
            esperado = Character.forDigit(resto, 10);
        }
        return verificador == esperado;
    }
}
