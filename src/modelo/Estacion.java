package modelo;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * Estación de bicicletas compartidas. Agrupa las bicicletas estacionadas
 * (agregación con Bicicleta) y calcula su ocupación.
 */
public class Estacion implements Serializable {

    private final String codigo;
    private String nombre;
    private String sector;
    private int capacidad;
    private final ArrayList<Bicicleta> bicicletas;

    public Estacion(String codigo, String nombre, String sector, int capacidad) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código de la estación es obligatorio.");
        }
        this.codigo = codigo.trim().toUpperCase();
        this.bicicletas = new ArrayList<>();
        setNombre(nombre);
        setSector(sector);
        setCapacidad(capacidad);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la estación es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        if (sector == null || sector.isBlank()) {
            throw new IllegalArgumentException("El sector de la estación es obligatorio.");
        }
        this.sector = sector.trim();
    }

    public int getCapacidad() {
        return capacidad;
    }

    /** La capacidad debe ser positiva y no puede quedar por debajo de las bicicletas presentes. */
    public void setCapacidad(int capacidad) {
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser un entero positivo.");
        }
        if (capacidad < bicicletas.size()) {
            throw new IllegalArgumentException("La capacidad (" + capacidad
                    + ") no puede ser menor a las bicicletas presentes (" + bicicletas.size() + ").");
        }
        this.capacidad = capacidad;
    }

    /** Vista de solo lectura: únicamente la estación modifica su lista (encapsulamiento). */
    public ArrayList<Bicicleta> getBicicletas() {
        return new ArrayList<>(bicicletas);
    }

    public int getCantidadBicicletas() {
        return bicicletas.size();
    }

    public int getEspaciosLibres() {
        return capacidad - bicicletas.size();
    }

    public boolean tieneEspacio() {
        return getEspaciosLibres() > 0;
    }

    /** Bicicletas que cumplen todas las condiciones para prestarse (estado y batería). */
    public ArrayList<Bicicleta> getBicicletasPrestables() {
        ArrayList<Bicicleta> lista = new ArrayList<>();
        for (Bicicleta b : bicicletas) {
            if (b.puedePrestarse()) {
                lista.add(b);
            }
        }
        return lista;
    }

    /** Bicicletas en estado Disponible (se pueden trasladar aunque tengan batería baja). */
    public ArrayList<Bicicleta> getBicicletasDisponibles() {
        ArrayList<Bicicleta> lista = new ArrayList<>();
        for (Bicicleta b : bicicletas) {
            if (b.getEstado() == EstadoBicicleta.DISPONIBLE) {
                lista.add(b);
            }
        }
        return lista;
    }

    public void agregarBicicleta(Bicicleta bicicleta) {
        if (bicicleta == null) {
            throw new IllegalArgumentException("La bicicleta no puede ser nula.");
        }
        if (bicicletas.contains(bicicleta)) {
            return;
        }
        if (!tieneEspacio()) {
            throw new IllegalStateException("La estación " + codigo + " no tiene espacios libres.");
        }
        bicicletas.add(bicicleta);
        bicicleta.setEstacionActual(this);
    }

    public void retirarBicicleta(Bicicleta bicicleta) {
        if (!bicicletas.remove(bicicleta)) {
            throw new IllegalStateException("La bicicleta " + bicicleta.getCodigo()
                    + " no se encuentra en la estación " + codigo + ".");
        }
        bicicleta.setEstacionActual(null);
    }

    /** RF-1.2: ocupación = (bicicletas presentes / capacidad) x 100. */
    public double calcularOcupacion() {
        return bicicletas.size() * 100.0 / capacidad;
    }

    /** RF-1.2: clasifica la estación según los umbrales recibidos. */
    public EstadoOcupacion clasificar(double umbralDeficit, double umbralSaturacion) {
        double ocupacion = calcularOcupacion();
        if (ocupacion < umbralDeficit) {
            return EstadoOcupacion.DEFICITARIA;
        }
        if (ocupacion > umbralSaturacion) {
            return EstadoOcupacion.SATURADA;
        }
        return EstadoOcupacion.EQUILIBRADA;
    }

    @Override
    public String toString() {
        return String.format("%-6s %-24s %-16s %3d/%-3d (%5.1f %%)",
                codigo, nombre, sector, bicicletas.size(), capacidad, calcularOcupacion());
    }
}
