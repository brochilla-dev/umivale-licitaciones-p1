# UMivale · Buscador de Licitaciones Comparables (`umivale-licitaciones-p1`)

Aplicación de escritorio OOP en **Java + JavaFX** desarrollada por el **Equipo 4** (Ignacio, Natanael, Nicolás, Kike, Pouria y Youssef) para el **Reto 3 de UMivale Activa** en la asignatura *Proyecto de Informática I* (Universidad Europea de Valencia, 2026/2027).

## Qué resuelve (Incremento de Proyecto I · Entrega Sprint 3)

Permite introducir una descripción libre de un servicio (y opcionalmente un Valor Estimado `VE`) para obtener un ranking ordenado y justificado de licitaciones comparables desde archivos CSV locales (`mock.csv` con 20 filas de prueba, `corpus_placsp.csv` con 41 licitaciones públicas de PLACSP o cualquier `.csv` cargado con **Cargar CSV...**), aplicando las reglas acordadas con UMivale (v1.3):

- **Filtro obligatorio por tipo de contrato** (`Servicios`, `Suministros`, `Obras` o `Todos`, advirtiendo en `Todos` que no se afirma comparabilidad entre tipos).
- **Horizonte temporal configurable desde la interfaz** (`Desde 2024 (defecto)`, `Desde 2023`, `Desde 2022` o `Todos los años`; admite fechas `YYYY-MM-DD`, `dd/MM/yyyy` y `YYYY`).
- **Valor Estimado (`VE`) opcional sin sustituir por `PBL`:** compara rangos `1/3x–3x` y degrada automáticamente desviaciones `>= 10x` (*fuera de orden de magnitud*).
- **CPV orientativo y multi-CPV:** nunca excluye ni aplica penalización fija por estar fuera de la familia `72`.
- **Descarte de ruido y falsos positivos de contexto:** ignora registros sin objeto, exige afinidad temática mínima y detecta términos ajenos al ámbito técnico/normativo o clínico de la consulta.
- **Transparencia ante datos faltantes y trazabilidad:** los campos ausentes muestran `"Dato no disponible"`, se muestra el enlace oficial PLACSP en la ficha y se detalla en lenguaje claro por qué coincide cada licitación.

## Estructura OOP del proyecto

```text
src/
├── main/
│   ├── java/com/umivale/licitaciones/
│   │   ├── model/
│   │   │   ├── Licitacion.java            # Entidad de dominio (12 cols, PBL vs VE, PLACSP, fechas)
│   │   │   └── ResultadoBusqueda.java     # Resultado con % similitud, relevancia y explicación
│   │   ├── service/
│   │   │   ├── CsvLicitacionLoader.java   # Carga local desde recurso o archivo externo (6/10/12 cols)
│   │   │   └── SimilitudService.java      # Motor de filtrado, puntuación, desempate y explicación
│   │   └── ui/
│   │       ├── Launcher.java              # Punto de entrada auxiliar para lanzar JavaFX desde IDE
│   │       └── MainApp.java               # Ventana JavaFX (selector CSV, VE opcional, tabla y ficha)
│   └── resources/data/
│       ├── mock.csv                       # Muestra local de 20 licitaciones (casos frontera y lotes)
│       └── corpus_placsp.csv              # 41 licitaciones públicas PLACSP (sin etiquetas ni motivos)
└── test/java/com/umivale/licitaciones/service/
    ├── CsvLicitacionLoaderTest.java       # 3 tests JUnit 5 de carga CSV (mock, corpus PLACSP y externo)
    ├── EvaluacionReferenciasTest.java     # 4 tests JUnit 5 sobre los 41 casos R1–R5 (23/23 top 10, 17/18 trampas)
    └── SimilitudServiceTest.java          # 11 tests JUnit 5 de similitud, VE, CPV, fechas y trampas
```

## Requisitos y ejecución desde copia limpia

- **JDK 21** (compilación configurada para Java 17) y **Apache Maven 3.9+**.
- Comprobar el entorno antes de ejecutar:
  ```bash
  java -version
  mvn -version
  ```
- Clonar el repositorio y ejecutar las **18 pruebas unitarias** (JUnit 5):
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

## Documentación de entrega y defensa (Proyecto I)

- [Índice de entrega consolidada y evidencias de Proyecto I](docs/INDICE_ENTREGA_P1.md): checklist de entrega (14/12), métricas con denominador (`23/23` y `17/18`), tabla *Caso / Esperado / Obtenido / Decisión*, aportaciones individuales, trazabilidad IA, limitaciones y continuidad en Proyecto II.
- [Evidencias de cierre de Sprint 1 (Sesión 11)](docs/EVIDENCIAS_SPRINT1.md): Sprint Goal, Sprint Backlog, commits y evidencias de Sprint 1.
- [Guía de defensa del código en lenguaje natural (sin IA)](docs/GUIA_DEFENSA_CODIGO_SIN_IA.md): reparto de la defensa de 35 minutos y explicación sencilla de cada clase para todos los integrantes.
