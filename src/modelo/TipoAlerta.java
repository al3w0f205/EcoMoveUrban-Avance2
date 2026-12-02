package modelo;

/**
 * Indicador que vigila una regla de alerta (Módulo 6). Define si la alerta se
 * dispara cuando el valor queda por debajo o por encima del umbral.
 */
public enum TipoAlerta {
    OCUPACION_BAJA("Ocupación de estación baja", "%", true),
    OCUPACION_ALTA("Ocupación de estación alta", "%", false),
    BATERIA_BAJA("Batería de bicicleta eléctrica baja", "%", true),
    CONDICION_BAJA("Índice de condición de bicicleta bajo", "pts", true);

    private final String descripcion;
    private final String unidad;
    private final boolean debajoDelUmbral;

    TipoAlerta(String descripcion, String unidad, boolean debajoDelUmbral) {
        this.descripcion = descripcion;
        this.unidad = unidad;
        this.debajoDelUmbral = debajoDelUmbral;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getUnidad() {
        return unidad;
    }

    /** true: se dispara si valor < umbral; false: si valor > umbral. */
    public boolean isDebajoDelUmbral() {
        return debajoDelUmbral;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
