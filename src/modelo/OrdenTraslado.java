package modelo;

import java.io.Serializable;

/**
 * Orden para trasladar bicicletas desde una estación origen hacia una
 * destino usando una furgoneta.
 */
public class OrdenTraslado implements Serializable {

    private final String codigo;
    private final Estacion origen;
    private final Estacion destino;
    private final int cantidad;
    private final int prioridad;
    private Furgoneta furgoneta;
    private EstadoOrden estado;

    public OrdenTraslado(String codigo, Estacion origen, Estacion destino, int cantidad, int prioridad) {
        if (origen == null || destino == null) {
            throw new IllegalArgumentException("Las estaciones de origen y destino son obligatorias.");
        }
        if (origen == destino) {
            throw new IllegalArgumentException("El origen y el destino deben ser estaciones distintas.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a trasladar debe ser mayor que cero.");
        }
        this.codigo = codigo;
        this.origen = origen;
        this.destino = destino;
        this.cantidad = cantidad;
        this.prioridad = prioridad;
        this.estado = EstadoOrden.PENDIENTE;
    }

    public void asignarFurgoneta(Furgoneta furgoneta) {
        if (furgoneta == null) {
            throw new IllegalArgumentException("La furgoneta es obligatoria.");
        }
        if (cantidad > furgoneta.getCapacidad()) {
            throw new IllegalArgumentException("La cantidad (" + cantidad + ") supera la capacidad de la furgoneta ("
                    + furgoneta.getCapacidad() + ").");
        }
        this.furgoneta = furgoneta;
    }

    public void marcarEjecutada() {
        verificarPendiente();
        estado = EstadoOrden.EJECUTADA;
    }

    public void marcarCancelada() {
        verificarPendiente();
        estado = EstadoOrden.CANCELADA;
    }

    private void verificarPendiente() {
        if (estado != EstadoOrden.PENDIENTE) {
            throw new IllegalStateException("La orden " + codigo + " ya está " + estado + ".");
        }
    }

    public String getCodigo() {
        return codigo;
    }

    public Estacion getOrigen() {
        return origen;
    }

    public Estacion getDestino() {
        return destino;
    }

    public int getCantidad() {
        return cantidad;
    }

    public int getPrioridad() {
        return prioridad;
    }

    public Furgoneta getFurgoneta() {
        return furgoneta;
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    @Override
    public String toString() {
        String placa = furgoneta == null ? "(sin asignar)" : furgoneta.getPlaca();
        return String.format("%-6s %-5s -> %-5s %2d bicis  prioridad %2d  %-13s %s",
                codigo == null ? "SUG" : codigo, origen.getCodigo(), destino.getCodigo(),
                cantidad, prioridad, placa, estado);
    }
}
