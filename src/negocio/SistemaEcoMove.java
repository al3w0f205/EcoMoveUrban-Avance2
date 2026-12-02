package negocio;

import java.io.Serializable;

/**
 * Fachada del sistema: crea y conecta los seis gestores de negocio para que
 * la interfaz tenga un único punto de acceso. Es la unidad que se guarda en disco.
 */
public class SistemaEcoMove implements Serializable {

    private final GestorEstaciones estaciones;
    private final GestorBicicletas bicicletas;
    private final GestorPrestamos prestamos;
    private final GestorMantenimiento mantenimiento;
    private final GestorRedistribucion redistribucion;
    private final GestorEstadisticas estadisticas;

    public SistemaEcoMove() {
        estaciones = new GestorEstaciones();
        bicicletas = new GestorBicicletas(estaciones);
        prestamos = new GestorPrestamos(estaciones, bicicletas);
        mantenimiento = new GestorMantenimiento(bicicletas);
        redistribucion = new GestorRedistribucion(estaciones);
        estadisticas = new GestorEstadisticas(estaciones, bicicletas, prestamos, mantenimiento, redistribucion);
    }

    public GestorEstaciones getEstaciones() {
        return estaciones;
    }

    public GestorBicicletas getBicicletas() {
        return bicicletas;
    }

    public GestorPrestamos getPrestamos() {
        return prestamos;
    }

    public GestorMantenimiento getMantenimiento() {
        return mantenimiento;
    }

    public GestorRedistribucion getRedistribucion() {
        return redistribucion;
    }

    public GestorEstadisticas getEstadisticas() {
        return estadisticas;
    }
}
