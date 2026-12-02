package modelo;

/** Prioridad con la que se muestra una alerta: las de nivel ALTA aparecen primero. */
public enum NivelAlerta {
    ALTA("Alta"),
    MEDIA("Media"),
    BAJA("Baja");

    private final String etiqueta;

    NivelAlerta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
