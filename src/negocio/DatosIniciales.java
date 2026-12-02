package negocio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import modelo.NivelAlerta;
import modelo.Severidad;
import modelo.TipoAlerta;

/**
 * Carga un escenario de demostración (estaciones de referencia en Quito,
 * flota mixta, usuarios, viajes y una falla crítica). Los datos son simulados.
 */
public class DatosIniciales {

    public static SistemaEcoMove crearEscenarioDemo() {
        SistemaEcoMove s = new SistemaEcoMove();
        try {
            GestorEstaciones ge = s.getEstaciones();
            ge.registrar("E01", "La Carolina", "Iñaquito", 10);
            ge.registrar("E02", "El Ejido", "Centro Norte", 8);
            ge.registrar("E03", "Plaza Foch", "La Mariscal", 6);
            ge.registrar("E04", "Universidad Central", "Belisario Quevedo", 10);
            ge.registrar("E05", "Quitumbe", "Sur", 8);

            GestorBicicletas gb = s.getBicicletas();
            // E01 recibe 9 bicicletas y queda con 10/10 al devolver el primer viaje (saturada)
            gb.registrarConvencional("BC-001", "Urbana 26", 120, "E01");
            gb.registrarConvencional("BC-002", "Urbana 26", 340, "E01");
            gb.registrarConvencional("BC-003", "Urbana 28", 80, "E01");
            gb.registrarConvencional("BC-004", "Urbana 28", 910, "E01");
            gb.registrarElectrica("BE-001", "E-City 500", 450, "E01", 90, 60);
            gb.registrarElectrica("BE-002", "E-City 500", 200, "E01", 75, 60);
            gb.registrarElectrica("BE-003", "E-Trek 700", 60, "E01", 15, 80);
            gb.registrarConvencional("BC-005", "Urbana 26", 30, "E01");
            gb.registrarConvencional("BC-006", "Urbana 26", 55, "E01");
            // E02 equilibrada (4/8)
            gb.registrarConvencional("BC-007", "Plegable", 260, "E02");
            gb.registrarConvencional("BC-008", "Plegable", 140, "E02");
            gb.registrarElectrica("BE-004", "E-City 500", 700, "E02", 55, 60);
            gb.registrarConvencional("BC-009", "Urbana 28", 400, "E02");
            // E03 saturada (6/6)
            gb.registrarConvencional("BC-010", "Urbana 26", 75, "E03");
            gb.registrarConvencional("BC-011", "Urbana 26", 95, "E03");
            gb.registrarElectrica("BE-005", "E-Trek 700", 300, "E03", 100, 80);
            gb.registrarConvencional("BC-012", "Urbana 28", 20, "E03");
            gb.registrarConvencional("BC-013", "Urbana 28", 10, "E03");
            gb.registrarElectrica("BE-006", "E-City 500", 150, "E03", 40, 60);
            // E04 empieza con 1/10 (cierra en 3/10 tras los viajes) y E05 vacía (0/8, deficitaria)
            gb.registrarConvencional("BC-014", "Montaña", 30, "E04");

            GestorPrestamos gp = s.getPrestamos();
            gp.registrarUsuario("1710034065", "Ana Morales", "ana.morales@correo.ec");
            gp.registrarUsuario("1712345675", "Carlos Pérez", "carlos.perez@correo.ec");
            gp.registrarUsuario("0912345675", "Lucía Andrade", "lucia.andrade@correo.ec");
            gp.registrarUsuario("1803456787", "Diego Salazar", "diego.salazar@correo.ec");

            LocalDateTime base = LocalDateTime.now().minusDays(3).withHour(8).withMinute(0).withSecond(0).withNano(0);
            gp.iniciarPrestamo("1710034065", "BC-007", "E02", base);
            gp.finalizarPrestamo("1710034065", "E01", 30, 4.2);   // 30 min: solo tarifa base
            gp.iniciarPrestamo("1712345675", "BE-004", "E02", base.plusHours(2));
            gp.finalizarPrestamo("1712345675", "E04", 70, 9.5);   // 70 min: 2 bloques de exceso
            gp.iniciarPrestamo("0912345675", "BC-010", "E03", base.plusDays(1));
            gp.finalizarPrestamo("0912345675", "E02", 50, 6.0);   // 50 min: 1 bloque
            gp.iniciarPrestamo("1710034065", "BC-011", "E03", base.plusDays(2));
            gp.finalizarPrestamo("1710034065", "E04", 20, 3.1);

            GestorMantenimiento gm = s.getMantenimiento();
            gm.registrarFalla("BC-004", LocalDate.now().minusDays(1), "Frenos", Severidad.CRITICA,
                    "Frenos traseros sin respuesta");
            gm.registrarFalla("BC-002", LocalDate.now(), "Cadena", Severidad.LEVE, "Cadena con ruido");

            GestorRedistribucion gr = s.getRedistribucion();
            gr.registrarFurgoneta("PBA-1234", 6);
            gr.registrarFurgoneta("PBC-5678", 10);

            GestorEstadisticas gs = s.getEstadisticas();
            gs.crearRegla("Estación casi vacía", TipoAlerta.OCUPACION_BAJA, 20, NivelAlerta.ALTA);
            gs.crearRegla("Estación saturada", TipoAlerta.OCUPACION_ALTA, 80, NivelAlerta.ALTA);
            gs.crearRegla("Batería por recargar", TipoAlerta.BATERIA_BAJA, 20, NivelAlerta.MEDIA);
            gs.crearRegla("Revisión preventiva", TipoAlerta.CONDICION_BAJA, 70, NivelAlerta.MEDIA);
        } catch (ReglaNegocioException e) {
            throw new IllegalStateException("Error al cargar el escenario de demostración: " + e.getMessage(), e);
        }
        return s;
    }
}
