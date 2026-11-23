# Sistema de Gestión Académica y Planificación

Proyecto Final de **Programación III (Estructuras de Datos)**
Docente: Ing. Jhon Haide Cano Beltran MSc.
**Autor:** Jordy renteria de la cruz

Sistema de consola en **Java 17** para administrar estudiantes, materias (con pre-requisitos y cola de espera), horarios de aulas, rutas entre edificios del campus, notas y reportes académicos, con deshacer/rehacer y procesamiento masivo de inscripciones desde un archivo CSV. Los datos viven en memoria.

## Requisitos

- Java 17 o superior (`java -version`)

## Compilar y ejecutar

Desde la carpeta raíz del proyecto:

```bash
javac -d bin $(find src -name "*.java")
java -cp bin Main
```

> Ejecutar siempre desde la raíz: la ruta del CSV (`datos/inscripciones.csv`) es relativa a ese lugar.

## Prueba rápida

1. Escribe `0` para abrir el menú de configuración.
2. Escribe `9` (*Cargar datos de ejemplo*) y luego `0` para volver.
3. Usa cualquier opción del menú, por ejemplo `17` con el ID `2024001` para ver el reporte de Ana María Gómez, o `15` con origen `Ingenieria` y destino `Rectoria` para la ruta más corta (330 metros).

La guía completa de cada opción está en el manual de usuario (`docs/Manual_de_Usuario.pdf`).

## Estructura del proyecto

```
.
├── src/
│   ├── Main.java            Menú interactivo (única clase con main)
│   ├── modelo/              Persona, Estudiante, Profesor, Facultad, Materia, Aula,
│   │                        Operacion (+ 5 hijas), SistemaAcademico, NavegadorReportes,
│   │                        ReporteAcademico, SolicitudInscripcion, ResumenBatch
│   ├── estructuras/         Nodo, ListaEnlazada, Pila, Cola, MatrizHorario, GrafoEdificios
│   ├── excepciones/         10 excepciones propias
│   └── util/                LectorCSV, ConsolaUtil
├── datos/
│   └── inscripciones.csv    Archivo de prueba para el procesamiento por lotes
└── docs/                    UML, manual de usuario y justificación de estructuras
```

## Estructuras de datos utilizadas

| Estructura | Dónde se usa | Implementación |
|---|---|---|
| Matriz `boolean[7][24]` | Disponibilidad horaria de cada aula | Arreglo nativo |
| Matriz `int[N][N]` | Distancias entre edificios (base de Dijkstra) | Arreglo nativo |
| Arreglo `Double[10][20]` | Notas por semestre y materia del estudiante | Arreglo nativo |
| Arreglo `Facultad[5]` | Lista fija de facultades | Arreglo nativo |
| Lista enlazada | Pre-requisitos, inscritos e historial de materias | Propia (`ListaEnlazada`) |
| Cola | Cola de espera por materia y procesamiento por lotes | Propia (`Cola`) |
| Pila | Deshacer/rehacer y navegación entre reportes | Propia (`Pila`) |
| `HashMap<String, Estudiante>` | Índice rápido de estudiantes por ID | Java |
| `TreeMap<String, Aula>` | Aulas ordenadas por nombre | Java |

La justificación detallada de cada decisión está en `docs/JUSTIFICACION_ESTRUCTURAS.pdf`.

## Programación orientada a objetos

- **Herencia:** `Persona` (abstracta) → `Estudiante` y `Profesor`. `Operacion` (abstracta) → `OperacionInscribir`, `OperacionCancelar`, `OperacionCambiarHorario`, `OperacionRegistrarNota` y `OperacionEliminarEstudiante`.
- **Polimorfismo:** sobrescritura de `mostrarInformacion()` en las hijas de `Persona`; `ejecutar()` y `deshacer()` en las hijas de `Operacion`; sobrecarga en los constructores de `Estudiante`.
- **Encapsulamiento:** atributos privados y acceso mediante métodos públicos.

## Funcionalidades

- **Estudiantes:** registrar, buscar por ID, listar y eliminar (deshacible).
- **Materias:** crear, pre-requisitos, inscripción validada, cola de espera con asignación automática al liberar un cupo.
- **Horarios:** reservar, liberar y consultar disponibilidad por aula, sin choques.
- **Rutas:** conexiones entre edificios y ruta más corta con Dijkstra.
- **Reportes:** notas por semestre, promedio por semestre, promedio acumulado, materias reprobadas (nota menor a 3.0) y navegador atrás/adelante.
- **Deshacer/rehacer:** inscribir, cancelar, cambiar horario, registrar nota y eliminar estudiante.
- **Lotes:** lectura de un CSV (`idEstudiante,codigoMateria`), procesamiento en orden y resumen final.

## Excepciones propias

`PreRequisitoNoAprobadoException`, `HorarioConflictivoException`, `CupoLlenoException`, `EstudianteNoEncontradoException`, `MateriaNoEncontradaException`, `AulaNoEncontradaException`, `ColaDeEsperaVaciaException`, `PilaDeshacerVaciaException`, `PilaRehacerVaciaException` y `ArchivoInvalidoException`.

## Documentación

| Archivo | Contenido |
|---|---|
| `docs/UML_Diagrama_de_Clases.pdf` | Diagrama de clases UML |
| `docs/Manual_de_Usuario.pdf` | Manual de usuario |
| `docs/JUSTIFICACION_ESTRUCTURAS.pdf` | Justificación de las estructuras de datos |
