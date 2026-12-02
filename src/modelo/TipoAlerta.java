package modelo;

/**
 * Indicador que vigila una regla de alerta (Módulo 6). Cada tipo usa el mismo
 * criterio de comparación que la regla de negocio de su módulo:
 * ocupación baja (&lt;) y alta (&gt;) como en RF-1.2, batería baja (&lt;=) como el
 * bloqueo de préstamo de RF-2.2 y condición baja (&lt;) como RF-4.2.
 */
public enum TipoAlerta {
    OCUPACION_BAJA("Ocupación de estación baja", "%", "<"),
    OCUPACION_ALTA("Ocupación de estación alta", "%", ">"),
    BATERIA_BAJA("Batería de bicicleta eléctrica baja", "%", "<="),
    CONDICION_BAJA("Índice de condición de bicicleta bajo", "pts", "<");

    private final String descripcion;
    private final String unidad;
    private final String operador;

    TipoAlerta(String descripcion, String unidad, String operador) {
        this.descripcion = descripcion;
        this.unidad = unidad;
        this.operador = operador;
    }

    /** Compara el valor medido con el umbral usando el operador de este tipo. */
    public boolean seCumple(double valor, double umbral) {
        if (operador.equals("<")) {
            return valor < umbral;
        }
        if (operador.equals("<=")) {
            return valor <= umbral;
        }
        return valor > umbral;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getUnidad() {
        return unidad;
    }

    public String getOperador() {
        return operador;
    }

    /** true para los tipos que vigilan un mínimo (ocupación, batería y condición bajas). */
    public boolean isDebajoDelUmbral() {
        return !operador.equals(">");
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
