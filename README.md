# EcoMove Urban

Sistema de gestión, redistribución simulada y mantenimiento preventivo para bicicletas compartidas (simulación en Quito).
Proyecto de **Programación II (ISWZ1103) – UDLA**, Grupo 1.

> Entregable 2: proyecto terminado en **modo consola**. La interfaz gráfica reemplazará el paquete `interfaz` sin cambiar `modelo` ni `negocio`.

## Módulos y responsables

| Módulo | Responsable | Clase de negocio |
|---|---|---|
| M1. Gestión de Estaciones | Figueroa Vásquez, Miguel | `GestorEstaciones` |
| M2. Bicicletas y Autonomía Simulada | Herrera Cujano, Darikson | `GestorBicicletas` |
| M3. Usuarios, Préstamos y Viajes | Lema Tapia, Victoria | `GestorPrestamos` |
| M4. Mantenimiento Preventivo | Llerena Viracocha, Alex | `GestorMantenimiento` |
| M5. Redistribución Simulada | Rosario Rodríguez, María | `GestorRedistribucion` |
| M6. Estadísticas y Alertas (reglas de alerta) | Ye Cao, Félix | `GestorEstadisticas` |

## Estructura

```
src/
  modelo/    entidades del problema (Estacion, Bicicleta, BicicletaElectrica, Usuario, Viaje, ...)
  negocio/   reglas de negocio: un gestor por módulo + SistemaEcoMove, Persistencia, DatosIniciales
  interfaz/  menús de consola (Main, Consola, MenuBase y un menú por módulo)
docs/
  Grupo1_Entregable2_EcoMoveUrban.docx / .pdf   documentación (puntos 1 a 7)
  uml/EcoMoveUrban.asta                          modelo UML en Astah + imágenes PNG
  uml/generador/UmlGenerador.java                regenera el .asta desde el código (API de Astah)
```

## Requisitos

- JDK 21 o superior (el proyecto está configurado con JDK 25).
- IntelliJ IDEA (opcional).

## Ejecución

**IntelliJ IDEA:** abrir la carpeta del proyecto, esperar que indexe y ejecutar `src/interfaz/Main.java`.

**Terminal (desde la carpeta del proyecto):**

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out interfaz.Main
```

Al iniciar se carga `ecomove_datos.dat` si existe; si no, un escenario de demostración (5 estaciones, 20 bicicletas,
4 usuarios, viajes y fallas). Con `java -cp out interfaz.Main --demo` se fuerza el escenario de demostración.
La opción 7 del menú guarda los datos y la 0 guarda y sale.

Cédulas válidas del escenario de demostración: `1710034065`, `1712345675`, `0912345675`, `1803456787`.
