package modelo;

import java.io.Serializable;
import java.util.ArrayList;

/** Ciclista registrado. Mantiene su historial de viajes (asociación 1..* con Viaje). */
public class Usuario implements Serializable {

    private final String cedula;
    private String nombre;
    private String correo;
    private boolean habilitado;
    private final ArrayList<Viaje> viajes;

    public Usuario(String cedula, String nombre, String correo) {
        if (cedula == null || cedula.isBlank()) {
            throw new IllegalArgumentException("La cédula es obligatoria.");
        }
        this.cedula = cedula.trim();
        setNombre(nombre);
        setCorreo(correo);
        this.habilitado = true;
        this.viajes = new ArrayList<>();
    }

    public void agregarViaje(Viaje viaje) {
        if (viaje == null || viaje.getUsuario() != this) {
            throw new IllegalArgumentException("El viaje no pertenece a este usuario.");
        }
        viajes.add(viaje);
    }

    /** Devuelve el viaje en curso o null si no tiene ninguno. */
    public Viaje getViajeActivo() {
        for (Viaje v : viajes) {
            if (v.getEstado() == EstadoViaje.EN_CURSO) {
                return v;
            }
        }
        return null;
    }

    public boolean tieneViajeActivo() {
        return getViajeActivo() != null;
    }

    public ArrayList<Viaje> getViajes() {
        return new ArrayList<>(viajes);
    }

    public String getCedula() {
        return cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        // Debe tener un solo @, texto antes de él y un punto después (ej.: ana@correo.ec)
        boolean valido = false;
        if (correo != null && !correo.contains(" ")) {
            String c = correo.trim();
            int arroba = c.indexOf('@');
            valido = arroba > 0 && arroba == c.lastIndexOf('@')
                    && c.indexOf('.', arroba) > arroba + 1 && !c.endsWith(".");
        }
        if (!valido) {
            throw new IllegalArgumentException("El correo electrónico no tiene un formato válido.");
        }
        this.correo = correo.trim().toLowerCase();
    }

    public boolean isHabilitado() {
        return habilitado;
    }

    public void setHabilitado(boolean habilitado) {
        this.habilitado = habilitado;
    }

    @Override
    public String toString() {
        return String.format("%-11s %-26s %-28s %-11s viajes: %d",
                cedula, nombre, correo, habilitado ? "Habilitado" : "Bloqueado", viajes.size());
    }
}
