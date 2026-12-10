package com.umivale.licitaciones.service;

import com.umivale.licitaciones.model.Licitacion;
import com.umivale.licitaciones.model.ResultadoBusqueda;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Conjunto de evaluación SEPARADO del algoritmo de producción, basado en los
 * 41 casos de referencia de UMivale (reto3_referencias_y_parecidas.md v1.3).
 *
 * Las etiquetas (●●, ●, ✗) nunca se pasan a SimilitudService; solo se usan en las aserciones.
 */
class EvaluacionReferenciasTest {

    private record CasoEvaluado(String idRef, String gradoEsperado, Licitacion licitacion) {}

    private final SimilitudService service = new SimilitudService();

    private static Licitacion lic(
            String expediente, String objeto, String tipoContrato, String cpv,
            String organismo, String tipoOrg, Double pbl, Double ve,
            Integer duracion, String fecha, String url) {
        return new Licitacion(
                expediente, objeto, "Único", tipoContrato, cpv,
                organismo, tipoOrg, pbl, ve, duracion, fecha, url
        );
    }

    private List<CasoEvaluado> casosR1() {
        return List.of(
                new CasoEvaluado("1.1", "●●", lic("SER-24-0329-MIC", "Servicios técnicos especializados CAU", "Servicios", "50300000", "umivale Activa", "Mutua", 520940.0, 1150000.0, null, "19/09/2024", "https://contrataciondelestado.es/wps/poc?uri=deeplink:detalle_licitacion&idEvl=BEkBDvqSxB1Vq4S9zvaQpQ%3D%3D")),
                new CasoEvaluado("1.2", "●●", lic("N202400239", "Servicio de Atención al Usuario (SAU) de la División de Sistemas de Información", "Servicios", "72500000", "MC Mutual", "Mutua", 300000.0, 1200000.0, null, "24/01/2025", "https://contrataciondelestado.es/FileSystem/servlet/GetDocumentByIdServlet")),
                new CasoEvaluado("1.3", "●●", lic("2026/074/01", "CAU de soporte informático a las personas trabajadoras, con soporte a la infraestructura", "Servicios", "30125100", "Mutualia", "Mutua", 368000.0, 814600.0, null, "10/09/2026", "https://contrataciondelestado.es/wps/poc?uri=deeplink:detalle_licitacion&idEvl=t7KIJa14sJXyoM4us5k4vw%3D%3D")),
                new CasoEvaluado("1.4", "●●", lic("2026Cd800132", "Mantenimiento y soporte técnico de comunicaciones, sistemas y microinformática", "Servicios", "72514200", "Consejo de Seguridad Nuclear", "Administración General", 1440000.0, 2880000.0, null, "02/05/2026", "https://contrataciondelestado.es/wps/poc?uri=deeplink:detalle_licitacion&idEvl=2e4Cou081iYtm4eBPtV6eQ%3D%3D")),
                new CasoEvaluado("1.5", "●●", lic("5242/2025", "Soporte a la atención del usuario TIC 2025–2029", "Servicios", "72610000", "Diputación de Castellón", "Administración General", null, 1660000.0, 60, "2026", "https://contrataciondelestado.es/wps/poc?uri=deeplink:detalle_licitacion&idEvl=2t3mg%2FtoCLCFQ%2FlhRK79lA%3D%3D")),
                new CasoEvaluado("1.6", "●●", lic("22706.26.003", "Atención a usuarios y soporte de sistemas informáticos (2026–2027)", "Servicios", "72514000", "Confederación Hidrográfica del Segura", "Administración General", null, 857379.98, null, "04/03/2026", "https://contrataciondelestado.es/wps/poc?uri=deeplink:detalle_licitacion&idEvl=6VLKGE%2BYwT9rhBlEHQFSKA%3D%3D")),
                new CasoEvaluado("1.7", "●●", lic("A2026/003628", "Centro de Atención a Usuarios (CAU)", "Servicios", "72100000", "Gerencia de Servicios Sociales de Castilla y León", "Administración General", 913605.22, 1830000.0, null, "17/07/2026", "https://contrataciondelestado.es/wps/poc?uri=deeplink:detalle_licitacion&idEvl=Vl384pFfGrPLIx6q1oPaMg%3D%3D")),
                new CasoEvaluado("1.8", "●", lic("121/2024", "Centro de Atención a Usuarios (CAU) de las aplicaciones informáticas", "Servicios", "79342320", "MUFACE", "Previsión Social", null, 660099.52, 24, "2024", "https://contrataciondelestado.es/wps/poc?uri=deeplink:detalle_licitacion&idEvl=KHldPYzNsCWAAM7L03kM8A%3D%3D")),
                new CasoEvaluado("1.9", "●", lic("35370/27", "Soporte técnico a usuarios y mantenimiento del parque informático de usuarios finales", "Servicios", "72514000", "CSIC (Organización Central)", "Administración General", 1150000.0, 2760000.0, null, "08/07/2026", "https://contrataciondelestado.es/wps/poc?uri=deeplink:detalle_licitacion&idEvl=88%2FeukjAN1FSYrkJkLlFdw%3D%3D")),
                new CasoEvaluado("1.10", "✗", lic("SER-26-0058-ODP", "Mantenimiento y desarrollo de aplicaciones y administración y explotación de sistemas", "Servicios", "72000000", "umivale Activa", "Mutua", 2430000.0, 9710000.0, null, "15/05/2026", "https://contrataciondelestado.es/wps/poc?uri=deeplink:detalle_licitacion&idEvl=zB5A0ORwjVfCfVQHDepjGQ%3D%3D")),
                new CasoEvaluado("1.11", "✗", lic("SUM-26-0221-SIST", "Suministro e instalación de servidores para la virtualización del puesto de trabajo y del CAU", "Suministros", "42965000", "umivale Activa", "Mutua", null, 120000.0, null, "29/06/2026", "https://contrataciondelestado.es/wps/poc?uri=deeplink:detalle_licitacion&idEvl=qMqcXoW3MliHCIsjvJ3rhQ%3D%3D")),
                new CasoEvaluado("1.12", "✗", lic("199/2026", "CAU: incidencias TIC de nivel 1 y 2", "Servicios", "50312000", "Sociedad Insular para la Promoción de las Personas con Discapacidad", "Administración Local", 43300.0, 138560.0, null, "23/10/2026", "https://contrataciondelestado.es/wps/poc?uri=deeplink:detalle_licitacion&idEvl=5w72tcucAresNfRW6APEDw%3D%3D"))
        );
    }

    private List<CasoEvaluado> casosR2() {
        return List.of(
                new CasoEvaluado("2.1", "●●", lic("SER-25-0427-CUR", "Agente ESCRIBA de IA generativa para la Historia Clínica (primera convocatoria)", "Servicios", "72212180", "umivale Activa", "Mutua", 138000.0, 165600.0, null, "05/12/2025", "https://contrataciondelestado.es")),
                new CasoEvaluado("2.2", "●●", lic("2026/LIC/0070", "Asistente virtual para la consulta asistencial basado en IA", "Servicios", "72267000", "Egarsat", "Mutua", 47100.0, 66600.0, null, "28/09/2026", "https://contrataciondelestado.es")),
                new CasoEvaluado("2.3", "●●", lic("032-2026-0107", "Asistente virtual para la consulta médica basado en IA, para redactar informes clínicos por dictado de voz", "Servicios", "72267000", "Mutua Universal", "Mutua", 172500.0, 345000.0, null, "08/05/2026", "https://contrataciondelestado.es")),
                new CasoEvaluado("2.4", "●", lic("2026/A/ASC/0533", "Transcripción de la consulta médica con IA y capacidad computacional en Azure OpenAI", "Servicios", "72212900", "MAZ", "Mutua", 151637.56, 609565.07, null, "01/11/2026", "https://contrataciondelestado.es")),
                new CasoEvaluado("2.5", "✗", lic("2026/098/01", "Migración de pantallas de la historia clínica (Plex a Angular) usando herramientas de IA", "Servicios", "72262000", "Mutualia", "Mutua", null, 16500.0, null, "10/11/2026", "https://contrataciondelestado.es")),
                new CasoEvaluado("2.6", "✗", lic("2025000972", "Software de ayuda al diagnóstico con IA para retinografía diabética", "Suministros", "48000000", "Servicio de Salud del Principado de Asturias (SESPA)", "Sanitario", null, 957180.0, null, "31/12/2025", "https://contrataciondelestado.es")),
                new CasoEvaluado("2.7", "✗", lic("2025-01296", "Asistente jurídico basado en IA generativa (LLM) para el Ministerio de Defensa", "Servicios", "72000000", "Isdefe", "Administración General", null, 298590.0, 8, "20/08/2025", "https://contrataciondelestado.es"))
        );
    }

    private List<CasoEvaluado> casosR3() {
        return List.of(
                new CasoEvaluado("3.1", "●●", lic("SER-24-0143-EPEM", "Dos técnicos especializados en diseño de interfaz UI y maquetación HTML/CSS (perfil sénior y júnior)", "Servicios", "72000000", "umivale Activa", "Mutua", 106560.0, 213120.0, null, "21/03/2024", "https://contrataciondelestado.es")),
                new CasoEvaluado("3.2", "●●", lic("CG-2025/2821/0042", "Asistencia técnica para elaborar e implantar un sistema de diseño digital UX/UI", "Servicios", "72610000", "Ibermutua", "Mutua", null, 72500.0, null, "27/02/2025", "https://contrataciondelestado.es")),
                new CasoEvaluado("3.3", "●", lic("25/2026", "Diseño, desarrollo e implantación de la nueva web corporativa, con su mantenimiento", "Servicios", "72413000", "Unión de Mutuas", "Mutua", 50000.0, null, null, "2026", "https://contrataciondelestado.es")),
                new CasoEvaluado("3.4", "●", lic("040-2025-0022", "Acompañamiento y asesoramiento experto en UX-UI de los servicios y canales digitales", "Servicios", "72590000", "Mutua Universal", "Mutua", null, 31500.0, null, "17/02/2025", "https://contrataciondelestado.es")),
                new CasoEvaluado("3.5", "✗", lic("CM/2784/26/UGITJ", "Diseño de la interfaz de una aplicación informática", "Servicios", "72212941", "Universitat Jaume I", "Universidad", 4800.0, null, null, "2026", "https://contrataciondelestado.es")),
                new CasoEvaluado("3.6", "✗", lic("CA02A2025", "Diseño gráfico y maquetación de imágenes para web, cartelería y otros formatos", "Servicios", "79822500", "Consorcio Casa África", "Administración General", 35287.85, 105863.55, null, "01/10/2025", "https://contrataciondelestado.es")),
                new CasoEvaluado("3.7", "✗", lic("120929R/2025", "Diseño de material informativo y publicitario (carteles, folletos, vinilos…)", "Servicios", "79822500", "Fundación Municipal de Cultura de Gijón", "Administración Local", null, 504789.75, null, "01/10/2025", "https://contrataciondelestado.es")),
                new CasoEvaluado("3.8", "✗", lic("2025/124/01", "Soporte técnico para análisis, mantenimiento, desarrollo y evolutivos de aplicaciones", "Servicios", "72212000", "Mutualia", "Mutua", null, 257341.0, 12, "04/12/2025", "https://contrataciondelestado.es"))
        );
    }

    private List<CasoEvaluado> casosR4() {
        return List.of(
                new CasoEvaluado("4.1", "●", lic("SER-26-0278-ODP", "Mantenimiento y desarrollo de cuadros de mando", "Servicios", "72000000", "umivale Activa", "Mutua", 146736.51, 586946.05, null, "09/08/2026", "https://contrataciondelestado.es")),
                new CasoEvaluado("4.2", "●", lic("2026R340042", "Acuerdo marco de desarrollo de proyectos y mantenimiento en entorno de business intelligence (2027–2031)", "Servicios", "72212000", "Autoridad Portuaria de Barcelona", "Administración General", 1240000.0, 2480000.0, null, "11/11/2026", "https://contrataciondelestado.es")),
                new CasoEvaluado("4.3", "✗", lic("2026/LIC/0018", "Plataforma de cuadro de mando y explotación de datos basada en Power BI", "Servicios", "72212900", "Mutua Intercomarcal", "Mutua", 64995.0, 64995.0, null, "08/04/2026", "https://contrataciondelestado.es")),
                new CasoEvaluado("4.4", "✗", lic("A41555749-2024/000577-PeAA", "Desarrollo de varios cuadros de mando en Power BI (4 lotes temáticos)", "Servicios", "72610000", "PRODETUR (Diputación de Sevilla)", "Administración Local", null, 31310.0, null, "05/06/2024", "https://contrataciondelestado.es")),
                new CasoEvaluado("4.5", "✗", lic("4114/2026", "Mejora del alumbrado público de los cuadros de mando CM 0103 y CM 0108", "Obras", "45316000", "Ayuntamiento de Zuera", "Administración Local", null, 113549.80, null, "18/11/2026", "https://contrataciondelestado.es")),
                new CasoEvaluado("4.6", "✗", lic("20267301", "Modificación de los cuadros de mando de las barreras de frenado", "Servicios", "34741000", "Ministerio de Defensa (Mando de Apoyo Logístico)", "Administración General", 390036.48, 468043.78, null, "08/07/2026", "https://contrataciondelestado.es"))
        );
    }

    private List<CasoEvaluado> casosR5() {
        return List.of(
                new CasoEvaluado("5.1", "●", lic("LICT/99/145/2025/0215", "Consultoría para el cumplimiento de la normativa en materia de inteligencia artificial y normas afines", "Servicios", "85312320", "FREMAP", "Mutua", 80000.0, 176000.0, null, "01/06/2026", "https://contrataciondelestado.es")),
                new CasoEvaluado("5.2", "●", lic("8176/2026", "Ciberseguridad, cumplimiento en protección de datos, gobernanza de la IA y responsable de seguridad", "Servicios", "72000000", "Diputación Provincial de Ávila", "Administración General", 69800.0, 139600.0, null, "23/10/2026", "https://contrataciondelestado.es")),
                new CasoEvaluado("5.3", "●", lic("11568/2025", "Cumplimiento normativo en protección de datos y ciberseguridad, incluidas las implicaciones de la IA", "Servicios", "72150000", "Ayuntamiento de Sant Joan d'Alacant", "Administración Local", 52000.0, 78000.0, null, "02/01/2026", "https://contrataciondelestado.es")),
                new CasoEvaluado("5.4", "●", lic("SERV/ABR/2025000026", "Plan Director de Inteligencia Artificial", "Servicios", "73200000", "Diputación Provincial de Ourense", "Administración General", null, 49775.01, null, "10/04/2025", "https://contrataciondelestado.es")),
                new CasoEvaluado("5.5", "✗", lic("SER/25/0020", "Consultoría de ciberseguridad y de cumplimiento normativo del Esquema Nacional de Seguridad", "Servicios", "72220000, 79417000", "Consorcio de la Zona Franca de Vigo", "Administración General", null, 90000.0, null, "20/05/2026", "https://contrataciondelestado.es")),
                new CasoEvaluado("5.6", "✗", lic("CG-2026/2815/0099", "Suscripción de 24 meses al servicio de asesoramiento e investigación tecnológica de Gartner", "Servicios", "48000000", "Ibermutua", "Mutua", null, 163000.0, 24, "13/08/2026", "https://contrataciondelestado.es")),
                new CasoEvaluado("5.7", "✗", lic("ICO_2026_28", "Inteligencia artificial aplicada al desarrollo de software", "Servicios", "72200000", "Instituto de Crédito Oficial", "Administración General", null, 14998.23, null, "17/04/2026", "https://contrataciondelestado.es")),
                new CasoEvaluado("5.8", "✗", lic("—", "Suministro e instalación de una infraestructura de computación avanzada para IA", "Suministros", "48820000", "Cámara de Comercio de Ceuta", "Administración General", null, 2800000.0, null, "22/04/2026", "https://contrataciondelestado.es"))
        );
    }

    @Test
    void r1NoExcluyeCpvFueraDe72YDegradaTrampaDeTamano112() {
        List<CasoEvaluado> r1 = casosR1();
        List<Licitacion> entrada = r1.stream().map(CasoEvaluado::licitacion).toList();

        List<ResultadoBusqueda> resultados = service.buscarSimilares(
                "servicios tecnicos cau soporte sistemas",
                "Servicios",
                1950124.0,
                "72611000",
                entrada
        );

        // 1.11 es Suministros -> excluido
        assertTrue(resultados.stream().noneMatch(r -> "SUM-26-0221-SIST".equals(r.getExpediente())));

        // 1.1 (CPV 50300000) y 1.3 (CPV 30125100) NO se excluyen ni se quedan fuera de relevantes
        ResultadoBusqueda res11 = resultados.stream()
                .filter(r -> "SER-24-0329-MIC".equals(r.getExpediente()))
                .findFirst().orElseThrow();
        ResultadoBusqueda res13 = resultados.stream()
                .filter(r -> "2026/074/01".equals(r.getExpediente()))
                .findFirst().orElseThrow();
        assertTrue(res11.isRelevante(), "1.1 (CPV 50300000) debe mantenerse como relevante");
        assertTrue(res13.isRelevante(), "1.3 (CPV 30125100 mal elegido) debe mantenerse como relevante");

        // 1.12 (VE 138.560 €, 14x menor) debe quedar marcada como Menos parecida y debajo de 1.1 y 1.3
        ResultadoBusqueda res112 = resultados.stream()
                .filter(r -> "199/2026".equals(r.getExpediente()))
                .findFirst().orElseThrow();
        assertFalse(res112.isRelevante(), "La trampa 1.12 (14x menor) no debe marcarse relevante");
        assertTrue(res112.getExplicacion().contains("fuera de orden de magnitud"));
        assertTrue(res11.getPuntuacionSimilitud() > res112.getPuntuacionSimilitud());
        assertTrue(res13.getPuntuacionSimilitud() > res112.getPuntuacionSimilitud());
    }

    @Test
    void noSustituyeValorEstimadoPorPblCuandoFaltaVe() {
        Licitacion soloPbl = casosR3().stream()
                .filter(c -> "3.3".equals(c.idRef()))
                .findFirst().orElseThrow()
                .licitacion();

        assertNull(soloPbl.getValorEstimado(), "Si no hay VE, getValorEstimado debe seguir siendo null");
        assertEquals(Licitacion.DATO_NO_DISPONIBLE, soloPbl.getValorEstimadoFormateado());

        List<ResultadoBusqueda> resultados = service.buscarSimilares(
                "diseno desarrollo web corporativa", "Servicios", 99204.30, "72000000", List.of(soloPbl)
        );
        assertEquals(1, resultados.size());
        assertTrue(resultados.get(0).getExplicacion().contains("no se sustituye por PBL"));
    }

    @Test
    void normalizaGuionEnExpediente58YNoCastigaCpvJuridicoR5() {
        List<CasoEvaluado> r5 = casosR5();
        Licitacion trampa58 = r5.stream()
                .filter(c -> "5.8".equals(c.idRef()))
                .findFirst().orElseThrow()
                .licitacion();
        assertEquals(Licitacion.DATO_NO_DISPONIBLE, trampa58.getExpediente());

        List<Licitacion> entrada = r5.stream().map(CasoEvaluado::licitacion).toList();
        List<ResultadoBusqueda> resultados = service.buscarSimilares(
                "asesoramiento cumplimiento normativa inteligencia artificial",
                "Servicios",
                42600.0,
                "79100000",
                entrada
        );

        assertTrue(resultados.stream().noneMatch(r -> r.getObjeto().contains("computación avanzada")),
                "5.8 es Suministros y debe excluirse en Servicios");
        assertTrue(resultados.stream().anyMatch(r -> "LICT/99/145/2025/0215".equals(r.getExpediente()) && r.isRelevante()),
                "5.1 (FREMAP, CPV 85312320) debe entrar como relevante en R5");
    }

    @Test
    void evaluacionConjuntoCompleto41CasosR1aR5() {
        record Escenario(String nombre, String consulta, Double veRef, String cpvRef, List<CasoEvaluado> casos) {}

        List<Escenario> escenarios = List.of(
                new Escenario("R1", "servicios tecnicos cau soporte sistemas", 1950124.0, "72611000", casosR1()),
                new Escenario("R2", "agente escriba ia generativa historia clinica asistente", 165600.0, "72212000", casosR2()),
                new Escenario("R3", "diseno interfaz ui ux maquetacion html css", 99204.30, "72000000", casosR3()),
                new Escenario("R4", "migracion cuadro mando power bi business intelligence", 896783.08, "72000000", casosR4()),
                new Escenario("R5", "asesoramiento cumplimiento reglamento normativa inteligencia artificial", 42600.0, "79100000", casosR5())
        );

        int totalCasos = 0;
        int totalEsperadosRelevantes = 0;
        int totalAciertosTop10 = 0;
        int totalTrampasEsperadas = 0;
        int totalTrampasEnRelevantes = 0;

        System.out.println("Fuente | Caso | Esperado | Obtenido | Decisión");
        for (Escenario esc : escenarios) {
            totalCasos += esc.casos().size();
            Map<String, CasoEvaluado> porExpediente = esc.casos().stream()
                    .collect(Collectors.toMap(c -> c.licitacion().getExpediente(), c -> c));
            List<Licitacion> entrada = esc.casos().stream().map(CasoEvaluado::licitacion).toList();

            List<ResultadoBusqueda> resultados = service.buscarSimilares(
                    esc.consulta(), "Servicios", esc.veRef(), esc.cpvRef(), entrada
            );
            Map<String, ResultadoBusqueda> resultadoPorExp = resultados.stream()
                    .collect(Collectors.toMap(ResultadoBusqueda::getExpediente, r -> r));
            List<ResultadoBusqueda> top10 = resultados.stream().limit(10).toList();

            long esperados = esc.casos().stream().filter(c -> !"✗".equals(c.gradoEsperado())).count();
            long trampasEscenario = esc.casos().size() - esperados;
            long aciertos = top10.stream()
                    .map(r -> porExpediente.get(r.getExpediente()))
                    .filter(c -> c != null && !"✗".equals(c.gradoEsperado()))
                    .count();
            long trampasEnRelevantes = top10.stream()
                    .filter(ResultadoBusqueda::isRelevante)
                    .map(r -> porExpediente.get(r.getExpediente()))
                    .filter(c -> c != null && "✗".equals(c.gradoEsperado()))
                    .count();

            totalEsperadosRelevantes += esperados;
            totalAciertosTop10 += aciertos;
            totalTrampasEsperadas += trampasEscenario;
            totalTrampasEnRelevantes += trampasEnRelevantes;

            for (CasoEvaluado c : esc.casos()) {
                ResultadoBusqueda res = resultadoPorExp.get(c.licitacion().getExpediente());
                String obtenido = (res == null)
                        ? "Excluida/0%"
                        : String.format("%s (%.1f%%)", res.getEtiquetaRelevancia(), res.getPuntuacionSimilitud());
                boolean esperabaRelevante = !"✗".equals(c.gradoEsperado());
                boolean acertado = esperabaRelevante
                        ? top10.stream().anyMatch(r -> r.getExpediente().equals(c.licitacion().getExpediente()) && r.isRelevante())
                        : (res == null || !res.isRelevante());
                System.out.printf("PLACSP-%s | %s (%s) | %s | %s | %s%n",
                        esc.nombre(), c.idRef(), c.licitacion().getExpediente(), c.gradoEsperado(),
                        obtenido, acertado ? "OK" : "REVISAR");
            }

            System.out.printf("[Evaluación %s] Aciertos (●●/●) en top 10: %d/%d | Trampas ✗ marcadas relevantes: %d/%d%n",
                    esc.nombre(), aciertos, esperados, trampasEnRelevantes, trampasEscenario);

            if ("R1".equals(esc.nombre())) {
                assertTrue(aciertos >= 7, "R1 debe recuperar al menos 7 de las 9 referencias relevantes en top 10");
            }
        }

        System.out.printf("[RESUMEN GLOBAL R1-R5] Relevantes en top 10: %d/%d | Trampas ✗ descartadas: %d/%d%n",
                totalAciertosTop10, totalEsperadosRelevantes,
                totalTrampasEsperadas - totalTrampasEnRelevantes, totalTrampasEsperadas);

        assertEquals(41, totalCasos, "El conjunto de evaluación debe cubrir exactamente los 41 casos de v1.3");
        assertTrue(totalAciertosTop10 >= Math.ceil(totalEsperadosRelevantes * 0.75),
                "Debe recuperar la gran mayoría de las licitaciones relevantes entre R1 y R5");
    }
}
