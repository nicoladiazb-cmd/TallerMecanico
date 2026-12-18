package cl.duoc.taller.util;

/**
 * EXCEPCION PROPIA: representa un problema al guardar o leer datos.
 * Asi el controlador muestra un mensaje claro sin conocer nada de SQL.
 */
public class DatosException extends Exception {

    /** Para reglas de negocio que no se cumplen. */
    public DatosException(String mensaje) {
        super(mensaje);
    }

    /** Para errores de la base de datos: guarda tambien la causa original. */
    public DatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
