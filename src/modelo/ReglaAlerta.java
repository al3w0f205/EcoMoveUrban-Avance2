package modelo;

import java.io.Serializable;

/**
 * Regla configurable que dispara una alerta cuando un indicador cruza un umbral
 * (por ejemplo: "avisar si una estación baja del 15 % de ocupación"). Módulo 6.
 */
public class ReglaAlerta implements Serializable {

    private final String codigo;
    private final TipoAlerta tipo;
    private String nombre;
    private double umbral;
    private NivelAlerta nivel;
    private boolean activa;
    private int vecesDisparada;

    public ReglaAlerta(String codigo, String nombre, TipoAlerta tipo, double umbral, NivelAlerta nivel) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código de la regla es obligatorio.");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de alerta es obligatorio.");
        }
        this.codigo = codigo;
        this.tipo = tipo;
        setNombre(nombre);
        setUmbral(umbral);
        setNivel(nivel);
        this.activa = true;
    }

    /** Evalúa si el valor medido dispara la regla según la dirección del tipo de alerta. */
    public boolean seCumple(double valor) {
        if (!activa) {
            return false;
        }
        return tipo.isDebajoDelUmbral() ? valor < umbral : valor > umbral;
    }

    /** Cuenta un disparo (para saber qué reglas generan más alertas). */
    public void registrarDisparo() {
        vecesDisparada++;
    }

    public void reiniciarContador() {
        vecesDisparada = 0;
    }

    public String getCodigo() {
        return codigo;
    }

    public TipoAlerta getTipo() {
        return tipo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().length() < 3 || nombre.trim().length() > 60) {
            throw new IllegalArgumentException("El nombre de la regla debe tener entre 3 y 60 caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public double getUmbral() {
        return umbral;
    }

    public void setUmbral(double umbral) {
        if (umbral < 0 || umbral > 100) {
            throw new IllegalArgumentException("El umbral debe estar entre 0 y 100.");
        }
        this.umbral = umbral;
    }

    public NivelAlerta getNivel() {
        return nivel;
    }

    public void setNivel(NivelAlerta nivel) {
        if (nivel == null) {
            throw new IllegalArgumentException("El nivel de la alerta es obligatorio.");
        }
        this.nivel = nivel;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public int getVecesDisparada() {
        return vecesDisparada;
    }

    @Override
    public String toString() {
        return String.format("%-4s %-30s %-38s %s %5.1f %-3s  %-5s  %-8s disparos: %d",
                codigo, nombre, tipo, tipo.isDebajoDelUmbral() ? "<" : ">", umbral, tipo.getUnidad(),
                nivel, activa ? "Activa" : "Inactiva", vecesDisparada);
    }
}
