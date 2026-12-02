package negocio;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import modelo.Bicicleta;
import modelo.BicicletaElectrica;
import modelo.Estacion;
import modelo.EstadoBicicleta;
import modelo.EstadoViaje;
import modelo.Usuario;
import modelo.Viaje;

/**
 * Módulo 3 - Usuarios, Préstamos y Viajes (Responsable: Lema Tapia, Victoria).
 * CRUD de usuarios, RF-3.1 inicio y devolución de bicicletas,
 * RF-3.2 validación del viaje y cálculo de tarifa.
 */
public class GestorPrestamos implements Serializable {

    private final ArrayList<Usuario> usuarios = new ArrayList<>();
    private final ArrayList<Viaje> viajes = new ArrayList<>();
    private final GestorEstaciones gestorEstaciones;
    private final GestorBicicletas gestorBicicletas;
    private int contadorViajes = 0;

    /** Velocidad media máxima creíble de un viaje urbano (km/h); evita datos absurdos. */
    public static final double VELOCIDAD_MAXIMA_KMH = 40.0;

    // Política de tarifa simulada (configurable)
    private double tarifaBase = 0.50;
    private int minutosIncluidos = 45;
    private int minutosPorBloque = 15;
    private double recargoPorBloque = 0.25;

    public GestorPrestamos(GestorEstaciones gestorEstaciones, GestorBicicletas gestorBicicletas) {
        this.gestorEstaciones = gestorEstaciones;
        this.gestorBicicletas = gestorBicicletas;
    }

    // ---------------- CRUD de usuarios ----------------

    public Usuario registrarUsuario(String cedula, String nombre, String correo) throws ReglaNegocioException {
        validarCedula(cedula);
        if (buscarSiExiste(cedula) != null) {
            throw new ReglaNegocioException("Ya existe un usuario con la cédula " + cedula + ".");
        }
        if (!nombreValido(nombre)) {
            throw new ReglaNegocioException("El nombre solo admite letras y espacios (3 a 60 caracteres).");
        }
        Usuario u = new Usuario(cedula, nombre, correo);
        usuarios.add(u);
        return u;
    }

    public Usuario buscarUsuario(String cedula) throws ReglaNegocioException {
        Usuario u = buscarSiExiste(cedula);
        if (u == null) {
            throw new ReglaNegocioException("No existe un usuario con la cédula " + cedula + ".");
        }
        return u;
    }

    public void actualizarUsuario(String cedula, String nombre, String correo) throws ReglaNegocioException {
        Usuario u = buscarUsuario(cedula);
        if (!nombreValido(nombre)) {
            throw new ReglaNegocioException("El nombre solo admite letras y espacios (3 a 60 caracteres).");
        }
        u.setNombre(nombre);
        u.setCorreo(correo);
    }

    public void cambiarHabilitacion(String cedula, boolean habilitado) throws ReglaNegocioException {
        Usuario u = buscarUsuario(cedula);
        if (!habilitado && u.tieneViajeActivo()) {
            throw new ReglaNegocioException("No se puede bloquear a un usuario con un viaje en curso.");
        }
        u.setHabilitado(habilitado);
    }

    public void eliminarUsuario(String cedula) throws ReglaNegocioException {
        Usuario u = buscarUsuario(cedula);
        if (u.tieneViajeActivo()) {
            throw new ReglaNegocioException("No se puede eliminar a un usuario con un viaje en curso.");
        }
        if (!u.getViajes().isEmpty()) {
            throw new ReglaNegocioException("El usuario tiene historial de viajes; bloquéelo en lugar de eliminarlo.");
        }
        usuarios.remove(u);
    }

    public ArrayList<Usuario> listarUsuarios() {
        return new ArrayList<>(usuarios);
    }

    /** Recorre la lista y devuelve el usuario con esa cédula, o null si no existe. */
    private Usuario buscarSiExiste(String cedula) {
        if (cedula == null) {
            return null;
        }
        for (Usuario u : usuarios) {
            if (u.getCedula().equals(cedula.trim())) {
                return u;
            }
        }
        return null;
    }

    /** El nombre solo puede tener letras y espacios, entre 3 y 60 caracteres. */
    private boolean nombreValido(String nombre) {
        if (nombre == null || nombre.trim().length() < 3 || nombre.trim().length() > 60) {
            return false;
        }
        for (int i = 0; i < nombre.length(); i++) {
            char c = nombre.charAt(i);
            if (!Character.isLetter(c) && c != ' ') {
                return false;
            }
        }
        return true;
    }

    /** true si el texto tiene exactamente la cantidad indicada de dígitos. */
    private static boolean soloDigitos(String texto, int cantidad) {
        if (texto == null || texto.trim().length() != cantidad) {
            return false;
        }
        for (int i = 0; i < cantidad; i++) {
            if (!Character.isDigit(texto.trim().charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /** Validación de cédula ecuatoriana (provincia, tercer dígito y dígito verificador módulo 10). */
    public static void validarCedula(String cedula) throws ReglaNegocioException {
        if (!soloDigitos(cedula, 10)) {
            throw new ReglaNegocioException("La cédula debe tener exactamente 10 dígitos numéricos.");
        }
        String c = cedula.trim();
        int provincia = Integer.parseInt(c.substring(0, 2));
        if ((provincia < 1 || provincia > 24) && provincia != 30) {
            throw new ReglaNegocioException("Cédula inválida: código de provincia " + provincia + " inexistente.");
        }
        if (c.charAt(2) - '0' >= 6) {
            throw new ReglaNegocioException("Cédula inválida: el tercer dígito debe ser menor a 6.");
        }
        int suma = 0;
        for (int i = 0; i < 9; i++) {
            int d = (c.charAt(i) - '0') * (i % 2 == 0 ? 2 : 1);
            suma += d > 9 ? d - 9 : d;
        }
        int verificador = (10 - suma % 10) % 10;
        if (verificador != c.charAt(9) - '0') {
            throw new ReglaNegocioException("Cédula inválida: el dígito verificador no coincide.");
        }
    }

    // ---------------- RF-3.1 ----------------

    public Viaje iniciarPrestamo(String cedula, String codigoBicicleta, String codigoEstacion,
                                 LocalDateTime inicio) throws ReglaNegocioException {
        Usuario usuario = buscarUsuario(cedula);
        Estacion origen = gestorEstaciones.buscar(codigoEstacion);
        Bicicleta bici = gestorBicicletas.buscar(codigoBicicleta);

        // RF-3.2: validaciones de la operación
        if (!usuario.isHabilitado()) {
            throw new ReglaNegocioException("El usuario " + usuario.getNombre() + " está bloqueado.");
        }
        Viaje activo = usuario.getViajeActivo();
        if (activo != null) {
            throw new ReglaNegocioException("El usuario ya tiene el viaje " + activo.getCodigo()
                    + " en curso con la bicicleta " + activo.getBicicleta().getCodigo() + ".");
        }
        if (bici.getEstacionActual() != origen) {
            throw new ReglaNegocioException("La bicicleta " + bici.getCodigo() + " no está en la estación "
                    + origen.getCodigo() + " (ubicación: " + bici.getUbicacion() + ").");
        }
        if (bici.getEstado() == EstadoBicicleta.MANTENIMIENTO) {
            throw new ReglaNegocioException("La bicicleta " + bici.getCodigo() + " está bloqueada por mantenimiento.");
        }
        if (bici instanceof BicicletaElectrica e && !e.tieneBateriaSuficiente()) {
            throw new ReglaNegocioException(String.format(
                    "Batería insuficiente (%.0f %%). La bicicleta %s requiere recarga antes de prestarse.",
                    e.getBateria(), e.getCodigo()));
        }
        if (!bici.puedePrestarse()) {
            throw new ReglaNegocioException("La bicicleta " + bici.getCodigo() + " no está disponible.");
        }
        if (inicio == null) {
            throw new ReglaNegocioException("La fecha y hora de inicio son obligatorias.");
        }

        origen.retirarBicicleta(bici);
        bici.setEstado(EstadoBicicleta.EN_USO);
        contadorViajes++;
        Viaje viaje = new Viaje(String.format("V%03d", contadorViajes), usuario, bici, origen, inicio);
        viajes.add(viaje);
        usuario.agregarViaje(viaje);
        return viaje;
    }

    /** Devuelve la bicicleta del viaje activo del usuario en la estación destino. */
    public Viaje finalizarPrestamo(String cedula, String codigoEstacionDestino, long minutos, double distanciaKm)
            throws ReglaNegocioException {
        Usuario usuario = buscarUsuario(cedula);
        Viaje viaje = usuario.getViajeActivo();
        if (viaje == null) {
            throw new ReglaNegocioException("El usuario " + usuario.getNombre() + " no tiene viajes en curso.");
        }
        Estacion destino = gestorEstaciones.buscar(codigoEstacionDestino);
        if (!destino.tieneEspacio()) {
            throw new ReglaNegocioException("La estación " + destino.getCodigo()
                    + " no tiene espacios libres. Devuelva la bicicleta en otra estación.");
        }
        if (minutos <= 0 || minutos > 24 * 60) {
            throw new ReglaNegocioException("La duración debe estar entre 1 y 1440 minutos.");
        }
        if (distanciaKm < 0 || distanciaKm > 150) {
            throw new ReglaNegocioException("La distancia debe estar entre 0 y 150 km.");
        }
        double velocidadMedia = distanciaKm / (minutos / 60.0);
        if (velocidadMedia > VELOCIDAD_MAXIMA_KMH) {
            throw new ReglaNegocioException(String.format(
                    "Velocidad media irreal (%.1f km/h): el máximo admitido es %.0f km/h. Revise duración y distancia.",
                    velocidadMedia, VELOCIDAD_MAXIMA_KMH));
        }
        Bicicleta bici = viaje.getBicicleta();
        if (bici instanceof BicicletaElectrica e && distanciaKm > e.calcularAutonomiaRestante() + 0.01) {
            throw new ReglaNegocioException(String.format(
                    "La distancia (%.1f km) supera la autonomía restante de la bicicleta (%.1f km).",
                    distanciaKm, e.calcularAutonomiaRestante()));
        }

        double costo = calcularTarifa(minutos);
        bici.registrarRecorrido(distanciaKm);
        destino.agregarBicicleta(bici);
        bici.setEstado(EstadoBicicleta.DISPONIBLE);
        viaje.finalizar(destino, viaje.getFechaInicio().plusMinutes(minutos), distanciaKm, costo);
        return viaje;
    }

    // ---------------- RF-3.2 ----------------

    /** Bloques de exceso: cada bloque iniciado después del tiempo incluido cuenta completo. */
    public long calcularBloquesExceso(long minutos) {
        if (minutos <= minutosIncluidos) {
            return 0;
        }
        long exceso = minutos - minutosIncluidos;
        return (exceso + minutosPorBloque - 1) / minutosPorBloque;
    }

    /** costo = tarifa base + bloques de exceso x recargo por bloque. */
    public double calcularTarifa(long minutos) {
        return tarifaBase + calcularBloquesExceso(minutos) * recargoPorBloque;
    }

    public void configurarTarifa(double base, int incluidos, int bloque, double recargo)
            throws ReglaNegocioException {
        if (base < 0 || recargo < 0 || incluidos < 0 || bloque <= 0) {
            throw new ReglaNegocioException("Parámetros de tarifa inválidos (no se admiten negativos y el bloque debe ser > 0).");
        }
        this.tarifaBase = base;
        this.minutosIncluidos = incluidos;
        this.minutosPorBloque = bloque;
        this.recargoPorBloque = recargo;
    }

    public ArrayList<Viaje> listarViajes() {
        return new ArrayList<>(viajes);
    }

    public ArrayList<Viaje> listarViajesEnCurso() {
        ArrayList<Viaje> lista = new ArrayList<>();
        for (Viaje v : viajes) {
            if (v.getEstado() == EstadoViaje.EN_CURSO) {
                lista.add(v);
            }
        }
        return lista;
    }

    public double getTarifaBase() {
        return tarifaBase;
    }

    public int getMinutosIncluidos() {
        return minutosIncluidos;
    }

    public int getMinutosPorBloque() {
        return minutosPorBloque;
    }

    public double getRecargoPorBloque() {
        return recargoPorBloque;
    }
}
