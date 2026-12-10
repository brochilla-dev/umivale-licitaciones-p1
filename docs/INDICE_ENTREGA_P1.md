# Índice de Entrega Consolidada y Evidencias · Proyecto I (Equipo 4)

**Proyecto:** Proyecto de Informática I (UEV · 2026/2027) · **Reto 3 · UMivale Activa** (Licitaciones Comparables)  
**Equipo 4:** Ignacio · Nicolás · Kike · Pouria · Natanael · Youssef  
**Repositorio GitHub:** `https://github.com/brochilla-dev/umivale-licitaciones-p1` (rama `main`)

---

## 1. Índice de Documentación del Proyecto (Carpeta `PROYECTO I` en Google Drive + Repo)

| Bloque | Documento / Recurso | Ubicación | Estado |
|---|---|---|---|
| **G0 · Comprender** | `Inicio_de_Proyecto_Comprension_del_Reto_G0` y `_SegundaFase` + hojas individuales G0 | Google Drive (`PROYECTO I`) | Cerrado |
| **G1 · Definir** | `Ficha_G1_Product_Goal_y_Alcance_v0_2.docx` + `Tablas_Continuidad_G1_v0_2.docx` | Google Drive (`PROYECTO I`) | Cerrado (actualizado) |
| **G2 · Preparar** | `Ficha_G2_Sprint1_v.2.docx` | Google Drive (`PROYECTO I`) | Cerrado |
| **Sprint 1** | Ficha Sprint 1 + `docs/EVIDENCIAS_SPRINT1.md` | Drive + Repo (`docs/`) | Cerrado |
| **Sprint 2** | `Sprint2_Plan_Equipo4_Licitaciones.docx` + `Review_Sprint2_Equipo_4.docx` | Google Drive (`PROYECTO I`) | Cerrado (03/12) |
| **Análisis de datos v1.3** | `S12_Ficha_Analisis_Impacto_Datos_UMivale.docx` | Google Drive (`PROYECTO I`) | Cerrado (26/11) |
| **Sprint 3 (en curso hasta 17/12)** | Ficha de Sprint 3 (apartado 7 checkpoint; apartado 9 tras defensa del 17/12) | Google Drive (`PROYECTO I`) | En progreso (sin anticipar cierre) |
| **Producto e instrucciones** | `README.md`, código OOP (`src/`) y guía sin IA | Repo GitHub (`main`) | Verificado (`mvn test` 18/18) |

---

## 2. Evidencias de Pruebas con Datos de UMivale (`EvaluacionReferenciasTest`, v1.3)

Todas las pruebas se ejecutan de forma reproducible con `mvn test`. Las etiquetas esperadas (`●●`, `●`, `✗`) nunca forman parte del algoritmo ni de los CSV (`mock.csv`, `corpus_placsp.csv`).

### Métricas globales (con denominador)
- **Suite unitaria total:** **18/18** tests JUnit 5 superados (`0` fallos, `0` errores, `0` omitidos):
  - `CsvLicitacionLoaderTest`: **3/3** (`mock.csv` 20 filas, `corpus_placsp.csv` 41 filas, CSV externo).
  - `SimilitudServiceTest`: **11/11** (ordenación, sinónimos, filtros por tipo y fecha `31/12/2023`–`01/01/2024`, objeto vacío, trampas no-TI).
  - `EvaluacionReferenciasTest`: **4/4** (reglas v1.3 y evaluación completa de 41 casos `R1–R5`).
- **Recuperación de relevantes (`●●`/`●`) en Top 10 (`R1–R5`):** **23/23 (100%)**.
- **Descarte de casos trampa (`✗`) no marcados como relevantes:** **17/18 (94,4%)**.

### Resumen por pliego de referencia (`Fuente | Caso | Esperado | Obtenido | Decisión`)

| Ref. | Pliego de referencia | Fuente | Relevantes en Top 10 | Trampas `✗` descartadas | Decisión y observación |
|---|---|---|---|---|---|
| **R1** | Servicios técnicos especializados CAU (`SER-26-0171-MIC`) | PLACSP-R1 (12 casos) | **9/9** (`1.1`–`1.9`) | **3/3** (`1.10`, `1.11`, `1.12`) | **OK** — No excluye `1.1`/`1.3` por CPV fuera de `72`; `1.11` excluido por Suministros; `1.12` degradado por tamaño (`14x`); `1.10` filtrado por afinidad mínima de objeto. |
| **R2** | Agente escriba IA historia clínica (`SER-26-0041-CUR`) | PLACSP-R2 (7 casos) | **4/4** (`2.1`–`2.4`) | **3/3** (`2.5`, `2.6`, `2.7`) | **OK** — `2.5` degradado por `VE >= 10x`; `2.6` excluido por Suministros; `2.7` descartado por ámbito jurídico ajeno a clínico. |
| **R3** | Diseño interfaz UI y maquetación HTML/CSS (`SER-26-0184-ODP`) | PLACSP-R3 (8 casos) | **4/4** (`3.1`–`3.4`) | **3/4** (`3.6`, `3.7`, `3.8` OK; `3.5` revisable) | **PARCIAL (1 limitación)** — `3.6`/`3.7` descartadas por cartelería/diseño gráfico; `3.8` excluida (`0%`); **`3.5` (`CM/2784/26/UGITJ`)** sigue saliendo relevante porque solo tiene `PBL` (`4.800 €`) sin `VE`, y el motor nunca sustituye `VE` por `PBL`. |
| **R4** | Migración cuadro de mando Power BI (`SER-25-0135-MEI`) | PLACSP-R4 (6 casos) | **2/2** (`4.1`–`4.2`) | **4/4** (`4.3`–`4.6`) | **OK** — `4.3` y `4.4` degradadas por `VE >= 10x`; `4.5` excluida por Obras; `4.6` descartada por contexto de barreras de frenado. |
| **R5** | Cumplimiento Reglamento europeo IA (`SER-26-0347-AJI`) | PLACSP-R5 (8 casos) | **4/4** (`5.1`–`5.4`) | **4/4** (`5.5`–`5.8`) | **OK** — `5.1` (CPV jurídico `85312320`) mantenido relevante; `5.5` descartada (ENS sin IA); `5.6` descartada (suscripción Gartner); `5.7` descartada (desarrollo sin cumplimiento); `5.8` excluida por Suministros. |

---

## 3. Decisiones Técnicas, Aportaciones e Uso Crítico de IA

- **Arquitectura OOP limpia (`model` / `service` / `ui`):** separación estricta entre modelo de dominio (`Licitacion`, `ResultadoBusqueda`), carga y lógica de similitud (`CsvLicitacionLoader`, `SimilitudService`) e interfaz JavaFX (`MainApp`, `Launcher`), sin BD ni scraping en Proyecto I.
- **Aportaciones individuales del equipo:**
  - **Ignacio:** Modelo `Licitacion` y `ResultadoBusqueda` (lotes, fechas ISO/PLACSP, protección de datos ausentes y separación `PBL` vs `VE`).
  - **Nicolás:** Carga y validación CSV (`CsvLicitacionLoader`) compatible con 6, 10 y 12 columnas desde recursos internos y archivos externos.
  - **Kike:** Motor de cálculo `SimilitudService` (pesos, sinónimos TI, regla de `VE` comparable `1/3x–3x` / `>= 10x`, CPV orientativo sin penalización y filtros de contexto).
  - **Pouria y Natanael:** Interfaz JavaFX (`MainApp`, `Launcher`), integración del selector CSV, documentación reproducible (`README.md`, guías) y consolidación de entrega/presentación.
  - **Youssef:** Batería de pruebas JUnit 5 (`CsvLicitacionLoaderTest`, `SimilitudServiceTest`, `EvaluacionReferenciasTest`) y revisión de criterios con los 41 casos de UMivale.
- **Uso crítico de IA:** Utilizada como apoyo puntual para refactorizar JavaFX/Maven, ampliar diccionarios de sinónimos y generar tests de regresión. Todo el código y las reglas fueron revisados en equipo, contrastados con los documentos de UMivale y validados mediante `mvn test` (verificando especialmente que no se introdujeron etiquetas ni datos ficticios).

---

## 4. Limitaciones de Proyecto I y Prioridades para Proyecto II

### Limitaciones conocidas (honestidad técnica)
1. **Caso `3.5` sin `VE` (`CM/2784/26/UGITJ`):** Al no sustituir nunca `VE` por `PBL`, un contrato menor sin `VE` publicado puede puntuar alto si coincide textualmente en el objeto.
2. **Carga manual desde CSV local:** En Proyecto I no existe ingesta automática ni consultas en vivo a la API/feeds de PLACSP, ni lectura/OCR de PDFs de pliegos.
3. **Motor léxico con sinónimos curados:** Depende de reglas y diccionario del dominio TI en español; no emplea aún embeddings semánticos ni análisis automático de solvencia técnica/criterios de adjudicación dentro del PPT/PCAP.

### Prioridades propuestas para Proyecto II
1. **Ingesta automática desde datos abiertos PLACSP** (CODICE / Atom feeds oficiales, sin scraping frágil) + almacenamiento persistente (SQLite/PostgreSQL).
2. **Alerta informativa de umbral de contrato menor / `PBL` orientativo** (sin sustituir al `VE` en el cálculo, solo como aviso visual al técnico cuando falte `VE` y `PBL < 15.000 €`).
3. **Extracción estructurada de pliegos PDF** (duración, lotes, solvencia y criterios de adjudicación) y refinamiento de pesos con histórico validado por UMivale.
