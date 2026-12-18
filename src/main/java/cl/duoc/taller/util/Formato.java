package cl.duoc.taller.util;

import java.text.NumberFormat;
import java.util.Locale;

/** Da formato a los datos que se muestran en pantalla. */
public final class Formato {

    private Formato() {
    }

    /** Ejemplo: 40000 se muestra como $40.000 */
    public static String pesos(int monto) {
        return "$" + NumberFormat.getIntegerInstance(new Locale("es", "CL")).format(monto);
    }
}
