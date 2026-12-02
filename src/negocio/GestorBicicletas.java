package negocio;

import java.io.Serializable;
import java.util.ArrayList;
import modelo.Bicicleta;
import modelo.BicicletaConvencional;
import modelo.BicicletaElectrica;
import modelo.Estacion;
import modelo.EstadoBicicleta;

/**
 * Módulo 2 - Gestión de Bicicletas y Autonomía Simulada (Responsable: Herrera Cujano, Darikson).
 * RF-2.1 CRUD y clasificación de bicicletas. RF-2.2 autonomía y validación de batería.
 */
public class GestorBicicletas implements Serializable {

    private final ArrayList<Bicicleta> bicicletas = new ArrayList<>();
    private final GestorEstaciones gestorEstaciones;

    public GestorBicicletas(GestorEstaciones gestorEstaciones) {
        this.gestorEstaciones = gestorEstaciones;
    }

    // ---------------- RF-2.1 ----------------

    public Bicicleta registrarConvencional(String codigo, String modelo, double km, String codigoEstacion)
            throws ReglaNegocioException {
        Estacion estacion = prepararRegistro("BC", codigo, km, codigoEstacion);
        return guardar(new BicicletaConvencional(codigo, modelo, km), estacion);
    }

    public Bicicleta registrarElectrica(String codigo, String modelo, double km, String codigoEstacion,
                                        double bateria, double autonomiaNominal) throws ReglaNegocioException {
        Estacion estacion = prepararRegistro("BE", codigo, km, codigoEstacion);
        return guardar(new BicicletaElectrica(codigo, modelo, km, bateria, autonomiaNominal), estacion);
    }

    private Estacion prepararRegistro(String prefijo, String codigo, double km, String codigoEstacion)
            throws ReglaNegocioException {
        if (!codigoValido(prefijo, codigo)) {
            throw new ReglaNegocioException("Código de bicicleta inválido. Use el formato " + prefijo
                    + "-### (BC = convencional, BE = eléctrica). Ej.: " + prefijo + "-001.");
        }
        if (buscarSiExiste(codigo) != null) {
            throw new ReglaNegocioException("Ya existe una bicicleta con el código " + codigo.toUpperCase() + ".");
        }
        if (km < 0 || km > 100000) {
            throw new ReglaNegocioException("El kilometraje inicial debe estar entre 0 y 100000 km.");
        }
        Estacion estacion = gestorEstaciones.buscar(codigoEstacion);
        if (!estacion.tieneEspacio()) {
            throw new ReglaNegocioException("La estación " + estacion.getCodigo() + " está llena ("
                    + estacion.getCapacidad() + " bicicletas). Elija otra estación.");
        }
        return estacion;
    }

    private Bicicleta guardar(Bicicleta bicicleta, Estacion estacion) {
        estacion.agregarBicicleta(bicicleta);
        bicicletas.add(bicicleta);
        return bicicleta;
    }

    /** El código debe ser el prefijo, un guion y 3 dígitos (ej.: BC-001). */
    private boolean codigoValido(String prefijo, String codigo) {
        if (codigo == null) {
            return false;
        }
        String c = codigo.trim().toUpperCase();
        if (c.length() != 6 || !c.startsWith(prefijo + "-")) {
            return false;
        }
        for (int i = 3; i < 6; i++) {
            if (!Character.isDigit(c.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /** Recorre la lista y devuelve la bicicleta con ese código, o null si no existe. */
    private Bicicleta buscarSiExiste(String codigo) {
        if (codigo == null) {
            return null;
        }
        for (Bicicleta b : bicicletas) {
            if (b.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return b;
            }
        }
        return null;
    }

    public Bicicleta buscar(String codigo) throws ReglaNegocioException {
        Bicicleta b = buscarSiExiste(codigo);
        if (b == null) {
            throw new ReglaNegocioException("No existe una bicicleta con el código " + codigo + ".");
        }
        return b;
    }

    public BicicletaElectrica buscarElectrica(String codigo) throws ReglaNegocioException {
        Bicicleta b = buscar(codigo);
        if (!(b instanceof BicicletaElectrica)) {
            throw new ReglaNegocioException("La bicicleta " + b.getCodigo() + " no es eléctrica.");
        }
        return (BicicletaElectrica) b;
    }

    public void actualizarModelo(String codigo, String modelo) throws ReglaNegocioException {
        buscar(codigo).setModelo(modelo);
    }

    /** Corrige el kilometraje de una bicicleta que no está en uso. */
    public void actualizarKilometraje(String codigo, double km) throws ReglaNegocioException {
        Bicicleta b = buscar(codigo);
        if (b.getEstado() == EstadoBicicleta.EN_USO) {
            throw new ReglaNegocioException("No se puede modificar una bicicleta que está en uso.");
        }
        try {
            b.corregirKilometraje(km);
        } catch (IllegalArgumentException e) {
            throw new ReglaNegocioException(e.getMessage());
        }
    }

    /** Corrige la autonomía nominal de una eléctrica que no está en uso. */
    public void actualizarAutonomiaNominal(String codigo, double autonomiaKm) throws ReglaNegocioException {
        BicicletaElectrica e = buscarElectrica(codigo);
        if (e.getEstado() == EstadoBicicleta.EN_USO) {
            throw new ReglaNegocioException("No se puede modificar una bicicleta que está en uso.");
        }
        try {
            e.setAutonomiaNominalKm(autonomiaKm);
        } catch (IllegalArgumentException ex) {
            throw new ReglaNegocioException(ex.getMessage());
        }
    }

    public void eliminar(String codigo) throws ReglaNegocioException {
        Bicicleta b = buscar(codigo);
        if (b.getEstado() == EstadoBicicleta.EN_USO) {
            throw new ReglaNegocioException("No se puede eliminar la bicicleta " + b.getCodigo()
                    + " porque está en uso.");
        }
        if (b.tieneHistorial()) {
            throw new ReglaNegocioException("La bicicleta " + b.getCodigo()
                    + " tiene viajes o reportes de falla registrados; no se puede eliminar para conservar el historial.");
        }
        if (b.getEstacionActual() != null) {
            b.getEstacionActual().retirarBicicleta(b);
        }
        bicicletas.remove(b);
    }

    public ArrayList<Bicicleta> listar() {
        return new ArrayList<>(bicicletas);
    }

    public ArrayList<Bicicleta> listarPorEstado(EstadoBicicleta estado) {
        ArrayList<Bicicleta> lista = new ArrayList<>();
        for (Bicicleta b : bicicletas) {
            if (b.getEstado() == estado) {
                lista.add(b);
            }
        }
        return lista;
    }

    public ArrayList<Bicicleta> listarPorTipo(boolean electricas) {
        ArrayList<Bicicleta> lista = new ArrayList<>();
        for (Bicicleta b : bicicletas) {
            if ((b instanceof BicicletaElectrica) == electricas) {
                lista.add(b);
            }
        }
        return lista;
    }

    // ---------------- RF-2.2 ----------------

    /** Autonomía estimada en km de una bicicleta eléctrica. */
    public double estimarAutonomia(String codigo) throws ReglaNegocioException {
        return buscarElectrica(codigo).calcularAutonomiaRestante();
    }

    /** Actualiza el nivel de batería (recarga simulada). */
    public void actualizarBateria(String codigo, double nivel) throws ReglaNegocioException {
        if (nivel < 0 || nivel > 100) {
            throw new ReglaNegocioException("La batería debe estar entre 0 % y 100 %.");
        }
        BicicletaElectrica e = buscarElectrica(codigo);
        if (e.getEstado() == EstadoBicicleta.EN_USO) {
            throw new ReglaNegocioException("No se puede recargar una bicicleta que está en uso.");
        }
        e.setBateria(nivel);
    }

    /** Eléctricas con batería igual o menor al umbral (no pueden prestarse). */
    public ArrayList<BicicletaElectrica> listarBateriaBaja() {
        ArrayList<BicicletaElectrica> lista = new ArrayList<>();
        for (Bicicleta b : bicicletas) {
            if (b instanceof BicicletaElectrica e && !e.tieneBateriaSuficiente()) {
                lista.add(e);
            }
        }
        return lista;
    }
}
