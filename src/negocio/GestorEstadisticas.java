package negocio;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import modelo.Bicicleta;
import modelo.BicicletaElectrica;
import modelo.Estacion;
import modelo.EstadoBicicleta;
import modelo.EstadoViaje;
import modelo.NivelAlerta;
import modelo.ReglaAlerta;
import modelo.TipoAlerta;
import modelo.Usuario;
import modelo.Viaje;

/**
 * Módulo 6 - Estadísticas y Alertas del Sistema (Responsable: Ye Cao, Félix).
 * RF-6.1 CRUD de reglas de alerta, perfil de usuario y panel de indicadores.
 * RF-6.2 estadísticas de uso y evaluación de las reglas para generar alertas priorizadas.
 * No modifica el estado de otros módulos: solo consulta sus datos.
 */
public class GestorEstadisticas implements Serializable {

    private final ArrayList<ReglaAlerta> reglas = new ArrayList<>();
    private int contadorReglas = 0;
    private final GestorEstaciones gestorEstaciones;
    private final GestorBicicletas gestorBicicletas;
    private final GestorPrestamos gestorPrestamos;
    private final GestorMantenimiento gestorMantenimiento;
    private final GestorRedistribucion gestorRedistribucion;

    public GestorEstadisticas(GestorEstaciones ge, GestorBicicletas gb, GestorPrestamos gp,
                              GestorMantenimiento gm, GestorRedistribucion gr) {
        this.gestorEstaciones = ge;
        this.gestorBicicletas = gb;
        this.gestorPrestamos = gp;
        this.gestorMantenimiento = gm;
        this.gestorRedistribucion = gr;
    }

    // ---------------- RF-6.1: CRUD de reglas de alerta ----------------

    public ReglaAlerta crearRegla(String nombre, TipoAlerta tipo, double umbral, NivelAlerta nivel)
            throws ReglaNegocioException {
        validarRegla(nombre, tipo, umbral, nivel, null);
        contadorReglas++;
        ReglaAlerta r = new ReglaAlerta(String.format("A%02d", contadorReglas), nombre, tipo, umbral, nivel);
        reglas.add(r);
        return r;
    }

    /** Recorre la lista y devuelve la regla con ese código, o null si no existe. */
    private ReglaAlerta buscarSiExiste(String codigo) {
        if (codigo == null) {
            return null;
        }
        for (ReglaAlerta r : reglas) {
            if (r.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return r;
            }
        }
        return null;
    }

    public ReglaAlerta buscarRegla(String codigo) throws ReglaNegocioException {
        ReglaAlerta r = buscarSiExiste(codigo);
        if (r == null) {
            throw new ReglaNegocioException("No existe una regla de alerta con el código " + codigo + ".");
        }
        return r;
    }

    public ArrayList<ReglaAlerta> listarReglas() {
        return new ArrayList<>(reglas);
    }

    public void actualizarRegla(String codigo, String nombre, double umbral, NivelAlerta nivel)
            throws ReglaNegocioException {
        ReglaAlerta r = buscarRegla(codigo);
        validarRegla(nombre, r.getTipo(), umbral, nivel, r);
        r.setNombre(nombre);
        r.setUmbral(umbral);
        r.setNivel(nivel);
        r.reiniciarContador();
    }

    /** Activa o desactiva una regla sin perder su configuración. */
    public void cambiarEstadoRegla(String codigo, boolean activa) throws ReglaNegocioException {
        ReglaAlerta r = buscarRegla(codigo);
        if (r.isActiva() == activa) {
            throw new ReglaNegocioException("La regla " + r.getCodigo() + " ya está "
                    + (activa ? "activa." : "inactiva."));
        }
        r.setActiva(activa);
    }

    public void eliminarRegla(String codigo) throws ReglaNegocioException {
        ReglaAlerta r = buscarRegla(codigo);
        if (r.isActiva()) {
            throw new ReglaNegocioException("Desactive la regla " + r.getCodigo() + " antes de eliminarla.");
        }
        reglas.remove(r);
    }

    /** Valida datos y evita dos reglas activas iguales (mismo tipo y mismo umbral). */
    private void validarRegla(String nombre, TipoAlerta tipo, double umbral, NivelAlerta nivel, ReglaAlerta actual)
            throws ReglaNegocioException {
        if (nombre == null || nombre.trim().length() < 3 || nombre.trim().length() > 60) {
            throw new ReglaNegocioException("El nombre de la regla debe tener entre 3 y 60 caracteres.");
        }
        if (tipo == null || nivel == null) {
            throw new ReglaNegocioException("El tipo y el nivel de la alerta son obligatorios.");
        }
        if (umbral < 0 || umbral > 100) {
            throw new ReglaNegocioException("El umbral debe estar entre 0 y 100.");
        }
        for (ReglaAlerta r : reglas) {
            if (r != actual && r.getTipo() == tipo && Math.abs(r.getUmbral() - umbral) < 0.001) {
                throw new ReglaNegocioException("Ya existe la regla " + r.getCodigo()
                        + " con el mismo tipo y umbral.");
            }
        }
    }

    // ---------------- RF-6.1: consultas ----------------

    /** Viajes finalizados de un usuario, opcionalmente filtrados por período (fechas inclusive). */
    public ArrayList<Viaje> historialUsuario(String cedula, LocalDate desde, LocalDate hasta)
            throws ReglaNegocioException {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new ReglaNegocioException("La fecha inicial no puede ser posterior a la final.");
        }
        Usuario u = gestorPrestamos.buscarUsuario(cedula);
        ArrayList<Viaje> lista = new ArrayList<>();
        for (Viaje v : u.getViajes()) {
            LocalDate fecha = v.getFechaInicio().toLocalDate();
            boolean enRango = (desde == null || !fecha.isBefore(desde)) && (hasta == null || !fecha.isAfter(hasta));
            if (enRango) {
                lista.add(v);
            }
        }
        return lista;
    }

    /** Totales de un conjunto de viajes: [cantidad finalizados, minutos, km, gasto]. */
    public double[] totalizar(ArrayList<Viaje> viajes) {
        double cantidad = 0, minutos = 0, km = 0, gasto = 0;
        for (Viaje v : viajes) {
            if (v.getEstado() == EstadoViaje.FINALIZADO) {
                cantidad++;
                minutos += v.getDuracionMinutos();
                km += v.getDistanciaKm();
                gasto += v.getCosto();
            }
        }
        return new double[] {cantidad, minutos, km, gasto};
    }

    public int totalEstaciones() {
        return gestorEstaciones.listar().size();
    }

    public int totalBicicletas() {
        return gestorBicicletas.listar().size();
    }

    public int totalUsuarios() {
        return gestorPrestamos.listarUsuarios().size();
    }

    public int viajesFinalizados() {
        return gestorPrestamos.listarViajes().size() - gestorPrestamos.listarViajesEnCurso().size();
    }

    public int viajesEnCurso() {
        return gestorPrestamos.listarViajesEnCurso().size();
    }

    public int ordenesPendientes() {
        return gestorRedistribucion.listarPendientes().size();
    }

    // ---------------- RF-6.2 ----------------

    /** Cantidad de bicicletas que están en el estado indicado. */
    public int contarPorEstado(EstadoBicicleta estado) {
        int contador = 0;
        for (Bicicleta b : gestorBicicletas.listar()) {
            if (b.getEstado() == estado) {
                contador++;
            }
        }
        return contador;
    }

    /** Proporción (%) de un estado sobre el total de la flota. */
    public double porcentajeEstado(EstadoBicicleta estado) {
        int total = totalBicicletas();
        if (total == 0) {
            return 0;
        }
        return contarPorEstado(estado) * 100.0 / total;
    }

    /** Ocupación promedio de la red de estaciones. */
    public double ocupacionPromedio() {
        ArrayList<Estacion> estaciones = gestorEstaciones.listar();
        if (estaciones.isEmpty()) {
            return 0;
        }
        double suma = 0;
        for (Estacion e : estaciones) {
            suma += e.calcularOcupacion();
        }
        return suma / estaciones.size();
    }

    public double distanciaTotalKm() {
        return totalizar(gestorPrestamos.listarViajes())[2];
    }

    public double ingresosSimulados() {
        return totalizar(gestorPrestamos.listarViajes())[3];
    }

    /** Duración promedio en minutos de los viajes finalizados. */
    public double duracionPromedio() {
        double[] t = totalizar(gestorPrestamos.listarViajes());
        return t[0] == 0 ? 0 : t[1] / t[0];
    }

    /** Estación con más viajes de salida (la más demandada) o null si no hay viajes. */
    public Estacion estacionMasDemandada() {
        Estacion mejor = null;
        int maximo = 0;
        for (Estacion e : gestorEstaciones.listar()) {
            int salidas = 0;
            for (Viaje v : gestorPrestamos.listarViajes()) {
                if (v.getEstacionOrigen() == e) {
                    salidas++;
                }
            }
            if (salidas > maximo) {
                maximo = salidas;
                mejor = e;
            }
        }
        return mejor;
    }

    /**
     * RF-6.2: alertas priorizadas. Las bicicletas bloqueadas por falla crítica siempre se
     * informan primero ([CRÍTICA]); después se evalúa cada regla activa contra los datos
     * vigentes y sus alertas se ordenan por nivel (ALTA, MEDIA, BAJA).
     */
    public ArrayList<String> generarAlertasPriorizadas() {
        return construirAlertas(false);
    }

    /** Igual que {@link #generarAlertasPriorizadas()}, pero además cuenta un disparo por cada regla que se cumple. */
    public ArrayList<String> evaluarAlertas() {
        return construirAlertas(true);
    }

    private ArrayList<String> construirAlertas(boolean registrarDisparos) {
        ArrayList<String> alertas = new ArrayList<>();
        for (Bicicleta b : gestorBicicletas.listarPorEstado(EstadoBicicleta.MANTENIMIENTO)) {
            alertas.add("[CRÍTICA] Bicicleta " + b.getCodigo() + " bloqueada por mantenimiento en "
                    + b.getUbicacion() + ".");
        }
        for (NivelAlerta nivel : NivelAlerta.values()) {
            for (ReglaAlerta r : reglas) {
                if (r.isActiva() && r.getNivel() == nivel) {
                    alertas.addAll(evaluar(r, registrarDisparos));
                }
            }
        }
        return alertas;
    }

    /** Aplica una regla a todas las estaciones o bicicletas que le corresponden. */
    private ArrayList<String> evaluar(ReglaAlerta r, boolean registrarDisparo) {
        ArrayList<String> salida = new ArrayList<>();
        String prefijo = "[" + r.getNivel().toString().toUpperCase() + "] " + r.getCodigo() + " ";
        TipoAlerta tipo = r.getTipo();
        if (tipo == TipoAlerta.OCUPACION_BAJA || tipo == TipoAlerta.OCUPACION_ALTA) {
            for (Estacion e : gestorEstaciones.listar()) {
                if (r.seCumple(e.calcularOcupacion())) {
                    String umbral = tipo.isDebajoDelUmbral() ? "umbral mínimo" : "umbral máximo";
                    salida.add(String.format("%sEstación %s (%s) al %.1f %% (%s %.0f %%).", prefijo,
                            e.getCodigo(), e.getNombre(), e.calcularOcupacion(), umbral, r.getUmbral()));
                }
            }
        } else if (tipo == TipoAlerta.BATERIA_BAJA) {
            for (Bicicleta b : gestorBicicletas.listarPorTipo(true)) {
                BicicletaElectrica e = (BicicletaElectrica) b;
                if (r.seCumple(e.getBateria())) {
                    salida.add(String.format("%sBicicleta %s con batería al %.0f %% (igual o menor a %.0f %%): requiere recarga.",
                            prefijo, e.getCodigo(), e.getBateria(), r.getUmbral()));
                }
            }
        } else if (tipo == TipoAlerta.CONDICION_BAJA) {
            for (Bicicleta b : gestorBicicletas.listar()) {
                double indice = gestorMantenimiento.calcularIndiceCondicion(b);
                if (b.getEstado() != EstadoBicicleta.MANTENIMIENTO && r.seCumple(indice)) {
                    salida.add(String.format("%sBicicleta %s con índice de condición %.1f (mínimo %.0f): revisión preventiva.",
                            prefijo, b.getCodigo(), indice, r.getUmbral()));
                }
            }
        }
        if (registrarDisparo && !salida.isEmpty()) {
            r.registrarDisparo();
        }
        return salida;
    }
}
