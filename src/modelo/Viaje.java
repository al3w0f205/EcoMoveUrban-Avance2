package modelo;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Préstamo de una bicicleta: asocia un Usuario, una Bicicleta y las
 * estaciones de origen y destino.
 */
public class Viaje implements Serializable {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final String codigo;
    private final Usuario usuario;
    private final Bicicleta bicicleta;
    private final Estacion estacionOrigen;
    private final LocalDateTime fechaInicio;
    private Estacion estacionDestino;
    private LocalDateTime fechaFin;
    private double distanciaKm;
    private double costo;
    private EstadoViaje estado;

    public Viaje(String codigo, Usuario usuario, Bicicleta bicicleta,
                 Estacion estacionOrigen, LocalDateTime fechaInicio) {
        if (codigo == null || usuario == null || bicicleta == null
                || estacionOrigen == null || fechaInicio == null) {
            throw new IllegalArgumentException("Todos los datos del viaje son obligatorios.");
        }
        this.codigo = codigo;
        this.usuario = usuario;
        this.bicicleta = bicicleta;
        this.estacionOrigen = estacionOrigen;
        this.fechaInicio = fechaInicio;
        this.estado = EstadoViaje.EN_CURSO;
        bicicleta.marcarHistorial();
    }

    /** Cambio de estado EN_CURSO -> FINALIZADO. */
    public void finalizar(Estacion destino, LocalDateTime fin, double distanciaKm, double costo) {
        if (estado != EstadoViaje.EN_CURSO) {
            throw new IllegalStateException("El viaje " + codigo + " ya fue finalizado.");
        }
        if (destino == null || fin == null || !fin.isAfter(fechaInicio)) {
            throw new IllegalArgumentException("La hora de fin debe ser posterior a la de inicio.");
        }
        this.estacionDestino = destino;
        this.fechaFin = fin;
        this.distanciaKm = distanciaKm;
        this.costo = costo;
        this.estado = EstadoViaje.FINALIZADO;
    }

    /** Duración en minutos (0 si el viaje sigue en curso). */
    public long getDuracionMinutos() {
        if (fechaFin == null) {
            return 0;
        }
        return Duration.between(fechaInicio, fechaFin).toMinutes();
    }

    public String getCodigo() {
        return codigo;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Bicicleta getBicicleta() {
        return bicicleta;
    }

    public Estacion getEstacionOrigen() {
        return estacionOrigen;
    }

    public Estacion getEstacionDestino() {
        return estacionDestino;
    }

    public LocalDateTime getFechaInicio() {
        return fechaInicio;
    }

    public LocalDateTime getFechaFin() {
        return fechaFin;
    }

    public double getDistanciaKm() {
        return distanciaKm;
    }

    public double getCosto() {
        return costo;
    }

    public EstadoViaje getEstado() {
        return estado;
    }

    @Override
    public String toString() {
        String destino = estacionDestino == null ? "---" : estacionDestino.getCodigo();
        String fin = fechaFin == null ? "en curso" : getDuracionMinutos() + " min";
        return String.format("%-6s %-11s %-7s %s -> %-5s %s  %-9s %5.1f km  $%.2f  %s",
                codigo, usuario.getCedula(), bicicleta.getCodigo(), estacionOrigen.getCodigo(),
                destino, fechaInicio.format(FORMATO), fin, distanciaKm, costo, estado);
    }
}
