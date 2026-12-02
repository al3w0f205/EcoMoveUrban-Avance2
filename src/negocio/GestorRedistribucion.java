package negocio;

import java.io.Serializable;
import java.util.ArrayList;
import modelo.Bicicleta;
import modelo.Estacion;
import modelo.EstadoOcupacion;
import modelo.EstadoOrden;
import modelo.Furgoneta;
import modelo.OrdenTraslado;

/**
 * Módulo 5 - Redistribución Simulada (Responsable: Rosario Rodríguez, María).
 * RF-5.1 furgonetas y órdenes de traslado. RF-5.2 recomendaciones y ejecución validada.
 */
public class GestorRedistribucion implements Serializable {

    /** Las recomendaciones buscan dejar las estaciones cerca del 50 % de ocupación. */
    public static final double OCUPACION_OBJETIVO = 0.5;

    private final ArrayList<Furgoneta> furgonetas = new ArrayList<>();
    private final ArrayList<OrdenTraslado> ordenes = new ArrayList<>();
    private final GestorEstaciones gestorEstaciones;
    private int contadorOrdenes = 0;

    public GestorRedistribucion(GestorEstaciones gestorEstaciones) {
        this.gestorEstaciones = gestorEstaciones;
    }

    // ---------------- RF-5.1: furgonetas ----------------

    public Furgoneta registrarFurgoneta(String placa, int capacidad) throws ReglaNegocioException {
        Furgoneta f = new Furgoneta(placa, capacidad);
        if (buscarSiExiste(f.getPlaca()) != null) {
            throw new ReglaNegocioException("Ya existe una furgoneta con la placa " + f.getPlaca() + ".");
        }
        furgonetas.add(f);
        return f;
    }

    /** Recorre la lista y devuelve la furgoneta con esa placa, o null si no existe. */
    private Furgoneta buscarSiExiste(String placa) {
        if (placa == null) {
            return null;
        }
        for (Furgoneta f : furgonetas) {
            if (f.getPlaca().equalsIgnoreCase(placa.trim())) {
                return f;
            }
        }
        return null;
    }

    /** Ordenamiento burbuja de mayor a menor que mueve juntos la estación y su valor. */
    private void ordenarDescendente(Estacion[] estaciones, int[] valores) {
        for (int i = 0; i < valores.length - 1; i++) {
            for (int j = 0; j < valores.length - 1 - i; j++) {
                if (valores[j] < valores[j + 1]) {
                    int tmpValor = valores[j];
                    valores[j] = valores[j + 1];
                    valores[j + 1] = tmpValor;
                    Estacion tmpEstacion = estaciones[j];
                    estaciones[j] = estaciones[j + 1];
                    estaciones[j + 1] = tmpEstacion;
                }
            }
        }
    }

    public Furgoneta buscarFurgoneta(String placa) throws ReglaNegocioException {
        Furgoneta f = buscarSiExiste(placa);
        if (f == null) {
            throw new ReglaNegocioException("No existe una furgoneta con la placa " + placa + ".");
        }
        return f;
    }

    public void actualizarCapacidadFurgoneta(String placa, int capacidad) throws ReglaNegocioException {
        Furgoneta f = buscarFurgoneta(placa);
        if (!f.isDisponible()) {
            throw new ReglaNegocioException("La furgoneta tiene una orden pendiente; no puede modificarse.");
        }
        f.setCapacidad(capacidad);
    }

    public void eliminarFurgoneta(String placa) throws ReglaNegocioException {
        Furgoneta f = buscarFurgoneta(placa);
        if (!f.isDisponible()) {
            throw new ReglaNegocioException("La furgoneta " + f.getPlaca() + " tiene una orden pendiente.");
        }
        furgonetas.remove(f);
    }

    public ArrayList<Furgoneta> listarFurgonetas() {
        return new ArrayList<>(furgonetas);
    }

    // ---------------- RF-5.1: órdenes ----------------

    public OrdenTraslado crearOrden(String codOrigen, String codDestino, int cantidad, String placa)
            throws ReglaNegocioException {
        return crearOrden(codOrigen, codDestino, cantidad, placa, 0);
    }

    private OrdenTraslado crearOrden(String codOrigen, String codDestino, int cantidad, String placa, int prioridad)
            throws ReglaNegocioException {
        Estacion origen = gestorEstaciones.buscar(codOrigen);
        Estacion destino = gestorEstaciones.buscar(codDestino);
        Furgoneta furgoneta = buscarFurgoneta(placa);
        if (origen == destino) {
            throw new ReglaNegocioException("El origen y el destino deben ser estaciones distintas.");
        }
        if (cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad debe ser mayor que cero.");
        }
        if (!furgoneta.isDisponible()) {
            throw new ReglaNegocioException("La furgoneta " + furgoneta.getPlaca() + " ya está asignada a otra orden.");
        }
        if (cantidad > furgoneta.getCapacidad()) {
            throw new ReglaNegocioException("La cantidad (" + cantidad + ") supera la capacidad de la furgoneta ("
                    + furgoneta.getCapacidad() + ").");
        }
        int libresOrigen = origen.getBicicletasDisponibles().size() - comprometidasSalida(origen);
        if (cantidad > libresOrigen) {
            throw new ReglaNegocioException("La estación " + origen.getCodigo() + " solo tiene "
                    + Math.max(0, libresOrigen) + " bicicleta(s) disponibles para trasladar.");
        }
        int espacioDestino = destino.getEspaciosLibres() - comprometidasEntrada(destino);
        if (cantidad > espacioDestino) {
            throw new ReglaNegocioException("La estación " + destino.getCodigo() + " solo tiene "
                    + Math.max(0, espacioDestino) + " espacio(s) libres.");
        }
        contadorOrdenes++;
        OrdenTraslado orden = new OrdenTraslado(String.format("T%03d", contadorOrdenes),
                origen, destino, cantidad, prioridad);
        orden.asignarFurgoneta(furgoneta);
        furgoneta.setDisponible(false);
        ordenes.add(orden);
        return orden;
    }

    public OrdenTraslado buscarOrden(String codigo) throws ReglaNegocioException {
        for (OrdenTraslado o : ordenes) {
            if (o.getCodigo().equalsIgnoreCase(codigo == null ? "" : codigo.trim())) {
                return o;
            }
        }
        throw new ReglaNegocioException("No existe la orden " + codigo + ".");
    }

    public ArrayList<OrdenTraslado> listarOrdenes() {
        return new ArrayList<>(ordenes);
    }

    public ArrayList<OrdenTraslado> listarPendientes() {
        ArrayList<OrdenTraslado> lista = new ArrayList<>();
        for (OrdenTraslado o : ordenes) {
            if (o.getEstado() == EstadoOrden.PENDIENTE) {
                lista.add(o);
            }
        }
        return lista;
    }

    // ---------------- RF-5.2 ----------------

    /**
     * Compara ocupaciones y sugiere traslados desde estaciones saturadas hacia
     * deficitarias, priorizando los mayores desequilibrios. Las sugerencias no
     * se guardan hasta que el operador las confirma.
     */
    public ArrayList<OrdenTraslado> generarRecomendaciones() throws ReglaNegocioException {
        int capacidadMax = 0;
        for (Furgoneta f : furgonetas) {
            if (f.isDisponible()) {
                capacidadMax = Math.max(capacidadMax, f.getCapacidad());
            }
        }
        if (capacidadMax == 0) {
            throw new ReglaNegocioException("No hay furgonetas libres para generar recomendaciones.");
        }

        // Arreglos paralelos: origenes[i] puede entregar excedente[i]; destinos[j] necesita necesidad[j]
        ArrayList<Estacion> saturadas = gestorEstaciones.listarPorEstado(EstadoOcupacion.SATURADA);
        ArrayList<Estacion> deficitarias = gestorEstaciones.listarPorEstado(EstadoOcupacion.DEFICITARIA);
        Estacion[] origenes = new Estacion[saturadas.size()];
        int[] excedente = new int[saturadas.size()];
        for (int i = 0; i < origenes.length; i++) {
            Estacion e = saturadas.get(i);
            int objetivo = (int) Math.round(e.getCapacidad() * OCUPACION_OBJETIVO);
            int salidasPendientes = comprometidasSalida(e);
            // Las bicicletas ya comprometidas en órdenes pendientes no se pueden ofrecer dos veces
            int sobra = e.getCantidadBicicletas() - salidasPendientes - objetivo;
            int libres = e.getBicicletasDisponibles().size() - salidasPendientes;
            origenes[i] = e;
            excedente[i] = Math.max(0, Math.min(sobra, libres));
        }
        Estacion[] destinos = new Estacion[deficitarias.size()];
        int[] necesidad = new int[deficitarias.size()];
        for (int j = 0; j < destinos.length; j++) {
            Estacion e = deficitarias.get(j);
            int objetivo = (int) Math.round(e.getCapacidad() * OCUPACION_OBJETIVO);
            int falta = objetivo - e.getCantidadBicicletas() - comprometidasEntrada(e);
            int espacio = e.getEspaciosLibres() - comprometidasEntrada(e);
            destinos[j] = e;
            necesidad[j] = Math.max(0, Math.min(falta, espacio));
        }
        // Prioriza los mayores desequilibrios: ordena de mayor a menor
        ordenarDescendente(origenes, excedente);
        ordenarDescendente(destinos, necesidad);

        ArrayList<OrdenTraslado> sugerencias = new ArrayList<>();
        int prioridad = 1;
        for (int i = 0; i < origenes.length; i++) {
            for (int j = 0; j < destinos.length; j++) {
                int cantidad = Math.min(Math.min(excedente[i], necesidad[j]), capacidadMax);
                if (cantidad > 0) {
                    sugerencias.add(new OrdenTraslado(null, origenes[i], destinos[j], cantidad, prioridad));
                    prioridad++;
                    excedente[i] = excedente[i] - cantidad;
                    necesidad[j] = necesidad[j] - cantidad;
                }
            }
        }
        return sugerencias;
    }

    /** Convierte una sugerencia en orden pendiente usando la furgoneta libre más pequeña que alcance. */
    public OrdenTraslado confirmarSugerencia(OrdenTraslado sugerencia) throws ReglaNegocioException {
        Furgoneta elegida = null;
        for (Furgoneta f : furgonetas) {
            if (f.isDisponible() && f.getCapacidad() >= sugerencia.getCantidad()
                    && (elegida == null || f.getCapacidad() < elegida.getCapacidad())) {
                elegida = f;
            }
        }
        if (elegida == null) {
            throw new ReglaNegocioException("No hay una furgoneta libre con capacidad para "
                    + sugerencia.getCantidad() + " bicicletas.");
        }
        return crearOrden(sugerencia.getOrigen().getCodigo(), sugerencia.getDestino().getCodigo(),
                sugerencia.getCantidad(), elegida.getPlaca(), sugerencia.getPrioridad());
    }

    /** Ejecuta la orden validando todo antes de mover cualquier bicicleta. */
    public void ejecutarOrden(String codigo) throws ReglaNegocioException {
        OrdenTraslado orden = buscarOrden(codigo);
        if (orden.getEstado() != EstadoOrden.PENDIENTE) {
            throw new ReglaNegocioException("La orden " + orden.getCodigo() + " ya está " + orden.getEstado() + ".");
        }
        Estacion origen = orden.getOrigen();
        Estacion destino = orden.getDestino();
        if (!gestorEstaciones.existe(origen) || !gestorEstaciones.existe(destino)) {
            throw new ReglaNegocioException("Una de las estaciones de la orden ya no existe. Cancele la orden.");
        }
        ArrayList<Bicicleta> disponibles = origen.getBicicletasDisponibles();
        if (disponibles.size() < orden.getCantidad()) {
            throw new ReglaNegocioException("El origen " + origen.getCodigo() + " ya solo tiene "
                    + disponibles.size() + " bicicleta(s) disponibles.");
        }
        if (destino.getEspaciosLibres() < orden.getCantidad()) {
            throw new ReglaNegocioException("El destino " + destino.getCodigo() + " ya solo tiene "
                    + destino.getEspaciosLibres() + " espacio(s) libres.");
        }
        for (int i = 0; i < orden.getCantidad(); i++) {
            Bicicleta b = disponibles.get(i);
            origen.retirarBicicleta(b);
            destino.agregarBicicleta(b);
        }
        orden.marcarEjecutada();
        orden.getFurgoneta().setDisponible(true);
    }

    public void cancelarOrden(String codigo) throws ReglaNegocioException {
        OrdenTraslado orden = buscarOrden(codigo);
        if (orden.getEstado() != EstadoOrden.PENDIENTE) {
            throw new ReglaNegocioException("La orden " + orden.getCodigo() + " ya está " + orden.getEstado() + ".");
        }
        orden.marcarCancelada();
        orden.getFurgoneta().setDisponible(true);
    }

    private int comprometidasSalida(Estacion e) {
        int total = 0;
        for (OrdenTraslado o : listarPendientes()) {
            if (o.getOrigen() == e) {
                total += o.getCantidad();
            }
        }
        return total;
    }

    private int comprometidasEntrada(Estacion e) {
        int total = 0;
        for (OrdenTraslado o : listarPendientes()) {
            if (o.getDestino() == e) {
                total += o.getCantidad();
            }
        }
        return total;
    }
}
