# UMivale · Buscador de Licitaciones Comparables (`umivale-licitaciones-p1`)

Aplicación de escritorio OOP en **Java + JavaFX** desarrollada por el **Equipo 4** (Ignacio, Natanael, Nicolás, Kike, Pouria y Youssef) para el **Reto 3 de UMivale Activa** en la asignatura *Proyecto de Informática I* (Universidad Europea de Valencia, 2026/2027).

## Qué resuelve (Incremento de Sprint 2)

Permite introducir una descripción libre de un servicio informático y obtener un ranking ordenado de licitaciones comparables sobre una muestra local (`mock.csv`, 20 licitaciones incluyendo casos frontera y formato PLACSP), aplicando las reglas acordadas con UMivale:

- **Filtro obligatorio por tipo de contrato** (`Servicios`, `Suministros`, `Obras` o `Todos`).
- **Horizonte temporal configurable desde la interfaz** (por defecto desde `2024`, últimos 3 años; admite fechas `YYYY-MM-DD`, `dd/MM/yyyy` y `YYYY`) sin limitación geográfica.
- **Lotes independientes:** cada lote se evalúa y muestra enlazado a su expediente.
- **Cálculo de similitud con pesos orientativos configurables** y diccionario de sinónimos del dominio TI (CAU/SAU, desarrollo, IA, UI/UX, Power BI, ciberseguridad y nube).
- **Transparencia ante datos faltantes:** los campos ausentes muestran `"Dato no disponible"` sin inventar valores, las licitaciones sin objeto no se puntúan y, a igual parecido, las completas aparecen antes.
- **Explicación en lenguaje claro:** separa resultados `Relevante` y `Menos parecida` y detalla en la ficha inferior por qué coincide cada licitación.

## Estructura OOP del proyecto

```text
src/
├── main/
│   ├── java/com/umivale/licitaciones/
│   │   ├── model/
│   │   │   ├── Licitacion.java            # Entidad de dominio (lote, fechas ISO/PLACSP, datos faltantes)
│   │   │   └── ResultadoBusqueda.java     # Resultado con % similitud, relevancia y explicación
│   │   ├── service/
│   │   │   ├── CsvLicitacionLoader.java   # Carga local CSV (compatible con 6 y 10 columnas)
│   │   │   └── SimilitudService.java      # Motor de filtrado, puntuación, desempate y explicación
│   │   └── ui/
│   │       ├── Launcher.java              # Punto de entrada auxiliar para lanzar JavaFX desde IDE
│   │       └── MainApp.java               # Ventana de escritorio JavaFX (sin lógica de negocio)
│   └── resources/data/
│       └── mock.csv                       # Muestra local de 20 licitaciones TI y casos límite
└── test/java/com/umivale/licitaciones/service/
    ├── CsvLicitacionLoaderTest.java       # Pruebas JUnit 5 de carga CSV, lotes, fechas y errores
    └── SimilitudServiceTest.java          # Pruebas JUnit 5 de similitud, sinónimos, filtros y horizonte
```

## Requisitos y ejecución desde copia limpia

- **JDK 21** (compilación configurada para Java 17) y **Apache Maven 3.9+**.
- Comprobar el entorno antes de ejecutar:
  ```bash
  java -version
  mvn -version
  ```
  *(Si `mvn` no se reconoce en Windows, añadir la carpeta `bin` de Maven a la variable de entorno `PATH` y abrir una nueva terminal.)*
- Clonar el repositorio y ejecutar pruebas unitarias (JUnit 5):
  ```bash
  git clone https://github.com/brochilla-dev/umivale-licitaciones-p1.git
  cd umivale-licitaciones-p1
  mvn test
  ```
- Arrancar la aplicación de escritorio JavaFX:
  ```bash
  mvn javafx:run
  ```
  *(Desde un IDE como IntelliJ o VS Code también puede ejecutarse la clase `com.umivale.licitaciones.ui.Launcher`.)*

## Documentación y evidencias de Sprint 1

- [Evidencias de cierre de Sprint 1 (Sesión 11)](docs/EVIDENCIAS_SPRINT1.md): Sprint Goal, Sprint Backlog actualizado, tabla de commits, tabla de pruebas, decisiones, trazas de uso de IA, DoD y guía para Review / Retrospectiva / Sprint 2.
- [Guía de defensa del código en lenguaje natural (sin IA)](docs/GUIA_DEFENSA_CODIGO_SIN_IA.md): explicación de cada clase, reglas implementadas y guía de cambios rápidos en vivo.
