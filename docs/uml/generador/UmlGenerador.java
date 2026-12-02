import com.change_vision.jude.api.inf.AstahAPI;
import com.change_vision.jude.api.inf.editor.BasicModelEditor;
import com.change_vision.jude.api.inf.editor.ClassDiagramEditor;
import com.change_vision.jude.api.inf.editor.ModelEditorFactory;
import com.change_vision.jude.api.inf.editor.TransactionManager;
import com.change_vision.jude.api.inf.model.*;
import com.change_vision.jude.api.inf.presentation.INodePresentation;
import com.change_vision.jude.api.inf.presentation.ILinkPresentation;
import com.change_vision.jude.api.inf.project.ProjectAccessor;

import java.awt.geom.Point2D;
import java.io.File;
import java.lang.reflect.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;

/** Genera EcoMoveUrban.asta a partir de las clases compiladas (reflexión) usando la API de Astah. */
public class UmlGenerador {

    static BasicModelEditor bme;
    static ClassDiagramEditor cde;
    static final Map<String, IClass> clases = new LinkedHashMap<>();
    static final Map<String, Class<?>> reflejo = new LinkedHashMap<>();
    static final Set<String> camposAsociacion = new HashSet<>();   // "Clase.campo"
    static final List<Object[]> asociaciones = new ArrayList<>();   // para dibujarlas
    static final List<Object[]> herencias = new ArrayList<>();
    static final List<Object[]> dependencias = new ArrayList<>();

    static final String[] MODELO = {"Estacion", "Bicicleta", "BicicletaConvencional", "BicicletaElectrica",
            "Usuario", "Viaje", "ReporteFalla", "Furgoneta", "OrdenTraslado",
            "ReglaAlerta", "EstadoBicicleta", "EstadoOcupacion", "EstadoViaje", "EstadoOrden", "Severidad",
            "TipoAlerta", "NivelAlerta"};
    static final String[] NEGOCIO = {"SistemaEcoMove", "GestorEstaciones", "GestorBicicletas", "GestorPrestamos",
            "GestorMantenimiento", "GestorRedistribucion", "GestorEstadisticas", "ReglaNegocioException", "Persistencia"};

    public static void main(String[] args) throws Exception {
        File clasesDir = new File(args[0]);
        String salida = args[1];
        fuentes = new File(args[2]);
        ClassLoader cl = new URLClassLoader(new URL[] {clasesDir.toURI().toURL()});
        for (String n : MODELO) reflejo.put(n, cl.loadClass("modelo." + n));
        for (String n : NEGOCIO) reflejo.put(n, cl.loadClass("negocio." + n));

        ProjectAccessor pa = AstahAPI.getAstahAPI().getProjectAccessor();
        pa.create(salida);
        try {
            TransactionManager.beginTransaction();
            bme = ModelEditorFactory.getBasicModelEditor();
            IModel proyecto = pa.getProject();
            IPackage pModelo = bme.createPackage(proyecto, "modelo");
            IPackage pNegocio = bme.createPackage(proyecto, "negocio");
            IPackage pJava = bme.createPackage(proyecto, "java.lang");
            IClass exception = bme.createClass(pJava, "Exception");

            // 1) Elementos
            for (String n : MODELO) crearElemento(pModelo, n);
            for (String n : NEGOCIO) crearElemento(pNegocio, n);

            // 2) Relaciones del dominio (los campos que son asociaciones no se repiten como atributos)
            asociar("Estacion", "bicicletas", "0..*", "Bicicleta", "estacionActual", "0..1", "agregacion");
            asociar("Usuario", "viajes", "0..*", "Viaje", "usuario", "1", "bidireccional");
            asociar("Viaje", "bicicleta", "1", "Bicicleta", null, "0..*", "dirigida");
            asociar("Viaje", "estacionOrigen", "1", "Estacion", null, "0..*", "dirigida");
            asociar("Viaje", "estacionDestino", "0..1", "Estacion", null, "0..*", "dirigida");
            asociar("ReporteFalla", "bicicleta", "1", "Bicicleta", null, "0..*", "dirigida");
            asociar("OrdenTraslado", "origen", "1", "Estacion", null, "0..*", "dirigida");
            asociar("OrdenTraslado", "destino", "1", "Estacion", null, "0..*", "dirigida");
            asociar("OrdenTraslado", "furgoneta", "0..1", "Furgoneta", null, "0..*", "dirigida");
            heredar("BicicletaConvencional", "Bicicleta");
            heredar("BicicletaElectrica", "Bicicleta");

            // 3) Relaciones de negocio
            for (String g : new String[] {"GestorEstaciones", "GestorBicicletas", "GestorPrestamos",
                    "GestorMantenimiento", "GestorRedistribucion", "GestorEstadisticas"}) {
                String rol = g.substring(6, 7).toLowerCase() + g.substring(7);
                asociar("SistemaEcoMove", rol, "1", g, null, "1", "composicion");
            }
            asociar("GestorEstaciones", "estaciones", "0..*", "Estacion", null, "1", "agregacion");
            asociar("GestorBicicletas", "bicicletas", "0..*", "Bicicleta", null, "1", "agregacion");
            asociar("GestorPrestamos", "usuarios", "0..*", "Usuario", null, "1", "agregacion");
            asociar("GestorPrestamos", "viajes", "0..*", "Viaje", null, "1", "agregacion");
            asociar("GestorMantenimiento", "reportes", "0..*", "ReporteFalla", null, "1", "agregacion");
            asociar("GestorRedistribucion", "furgonetas", "0..*", "Furgoneta", null, "1", "agregacion");
            asociar("GestorRedistribucion", "ordenes", "0..*", "OrdenTraslado", null, "1", "agregacion");
            asociar("GestorEstadisticas", "reglas", "0..*", "ReglaAlerta", null, "1", "agregacion");
            asociar("GestorBicicletas", "gestorEstaciones", "1", "GestorEstaciones", null, "0..*", "dirigida");
            asociar("GestorPrestamos", "gestorEstaciones", "1", "GestorEstaciones", null, "0..*", "dirigida");
            asociar("GestorPrestamos", "gestorBicicletas", "1", "GestorBicicletas", null, "0..*", "dirigida");
            asociar("GestorMantenimiento", "gestorBicicletas", "1", "GestorBicicletas", null, "0..*", "dirigida");
            asociar("GestorRedistribucion", "gestorEstaciones", "1", "GestorEstaciones", null, "0..*", "dirigida");
            for (String g : new String[] {"GestorEstaciones", "GestorBicicletas", "GestorPrestamos",
                    "GestorMantenimiento", "GestorRedistribucion"}) {
                String rol = "gestor" + g.substring(6);
                asociar("GestorEstadisticas", rol, "1", g, null, "0..*", "dirigida");
            }
            IGeneralization ge = bme.createGeneralization(clases.get("ReglaNegocioException"), exception, "");
            herencias.add(new Object[] {ge, "ReglaNegocioException", "Exception"});
            IDependency dep = bme.createDependency(clases.get("SistemaEcoMove"), clases.get("Persistencia"), "guarda / carga");
            dependencias.add(new Object[] {dep, "Persistencia", "SistemaEcoMove"});
            clases.put("Exception", exception);

            // 4) Atributos y operaciones (después, para saber qué campos son asociaciones)
            for (String n : reflejo.keySet()) completarMiembros(n);
            TransactionManager.endTransaction();

            // 5) Diagramas
            cde = pa.getDiagramEditorFactory().getClassDiagramEditor();
            TransactionManager.beginTransaction();
            cde.createClassDiagram(pModelo, "1. Modelo de dominio completo (paquete modelo)");
            diagramaDominio();
            TransactionManager.endTransaction();

            TransactionManager.beginTransaction();
            cde.createClassDiagram(pNegocio, "2. Capa de negocio completa (paquete negocio)");
            diagramaNegocio();
            TransactionManager.endTransaction();

            TransactionManager.beginTransaction();
            cde.createClassDiagram(pModelo, "1a. Dominio - estaciones, flota y mantenimiento");
            vistaDominioFlota();
            TransactionManager.endTransaction();

            TransactionManager.beginTransaction();
            cde.createClassDiagram(pModelo, "1b. Dominio - prestamos, redistribucion y alertas");
            vistaDominioOperacion();
            TransactionManager.endTransaction();

            TransactionManager.beginTransaction();
            cde.createClassDiagram(pNegocio, "2a. Negocio - fachada y gestores M1 a M3");
            vistaNegocioM1M3();
            TransactionManager.endTransaction();

            TransactionManager.beginTransaction();
            cde.createClassDiagram(pNegocio, "2b. Negocio - gestores M4 a M6");
            vistaNegocioM4M6();
            TransactionManager.endTransaction();

            TransactionManager.beginTransaction();
            cde.createClassDiagram(proyecto, "0. Vista general (relaciones)");
            diagramaVistaGeneral();
            TransactionManager.endTransaction();
            pa.save();
            System.out.println("Generado: " + salida + " (" + clases.size() + " clases)");
        } catch (Exception e) {
            TransactionManager.abortTransaction();
            throw e;
        } finally {
            pa.close();
        }
    }

    static void crearElemento(IPackage p, String n) throws Exception {
        Class<?> c = reflejo.get(n);
        IClass ic;
        if (c.isEnum()) {
            IEnumeration en = bme.createEnumeration(p, n);
            for (Object k : c.getEnumConstants()) bme.createEnumerationLiteral(en, ((Enum<?>) k).name());
            ic = en;
        } else {
            ic = bme.createClass(p, n);
            if (Modifier.isAbstract(c.getModifiers())) ic.setAbstract(true);
            if (Modifier.isFinal(c.getModifiers())) ic.setLeaf(true);
        }
        clases.put(n, ic);
    }

    static void asociar(String a, String rolEnB, String multB, String b, String rolEnA, String multA, String tipo)
            throws Exception {
        IAssociation as = bme.createAssociation(clases.get(a), clases.get(b), "",
                rolEnA == null ? "" : rolEnA, rolEnB == null ? "" : rolEnB);
        IAttribute[] ends = as.getMemberEnds();
        IAttribute finA = ends[0].getType() == clases.get(a) ? ends[0] : ends[1];
        IAttribute finB = finA == ends[0] ? ends[1] : ends[0];
        finA.setMultiplicityString(multA);
        finB.setMultiplicityString(multB);
        if (rolEnB != null) {
            finB.setVisibility("private");
            camposAsociacion.add(a + "." + rolEnB);
        }
        if (rolEnA != null) {
            finA.setVisibility("private");
            camposAsociacion.add(b + "." + rolEnA);
        }
        switch (tipo) {
            case "agregacion" -> { finA.setAggregation(); finB.setNavigability("Navigable"); }
            case "composicion" -> { finA.setComposite(); finB.setNavigability("Navigable"); }
            case "dirigida" -> finB.setNavigability("Navigable");
            default -> { /* bidireccional: sin flechas */ }
        }
        asociaciones.add(new Object[] {as, a, b, !(a.startsWith("Gestor") && b.startsWith("Gestor")), rolEnB});
    }

    static void heredar(String hija, String padre) throws Exception {
        IGeneralization g = bme.createGeneralization(clases.get(hija), clases.get(padre), "");
        herencias.add(new Object[] {g, hija, padre});
    }

    static String tipo(Type t) {
        String s = t.getTypeName();
        s = s.replaceAll("\\b[a-z_][a-z0-9_]*(\\.[a-z_][a-z0-9_]*)*\\.(?=[A-Z])", "");
        return s.replace("$", ".");
    }

    static String visibilidad(int mod) {
        if (Modifier.isPublic(mod)) return "public";
        if (Modifier.isPrivate(mod)) return "private";
        if (Modifier.isProtected(mod)) return "protected";
        return "package";
    }

    static void completarMiembros(String n) throws Exception {
        Class<?> c = reflejo.get(n);
        IClass ic = clases.get(n);
        for (Field f : c.getDeclaredFields()) {
            if (f.isSynthetic() || f.isEnumConstant() || f.getName().equals("serialVersionUID")) continue;
            if (camposAsociacion.contains(n + "." + f.getName())) continue;
            if (c.isEnum() && f.getName().equals("$VALUES")) continue;
            IAttribute at;
            IClass tipoModelo = clases.get(f.getType().getSimpleName());
            at = tipoModelo != null && f.getGenericType() instanceof Class
                    ? bme.createAttribute(ic, f.getName(), tipoModelo)
                    : bme.createAttribute(ic, f.getName(), tipo(f.getGenericType()));
            at.setVisibility(visibilidad(f.getModifiers()));
            if (Modifier.isStatic(f.getModifiers())) at.setStatic(true);
            if (Modifier.isFinal(f.getModifiers())) at.setChangeable(false);
        }
        if (!c.isEnum()) {
            for (Constructor<?> k : c.getDeclaredConstructors()) {
                if (k.isSynthetic() || Modifier.isPrivate(k.getModifiers())) continue;
                IOperation op = bme.createOperation(ic, n, "");
                op.setVisibility(visibilidad(k.getModifiers()));
                for (Parameter p : k.getParameters()) bme.createParameter(op, p.getName(), tipo(p.getParameterizedType()));
            }
        }
        Method[] metodos = c.getDeclaredMethods();
        Arrays.sort(metodos, Comparator.comparingInt(UmlGenerador::orden));
        for (Method m : metodos) {
            if (m.isSynthetic() || m.isBridge() || m.getName().startsWith("lambda$")) continue;
            if (Modifier.isPrivate(m.getModifiers())) continue;   // los auxiliares privados no se modelan
            if (c.isEnum() && (m.getName().equals("values") || m.getName().equals("valueOf"))) continue;
            IOperation op = bme.createOperation(ic, m.getName(), tipo(m.getGenericReturnType()));
            op.setVisibility(visibilidad(m.getModifiers()));
            if (Modifier.isStatic(m.getModifiers())) op.setStatic(true);
            if (Modifier.isAbstract(m.getModifiers())) op.setAbstract(true);
            for (Parameter p : m.getParameters()) bme.createParameter(op, p.getName(), tipo(p.getParameterizedType()));
        }
    }

    /** Orden estable: el orden de declaración no está garantizado por reflexión; usamos el del código fuente si se puede. */
    static File fuentes;
    static final Map<String, String> textoFuente = new HashMap<>();

    static int orden(Method m) {
        Class<?> c = m.getDeclaringClass();
        String texto = textoFuente.computeIfAbsent(c.getName(), k -> {
            try {
                return java.nio.file.Files.readString(new File(fuentes, k.replace('.', '/') + ".java").toPath());
            } catch (Exception e) {
                return "";
            }
        });
        int i = texto.indexOf(" " + m.getName() + "(");
        return i < 0 ? Integer.MAX_VALUE : i;
    }

    // =====================================================================
    // Dibujo de diagramas: posiciones calculadas con el tamaño real de cada
    // caja, rutas ortogonales para las líneas que cruzarían otras cajas y
    // separación de asociaciones paralelas.
    // =====================================================================

    static final Map<String, INodePresentation> nodos = new LinkedHashMap<>();
    /** Rutas explícitas: clave "A>B" o "A>B:rol" -> puntos intermedios (sin extremos). */
    static final Map<String, Point2D[]> rutas = new HashMap<>();
    /** Posición manual de etiquetas: {nombreX, nombreY, multX, multY} para el extremo destino y el origen. */
    static final Map<String, double[][]> etiquetas = new HashMap<>();
    static boolean compacto = false;
    static boolean vistaGeneral = false;

    /** Clases que en la vista actual se muestran solo con su nombre (su detalle está en otra vista). */
    static final Set<String> resumidos = new HashSet<>();

    static INodePresentation nodo(String n) throws Exception {
        INodePresentation np = cde.createNodePresentation(clases.get(n), new Point2D.Double(0, 0));
        if (compacto || resumidos.contains(n)) {
            np.setProperty("attribute_compartment_visibility", "false");
            np.setProperty("operation_compartment_visibility", "false");
        }
        if (resumidos.contains(n)) {
            np.setProperty("auto_resize", "false");
            np.setWidth(230);
            np.setHeight(46);
        }
        nodos.put(n, np);
        return np;
    }

    /** Inicia una vista parcial: clases completas y clases resumidas. */
    static void iniciarVista(String[] completas, String[] resumidas) throws Exception {
        nodos.clear();
        rutas.clear();
        etiquetas.clear();
        resumidos.clear();
        compacto = false;
        for (String n : resumidas) resumidos.add(n);
        for (String n : completas) nodo(n);
        for (String n : resumidas) nodo(n);
    }

    static void poner(String n, double x, double y) throws Exception {
        nodos.get(n).setLocation(new Point2D.Double(x, y));
    }

    static double W(String n) { return nodos.get(n).getWidth(); }
    static double H(String n) { return nodos.get(n).getHeight(); }
    static double X(String n) { return nodos.get(n).getLocation().getX(); }
    static double Y(String n) { return nodos.get(n).getLocation().getY(); }
    static double R(String n) { return X(n) + W(n); }
    static double B(String n) { return Y(n) + H(n); }
    static double CX(String n) { return X(n) + W(n) / 2; }

    static Point2D p(double x, double y) { return new Point2D.Double(x, y); }

    static void iniciar(boolean esCompacto, String... nombres) throws Exception {
        nodos.clear();
        rutas.clear();
        etiquetas.clear();
        resumidos.clear();
        compacto = esCompacto;
        for (String n : nombres) nodo(n);
    }

    // ---------------------------------------------------------------- 1. dominio
    static void diagramaDominio() throws Exception {
        iniciar(false, "Usuario", "Viaje", "Estacion", "OrdenTraslado", "Furgoneta", "ReporteFalla", "Bicicleta",
                "BicicletaConvencional", "BicicletaElectrica",
                "EstadoBicicleta", "EstadoViaje", "EstadoOrden", "EstadoOcupacion", "Severidad",
                "ReglaAlerta", "TipoAlerta", "NivelAlerta");
        double y1 = 40;
        poner("Usuario", 40, y1);
        poner("Viaje", R("Usuario") + 200, y1);
        poner("Estacion", R("Viaje") + 260, y1);          // hueco amplio: dos asociaciones paralelas
        poner("OrdenTraslado", R("Estacion") + 260, y1);   // hueco amplio: dos asociaciones paralelas
        poner("Furgoneta", R("OrdenTraslado") + 200, y1);

        double fila1 = Math.max(Math.max(B("Viaje"), B("Estacion")), B("Usuario"));
        double y2 = fila1 + 170;
        double ejeBici = (R("Viaje") + X("Estacion")) / 2;   // Bicicleta entre Viaje y Estacion
        poner("Bicicleta", ejeBici - W("Bicicleta") / 2, y2);
        poner("ReporteFalla", X("Bicicleta") - 220 - W("ReporteFalla"), y2);

        double y3 = B("Bicicleta") + 170;
        poner("BicicletaConvencional", ejeBici - 60 - W("BicicletaConvencional"), y3);
        poner("BicicletaElectrica", ejeBici + 60, y3);

        double xe = X("OrdenTraslado");
        poner("EstadoBicicleta", xe, y2);
        poner("EstadoViaje", R("EstadoBicicleta") + 70, y2);
        poner("EstadoOrden", R("EstadoViaje") + 70, y2);
        poner("EstadoOcupacion", xe, y2 + 160);
        poner("Severidad", R("EstadoOcupacion") + 70, y2 + 160);
        poner("ReglaAlerta", xe, y3);
        poner("TipoAlerta", R("ReglaAlerta") + 70, y3);
        poner("NivelAlerta", R("TipoAlerta") + 70, y3);
        enlazar();
    }

    // ---------------------------------------------------------------- vistas parciales (legibles en el PDF)

    /** 1a: estaciones, flota y mantenimiento (M1, M2, M4). */
    static void vistaDominioFlota() throws Exception {
        iniciarVista(new String[] {"ReporteFalla", "Bicicleta", "Estacion", "BicicletaConvencional",
                "BicicletaElectrica", "Severidad", "EstadoBicicleta", "EstadoOcupacion"}, new String[] {});
        poner("ReporteFalla", 40, 40);
        poner("Bicicleta", R("ReporteFalla") + 230, 40);
        poner("Estacion", R("Bicicleta") + 260, 40);
        double y2 = Math.max(B("Estacion"), Math.max(B("Bicicleta"), B("ReporteFalla"))) + 170;
        poner("BicicletaConvencional", CX("Bicicleta") - 60 - W("BicicletaConvencional"), y2);
        poner("BicicletaElectrica", CX("Bicicleta") + 60, y2);
        poner("Severidad", 40, y2);
        poner("EstadoBicicleta", R("Severidad") + 60, y2);
        poner("EstadoOcupacion", R("EstadoBicicleta") + 60, y2);
        enlazar();
    }

    /** 1b: préstamos, redistribución y reglas de alerta (M3, M5, M6). */
    static void vistaDominioOperacion() throws Exception {
        iniciarVista(new String[] {"Viaje", "OrdenTraslado", "Usuario", "Furgoneta", "ReglaAlerta",
                "EstadoViaje", "EstadoOrden", "TipoAlerta", "NivelAlerta"}, new String[] {"Estacion", "Bicicleta"});
        nodos.get("Estacion").setHeight(170);   // alto suficiente para separar origen y destino a cada lado
        poner("Viaje", 40, 40);
        poner("Estacion", R("Viaje") + 280, 40 + (H("Viaje") - H("Estacion")) / 2);
        poner("OrdenTraslado", R("Estacion") + 280, 40);
        double y2 = Math.max(B("Viaje"), B("OrdenTraslado")) + 170;
        poner("Usuario", X("Viaje") + 40, y2);
        poner("Bicicleta", (R("Viaje") + X("Estacion")) / 2 - W("Bicicleta") / 2 + 60, y2 + 60);
        poner("Furgoneta", CX("OrdenTraslado") - W("Furgoneta") / 2, y2);
        double y3 = Math.max(B("Usuario"), B("Furgoneta")) + 140;
        poner("ReglaAlerta", 40, y3);
        poner("TipoAlerta", R("ReglaAlerta") + 80, y3);
        poner("NivelAlerta", R("TipoAlerta") + 60, y3);
        poner("EstadoViaje", R("NivelAlerta") + 60, y3);
        poner("EstadoOrden", R("EstadoViaje") + 60, y3);
        enlazar();
    }

    /** 2a: fachada, persistencia, excepción y gestores M1 a M3. */
    static void vistaNegocioM1M3() throws Exception {
        iniciarVista(new String[] {"Exception", "ReglaNegocioException", "Persistencia", "SistemaEcoMove",
                "GestorBicicletas", "GestorEstaciones", "GestorPrestamos"}, new String[] {});
        double y2 = 340;
        poner("GestorBicicletas", 40, y2);
        poner("GestorEstaciones", R("GestorBicicletas") + 160, y2);
        double hueco = (R("GestorBicicletas") + X("GestorEstaciones")) / 2;
        poner("SistemaEcoMove", hueco - 60, 40);
        poner("Persistencia", X("SistemaEcoMove") - 200 - W("Persistencia"), 40);
        poner("ReglaNegocioException", R("SistemaEcoMove") + 200, 40);
        poner("Exception", R("ReglaNegocioException") + 120, 40);
        double fondo = Math.max(B("GestorBicicletas"), B("GestorEstaciones"));
        poner("GestorPrestamos", hueco - W("GestorPrestamos") / 2, fondo + 170);
        // La composición hacia GestorPrestamos baja por el hueco entre Bicicletas y Estaciones
        rutas.put("SistemaEcoMove>GestorPrestamos:prestamos", new Point2D[] {
                p(hueco, B("SistemaEcoMove")), p(hueco, Y("GestorPrestamos"))});
        enlazar();
    }

    /** 2b: gestores M4 a M6 y sus colaboraciones con los demás gestores (resumidos). */
    static void vistaNegocioM4M6() throws Exception {
        iniciarVista(new String[] {"GestorMantenimiento", "GestorEstadisticas", "GestorRedistribucion"},
                new String[] {"SistemaEcoMove", "GestorBicicletas", "GestorPrestamos", "GestorEstaciones"});
        double y2 = 200;
        poner("GestorMantenimiento", 40, y2);
        poner("GestorEstadisticas", R("GestorMantenimiento") + 220, y2);
        poner("GestorRedistribucion", R("GestorEstadisticas") + 220, y2);
        poner("SistemaEcoMove", CX("GestorEstadisticas") - W("SistemaEcoMove") / 2, 40);
        double fondo = Math.max(B("GestorEstadisticas"), Math.max(B("GestorMantenimiento"), B("GestorRedistribucion")));
        double y3 = fondo + 170;
        poner("GestorBicicletas", (R("GestorMantenimiento") + X("GestorEstadisticas")) / 2 - W("GestorBicicletas") / 2, y3);
        poner("GestorPrestamos", CX("GestorEstadisticas") - W("GestorPrestamos") / 2, y3 + 70);
        poner("GestorEstaciones", (R("GestorEstadisticas") + X("GestorRedistribucion")) / 2 - W("GestorEstaciones") / 2, y3);
        enlazar();
    }

    // ---------------------------------------------------------------- 2. negocio
    static void diagramaNegocio() throws Exception {
        iniciar(false, "Exception", "ReglaNegocioException", "Persistencia", "SistemaEcoMove",
                "GestorMantenimiento", "GestorBicicletas", "GestorEstaciones", "GestorRedistribucion", "GestorPrestamos",
                "GestorEstadisticas");
        double y2 = 380, sep = 140;
        poner("GestorMantenimiento", 40, y2);
        poner("GestorBicicletas", R("GestorMantenimiento") + sep, y2);
        poner("GestorEstaciones", R("GestorBicicletas") + sep, y2);
        poner("GestorRedistribucion", R("GestorEstaciones") + sep, y2);
        poner("GestorPrestamos", R("GestorRedistribucion") + sep, y2);

        // La composición SistemaEcoMove -> GestorEstadisticas baja por el hueco entre Bicicletas y Estaciones
        double ejeHueco = (R("GestorBicicletas") + X("GestorEstaciones")) / 2;
        poner("SistemaEcoMove", ejeHueco - 40, 40);
        poner("Persistencia", X("SistemaEcoMove") - 220 - W("Persistencia"), 40);
        poner("ReglaNegocioException", X("Persistencia") - 220 - W("ReglaNegocioException"), 40);
        poner("Exception", X("ReglaNegocioException") - 140 - W("Exception"), 40);

        double fondoFila2 = 0;
        for (String g : new String[] {"GestorMantenimiento", "GestorBicicletas", "GestorEstaciones",
                "GestorRedistribucion", "GestorPrestamos"}) fondoFila2 = Math.max(fondoFila2, B(g));
        double carril1 = fondoFila2 + 45, carril2 = fondoFila2 + 90;
        poner("GestorEstadisticas", ejeHueco - W("GestorEstadisticas") / 2, fondoFila2 + 200);

        // Rutas: composición vertical por el hueco y dependencias de Préstamos por carriles inferiores
        rutas.put("SistemaEcoMove>GestorEstadisticas:estadisticas", new Point2D[] {
                p(ejeHueco, B("SistemaEcoMove")), p(ejeHueco, Y("GestorEstadisticas"))});
        double xp1 = X("GestorPrestamos") + 70, xp2 = X("GestorPrestamos") + 140;
        double xe = R("GestorEstaciones") - 70, xb = R("GestorBicicletas") - 70;
        rutas.put("GestorPrestamos>GestorEstaciones:gestorEstaciones", new Point2D[] {
                p(xp1, B("GestorPrestamos")), p(xp1, carril1), p(xe, carril1), p(xe, B("GestorEstaciones"))});
        rutas.put("GestorPrestamos>GestorBicicletas:gestorBicicletas", new Point2D[] {
                p(xp2, B("GestorPrestamos")), p(xp2, carril2), p(xb, carril2), p(xb, B("GestorBicicletas"))});
        enlazar();
    }

    // ---------------------------------------------------------------- 0. vista general
    static void diagramaVistaGeneral() throws Exception {
        iniciar(true, "Persistencia", "SistemaEcoMove", "ReglaNegocioException",
                "GestorMantenimiento", "GestorBicicletas", "GestorEstaciones", "GestorPrestamos",
                "GestorRedistribucion", "GestorEstadisticas",
                "ReporteFalla", "Bicicleta", "Estacion", "OrdenTraslado", "Furgoneta",
                "BicicletaConvencional", "BicicletaElectrica", "Viaje", "Usuario", "ReglaAlerta");
        Map<String, double[]> centro = new LinkedHashMap<>();
        // columnas pensadas para que cada entidad quede bajo su gestor y ninguna línea cruce una caja
        centro.put("Persistencia", new double[] {560, 40});
        centro.put("SistemaEcoMove", new double[] {840, 40});
        centro.put("ReglaNegocioException", new double[] {1180, 40});
        centro.put("GestorMantenimiento", new double[] {130, 240});
        centro.put("GestorBicicletas", new double[] {390, 240});
        centro.put("GestorEstaciones", new double[] {770, 240});
        centro.put("GestorPrestamos", new double[] {1030, 240});
        centro.put("GestorRedistribucion", new double[] {1290, 240});
        centro.put("GestorEstadisticas", new double[] {1580, 240});
        centro.put("ReporteFalla", new double[] {130, 460});
        centro.put("Bicicleta", new double[] {390, 460});
        centro.put("Estacion", new double[] {770, 460});
        centro.put("OrdenTraslado", new double[] {1240, 460});
        centro.put("Furgoneta", new double[] {1490, 460});
        centro.put("BicicletaConvencional", new double[] {200, 660});
        centro.put("BicicletaElectrica", new double[] {440, 660});
        centro.put("Viaje", new double[] {900, 660});
        centro.put("Usuario", new double[] {1220, 660});
        centro.put("ReglaAlerta", new double[] {1620, 460});
        // Cajas que reciben varias líneas: más anchas para repartir los puntos de llegada
        for (String n : new String[] {"Viaje", "Usuario", "Estacion", "Bicicleta", "SistemaEcoMove"}) {
            INodePresentation np = nodos.get(n);
            np.setProperty("auto_resize", "false");
            np.setWidth(n.equals("Viaje") ? 170 : n.equals("SistemaEcoMove") ? 240 : 130);
        }
        for (Map.Entry<String, double[]> e : centro.entrySet()) {
            poner(e.getKey(), e.getValue()[0] - W(e.getKey()) / 2, e.getValue()[1]);
        }

        // Todas las asociaciones con ruta explícita: así cada etiqueta se calcula junto a su tramo final
        String sis = "SistemaEcoMove";
        String[] gestores = {"GestorMantenimiento", "GestorBicicletas", "GestorEstaciones", "GestorPrestamos",
                "GestorRedistribucion", "GestorEstadisticas"};
        // Composiciones en "árbol": cada una baja a su propio nivel; los extremos usan el nivel más alto,
        // así ninguna se cruza con otra.
        double[] nivel = {B(sis) + 40, B(sis) + 75, B(sis) + 110, B(sis) + 110, B(sis) + 75, B(sis) + 40};
        for (int i = 0; i < gestores.length; i++) {
            String g = gestores[i];
            String rol = g.substring(6, 7).toLowerCase() + g.substring(7);
            double xs = X(sis) + 12 + i * (W(sis) - 24) / (gestores.length - 1);
            double xg = CX(g) + (g.equals("GestorEstaciones") ? -25 : 0);
            rutas.put(sis + ">" + g + ":" + rol, new Point2D[] {
                    p(xs, B(sis)), p(xs, nivel[i]), p(xg, nivel[i]), p(xg, Y(g))});
        }
        vertical("GestorMantenimiento", "ReporteFalla", "reportes", 0, 0);
        vertical("GestorBicicletas", "Bicicleta", "bicicletas", 0, 0);
        vertical("GestorEstaciones", "Estacion", "estaciones", -25, -25);
        vertical("GestorRedistribucion", "OrdenTraslado", "ordenes", -25, 0);
        vertical("GestorRedistribucion", "Furgoneta", "furgonetas", 25, 0);
        vertical("GestorPrestamos", "Viaje", "viajes", -30, W("Viaje") / 2 - 20);
        vertical("GestorPrestamos", "Usuario", "usuarios", 30, 0);
        vertical("GestorEstadisticas", "ReglaAlerta", "reglas", 0, CX("GestorEstadisticas") - CX("ReglaAlerta"));
        horizontal("ReporteFalla", "Bicicleta", "bicicleta");
        horizontal("Estacion", "Bicicleta", "bicicletas");
        horizontal("OrdenTraslado", "Furgoneta", "furgoneta");
        horizontal("Usuario", "Viaje", "viajes");
        horizontal("OrdenTraslado", "Estacion", "origen");
        // "destino" rodea por arriba para no superponerse con "origen"
        double xo = X("OrdenTraslado") + 14, xd = R("Estacion") - 8, yd = Y("Estacion") - 50;
        rutas.put("OrdenTraslado>Estacion:destino", new Point2D[] {
                p(xo, Y("OrdenTraslado")), p(xo, yd), p(xd, yd), p(xd, Y("Estacion"))});
        // Viaje: cada línea llega por un punto distinto de la caja
        double medioViaje = Y("Viaje") + H("Viaje") / 2, xv = X("Estacion") + 16;
        rutas.put("Viaje>Estacion:estacionDestino", new Point2D[] {
                p(X("Viaje"), medioViaje), p(xv, medioViaje), p(xv, B("Estacion"))});
        double xvo = X("Viaje") + 55, xvb = X("Viaje") + 10;
        double yo = B("Estacion") + 55, yb = B("Estacion") + 85;
        rutas.put("Viaje>Estacion:estacionOrigen", new Point2D[] {
                p(xvo, Y("Viaje")), p(xvo, yo), p(R("Estacion") - 16, yo), p(R("Estacion") - 16, B("Estacion"))});
        rutas.put("Viaje>Bicicleta:bicicleta", new Point2D[] {
                p(xvb, Y("Viaje")), p(xvb, yb), p(R("Bicicleta") - 16, yb), p(R("Bicicleta") - 16, B("Bicicleta"))});
        vistaGeneral = true;
        enlazar();
        vistaGeneral = false;
    }

    /** Línea de a (arriba) hacia b (abajo); dxa/dxb desplazan el punto de salida/llegada. */
    static void vertical(String a, String b, String rol, double dxa, double dxb) {
        rutas.put(a + ">" + b + ":" + rol, new Point2D[] {p(CX(a) + dxa, B(a)), p(CX(b) + dxb, Y(b))});
    }

    /** Línea horizontal entre dos cajas de la misma fila. */
    static void horizontal(String a, String b, String rol) {
        double y = Y(a) + H(a) / 2;
        boolean derecha = X(b) > X(a);
        rutas.put(a + ">" + b + ":" + rol, new Point2D[] {
                p(derecha ? R(a) : X(a), y), p(derecha ? X(b) : R(b), y)});
    }

    // ---------------------------------------------------------------- enlaces
    static void enlazar() throws Exception {
        List<Object[]> dibujar = new ArrayList<>();
        for (Object[] r : asociaciones) {
            if (vistaGeneral && !(Boolean) r[3]) continue;   // vista general: sin dependencias entre gestores
            dibujar.add(new Object[] {r[0], r[1], r[2], r[4]});
        }
        for (Object[] r : herencias) dibujar.add(new Object[] {r[0], r[1], r[2], null});
        for (Object[] r : dependencias) dibujar.add(new Object[] {r[0], r[1], r[2], null});

        // Cuántas líneas directas comparten el mismo par de cajas (para separarlas)
        Map<String, Integer> total = new HashMap<>(), indice = new HashMap<>();
        for (Object[] r : dibujar) {
            String a = (String) r[1], b = (String) r[2];
            if (nodos.containsKey(a) && nodos.containsKey(b) && rutaDe(r) == null) total.merge(par(a, b), 1, Integer::sum);
        }
        for (Object[] r : dibujar) {
            String a = (String) r[1], b = (String) r[2];
            if (!nodos.containsKey(a) || !nodos.containsKey(b)) continue;
            if (resumidos.contains(a) && resumidos.contains(b)) continue;   // esa relación se ve en otra vista
            ILinkPresentation lp = cde.createLinkPresentation((IElement) r[0], nodos.get(a), nodos.get(b));
            Point2D[] ruta = rutaDe(r);
            if (ruta != null) {
                lp.setAllPoints(ruta);
                String clave = r[1] + ">" + r[2] + (r[3] != null ? ":" + r[3] : "");
                if (etiquetas.containsKey(clave)) colocarEtiquetas(lp, nodos.get(b), etiquetas.get(clave));
                else if (r[0] instanceof IAssociation as) autoEtiquetas(lp, as, a, b, ruta);
                continue;
            }
            int n = total.getOrDefault(par(a, b), 1);
            if (n > 1) {
                int i = indice.merge(par(a, b), 1, Integer::sum) - 1;
                double sep = Math.min(H(a), H(b)) < 120 ? 16 : 55;
                desplazar(lp, (i - (n - 1) / 2.0) * sep);
            }
        }
    }

    static String par(String a, String b) {
        return a.compareTo(b) < 0 ? a + "|" + b : b + "|" + a;
    }

    static Point2D[] rutaDe(Object[] r) {
        String clave = r[1] + ">" + r[2];
        if (r[3] != null && rutas.containsKey(clave + ":" + r[3])) return rutas.get(clave + ":" + r[3]);
        return rutas.get(clave);
    }

    /**
     * Mueve el rol y la multiplicidad de cada extremo. Astah llama a los extremos "end_a"/"end_b";
     * se identifica cuál está junto a la caja destino por su distancia actual.
     */
    static void colocarEtiquetas(ILinkPresentation lp, INodePresentation destino, double[][] pos) throws Exception {
        Map<?, ?> props = lp.getProperties();
        double cx = destino.getLocation().getX() + destino.getWidth() / 2;
        double cy = destino.getLocation().getY() + destino.getHeight() / 2;
        double da = distancia(props, "end_a", cx, cy), db = distancia(props, "end_b", cx, cy);
        String finDestino = da <= db ? "end_a" : "end_b", finOrigen = da <= db ? "end_b" : "end_a";
        String[] fines = {finDestino, finOrigen};
        for (int i = 0; i < 2; i++) {
            lp.setProperty(fines[i] + ".name.point.x", String.valueOf(pos[i][0]));
            lp.setProperty(fines[i] + ".name.point.y", String.valueOf(pos[i][1]));
            lp.setProperty(fines[i] + ".multiplicity.point.x", String.valueOf(pos[i][2]));
            lp.setProperty(fines[i] + ".multiplicity.point.y", String.valueOf(pos[i][3]));
        }
    }

    /**
     * Coloca rol y multiplicidad de cada extremo junto al tramo final de la línea:
     * en tramos verticales, multiplicidad a la derecha y rol a la izquierda;
     * en horizontales, multiplicidad arriba y rol abajo. Las coordenadas son el centro del texto.
     */
    static void autoEtiquetas(ILinkPresentation lp, IAssociation as, String a, String b, Point2D[] pts) throws Exception {
        IAttribute[] ends = as.getMemberEnds();
        IAttribute finEnB = ends[0].getType() == clases.get(b) ? ends[0] : ends[1];   // rol que se muestra junto a b
        IAttribute finEnA = finEnB == ends[0] ? ends[1] : ends[0];
        double[][] pos = {
                posicion(pts[pts.length - 1], pts[pts.length - 2], texto(finEnB), multiplicidad(finEnB), CX(b)),
                posicion(pts[0], pts[1], texto(finEnA), multiplicidad(finEnA), CX(a))};
        colocarEtiquetas(lp, nodos.get(b), pos);
    }

    static String texto(IAttribute fin) {
        return fin.getName() == null || fin.getName().isEmpty() ? "" : "- " + fin.getName();
    }

    static String multiplicidad(IAttribute fin) {
        IMultiplicityRange[] m = fin.getMultiplicity();
        if (m.length == 0) return "";
        int lo = m[0].getLower(), hi = m[0].getUpper();
        String s = hi == IMultiplicityRange.UNLIMITED ? "*" : String.valueOf(hi);
        return lo == hi ? s : lo + ".." + s;
    }

    static double[] posicion(Point2D fin, Point2D previo, String nombre, String mult, double centroCaja) {
        double ux = previo.getX() - fin.getX(), uy = previo.getY() - fin.getY();
        double len = Math.max(1, Math.hypot(ux, uy));
        ux /= len;
        uy /= len;
        double anchoN = nombre.length() * 7.4, anchoM = mult.length() * 7.4;
        if (Math.abs(uy) >= Math.abs(ux)) {          // tramo final vertical o casi vertical
            double y = fin.getY() + Math.signum(uy) * 15;
            // Si la línea llega por la mitad derecha de la caja, el rol va a la derecha y la multiplicidad a la izquierda
            double s = fin.getX() > centroCaja + 10 ? 1 : -1;
            return new double[] {fin.getX() + s * (16 + anchoN / 2), y, fin.getX() - s * (12 + anchoM / 2), y};
        }
        double sx = Math.signum(ux);                 // tramo final horizontal
        return new double[] {fin.getX() + sx * (10 + anchoN / 2), fin.getY() + 13,
                fin.getX() + sx * (10 + anchoM / 2), fin.getY() - 11};
    }

    static double distancia(Map<?, ?> props, String fin, double cx, double cy) {
        try {
            double x = Double.parseDouble(String.valueOf(props.get(fin + ".multiplicity.point.x")));
            double y = Double.parseDouble(String.valueOf(props.get(fin + ".multiplicity.point.y")));
            return Math.hypot(x - cx, y - cy);
        } catch (NumberFormatException e) {
            return Double.MAX_VALUE;
        }
    }

    /** Traslada toda la línea en perpendicular para separar asociaciones paralelas. */
    static void desplazar(ILinkPresentation lp, double off) throws Exception {
        Point2D[] pts = lp.getAllPoints();
        Point2D a = pts[0], b = pts[pts.length - 1];
        double dx = b.getX() - a.getX(), dy = b.getY() - a.getY();
        double len = Math.max(1, Math.hypot(dx, dy));
        double ox = -dy / len * off, oy = dx / len * off;
        Point2D[] nuevos = new Point2D[pts.length];
        for (int i = 0; i < pts.length; i++) nuevos[i] = p(pts[i].getX() + ox, pts[i].getY() + oy);
        lp.setAllPoints(nuevos);
    }
}
