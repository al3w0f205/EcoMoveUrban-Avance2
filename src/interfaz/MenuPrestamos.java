package interfaz;

import java.time.LocalDateTime;
import modelo.Usuario;
import modelo.Viaje;
import negocio.GestorPrestamos;
import negocio.ReglaNegocioException;
import negocio.SistemaEcoMove;

/** Menú del Módulo 3 - Usuarios, Préstamos y Viajes. */
public class MenuPrestamos extends MenuBase {

    public MenuPrestamos(SistemaEcoMove sistema, Consola consola) {
        super(sistema, consola);
    }

    @Override
    protected String getTitulo() {
        return "Módulo 3 - Usuarios, Préstamos y Viajes";
    }

    @Override
    protected String[] getOpciones() {
        return new String[] {
            "Registrar usuario",
            "Listar usuarios",
            "Actualizar usuario",
            "Bloquear / habilitar usuario",
            "Eliminar usuario",
            "Iniciar préstamo (RF-3.1)",
            "Devolver bicicleta y calcular tarifa (RF-3.1 / RF-3.2)",
            "Simular tarifa por duración (RF-3.2)",
            "Listar viajes",
            "Configurar política de tarifa"
        };
    }

    @Override
    protected void ejecutar(int opcion) throws ReglaNegocioException {
        GestorPrestamos g = sistema.getPrestamos();
        switch (opcion) {
            case 1 -> {
                String cedula = consola.leerTexto("Cédula (10 dígitos)");
                String nombre = consola.leerTexto("Nombre completo");
                String correo = consola.leerTexto("Correo electrónico");
                consola.exito("Usuario registrado: " + g.registrarUsuario(cedula, nombre, correo));
            }
            case 2 -> consola.listar("Usuarios", g.listarUsuarios());
            case 3 -> {
                Usuario u = g.buscarUsuario(consola.leerTexto("Cédula"));
                String nombre = consola.leerTextoOpcional("Nuevo nombre", u.getNombre());
                String correo = consola.leerTextoOpcional("Nuevo correo", u.getCorreo());
                g.actualizarUsuario(u.getCedula(), nombre, correo);
                consola.exito("Usuario actualizado: " + u);
            }
            case 4 -> {
                Usuario u = g.buscarUsuario(consola.leerTexto("Cédula"));
                g.cambiarHabilitacion(u.getCedula(), !u.isHabilitado());
                consola.exito("El usuario ahora está " + (u.isHabilitado() ? "habilitado." : "bloqueado."));
            }
            case 5 -> {
                Usuario u = g.buscarUsuario(consola.leerTexto("Cédula"));
                if (consola.confirmar("¿Eliminar a " + u.getNombre() + "?")) {
                    g.eliminarUsuario(u.getCedula());
                    consola.exito("Usuario eliminado.");
                }
            }
            case 6 -> {
                String cedula = consola.leerTexto("Cédula del usuario");
                String estacion = consola.leerTexto("Estación de salida");
                consola.listar("Bicicletas prestables en " + estacion.toUpperCase(),
                        sistema.getEstaciones().buscar(estacion).getBicicletasPrestables());
                String bici = consola.leerTexto("Código de bicicleta");
                Viaje v = g.iniciarPrestamo(cedula, bici, estacion, LocalDateTime.now().withSecond(0).withNano(0));
                consola.exito("Préstamo iniciado: " + v);
            }
            case 7 -> {
                String cedula = consola.leerTexto("Cédula del usuario");
                Viaje activo = g.buscarUsuario(cedula).getViajeActivo();
                if (activo == null) {
                    throw new ReglaNegocioException("El usuario no tiene viajes en curso.");
                }
                consola.info("Viaje en curso: " + activo);
                String destino = consola.leerTexto("Estación de devolución");
                int minutos = consola.leerEntero("Duración simulada en minutos", 1, 1440);
                double km = consola.leerDecimal("Distancia recorrida km", 0, 150);
                Viaje v = g.finalizarPrestamo(cedula, destino, minutos, km);
                consola.exito("Viaje cerrado: " + v);
                mostrarDesglose(g, v.getDuracionMinutos());
            }
            case 8 -> mostrarDesglose(g, consola.leerEntero("Minutos de viaje", 1, 1440));
            case 9 -> consola.listar("Viajes registrados", g.listarViajes());
            case 10 -> {
                double base = consola.leerDecimal("Tarifa base $", 0, 100);
                int incluidos = consola.leerEntero("Minutos incluidos", 0, 600);
                int bloque = consola.leerEntero("Minutos por bloque", 1, 120);
                double recargo = consola.leerDecimal("Recargo por bloque $", 0, 100);
                g.configurarTarifa(base, incluidos, bloque, recargo);
                consola.exito("Política de tarifa actualizada.");
            }
            default -> consola.error("Opción no válida.");
        }
    }

    private void mostrarDesglose(GestorPrestamos g, long minutos) {
        long bloques = g.calcularBloquesExceso(minutos);
        consola.info(String.format("Duración: %d min | Incluidos: %d min | Bloques de %d min iniciados: %d",
                minutos, g.getMinutosIncluidos(), g.getMinutosPorBloque(), bloques));
        consola.info(String.format("Costo = $%.2f + %d x $%.2f = $%.2f",
                g.getTarifaBase(), bloques, g.getRecargoPorBloque(), g.calcularTarifa(minutos)));
    }
}
