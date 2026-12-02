package negocio;

import java.io.Serializable;
import java.util.ArrayList;
import modelo.Estacion;
import modelo.EstadoOcupacion;

/**
 * Módulo 1 - Gestión de Estaciones (Responsable: Figueroa Vásquez, Miguel).
 * RF-1.1 CRUD de estaciones. RF-1.2 cálculo de ocupación, clasificación y alertas.
 */
public class GestorEstaciones implements Serializable {

    private final ArrayList<Estacion> estaciones = new ArrayList<>();
    private double umbralDeficit = 20.0;
    private double umbralSaturacion = 80.0;

    // ---------------- RF-1.1 ----------------

    public Estacion registrar(String codigo, String nombre, String sector, int capacidad)
            throws ReglaNegocioException {
        validarCodigo(codigo);
        String clave = codigo.trim().toUpperCase();
        if (buscarSiExiste(clave) != null) {
            throw new ReglaNegocioException("Ya existe una estación con el código " + clave + ".");
        }
        validarCapacidad(capacidad);
        Estacion estacion = new Estacion(clave, nombre, sector, capacidad);
        estaciones.add(estacion);
        return estacion;
    }

    /** Recorre la lista y devuelve la estación con ese código, o null si no existe. */
    private Estacion buscarSiExiste(String codigo) {
        if (codigo == null) {
            return null;
        }
        for (Estacion e : estaciones) {
            if (e.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return e;
            }
        }
        return null;
    }

    public Estacion buscar(String codigo) throws ReglaNegocioException {
        Estacion e = buscarSiExiste(codigo);
        if (e == null) {
            throw new ReglaNegocioException("No existe una estación con el código " + codigo + ".");
        }
        return e;
    }

    public boolean existe(Estacion estacion) {
        return estaciones.contains(estacion);
    }

    public void actualizar(String codigo, String nombre, String sector, int capacidad)
            throws ReglaNegocioException {
        Estacion e = buscar(codigo);
        validarCapacidad(capacidad);
        if (capacidad < e.getCantidadBicicletas()) {
            throw new ReglaNegocioException("La nueva capacidad (" + capacidad
                    + ") es menor a las bicicletas presentes (" + e.getCantidadBicicletas() + ").");
        }
        e.setNombre(nombre);
        e.setSector(sector);
        e.setCapacidad(capacidad);
    }

    public void eliminar(String codigo) throws ReglaNegocioException {
        Estacion e = buscar(codigo);
        if (e.getCantidadBicicletas() > 0) {
            throw new ReglaNegocioException("No se puede eliminar la estación " + e.getCodigo()
                    + ": aún tiene " + e.getCantidadBicicletas() + " bicicleta(s). Trasládelas primero.");
        }
        estaciones.remove(e);
    }

    public ArrayList<Estacion> listar() {
        return new ArrayList<>(estaciones);
    }

    // ---------------- RF-1.2 ----------------

    public EstadoOcupacion clasificar(Estacion e) {
        return e.clasificar(umbralDeficit, umbralSaturacion);
    }

    public ArrayList<Estacion> listarPorEstado(EstadoOcupacion estado) {
        ArrayList<Estacion> lista = new ArrayList<>();
        for (Estacion e : estaciones) {
            if (clasificar(e) == estado) {
                lista.add(e);
            }
        }
        return lista;
    }

    public void configurarUmbrales(double deficit, double saturacion) throws ReglaNegocioException {
        if (deficit < 0 || saturacion > 100 || deficit >= saturacion) {
            throw new ReglaNegocioException(
                    "Umbrales inválidos: se requiere 0 <= déficit < saturación <= 100.");
        }
        this.umbralDeficit = deficit;
        this.umbralSaturacion = saturacion;
    }

    /** Alertas de déficit o saturación para todas las estaciones. */
    public ArrayList<String> generarAlertas() {
        ArrayList<String> alertas = new ArrayList<>();
        for (Estacion e : estaciones) {
            EstadoOcupacion estado = clasificar(e);
            if (estado == EstadoOcupacion.DEFICITARIA) {
                alertas.add(String.format("[DÉFICIT] %s (%s) al %.1f %%: quedan %d bicicleta(s).",
                        e.getCodigo(), e.getNombre(), e.calcularOcupacion(), e.getCantidadBicicletas()));
            } else if (estado == EstadoOcupacion.SATURADA) {
                alertas.add(String.format("[SATURACIÓN] %s (%s) al %.1f %%: solo %d espacio(s) libre(s).",
                        e.getCodigo(), e.getNombre(), e.calcularOcupacion(), e.getEspaciosLibres()));
            }
        }
        return alertas;
    }

    public double getUmbralDeficit() {
        return umbralDeficit;
    }

    public double getUmbralSaturacion() {
        return umbralSaturacion;
    }

    private void validarCodigo(String codigo) throws ReglaNegocioException {
        // Formato: una letra seguida de 1 a 3 dígitos (ej.: E01)
        boolean valido = codigo != null && codigo.trim().length() >= 2 && codigo.trim().length() <= 4
                && Character.isLetter(codigo.trim().charAt(0));
        if (valido) {
            String numeros = codigo.trim().substring(1);
            for (int i = 0; i < numeros.length(); i++) {
                if (!Character.isDigit(numeros.charAt(i))) {
                    valido = false;
                }
            }
        }
        if (!valido) {
            throw new ReglaNegocioException("Código de estación inválido. Use una letra y números (ej.: E01).");
        }
    }

    private void validarCapacidad(int capacidad) throws ReglaNegocioException {
        if (capacidad <= 0 || capacidad > 100) {
            throw new ReglaNegocioException("La capacidad debe ser un entero entre 1 y 100.");
        }
    }
}
