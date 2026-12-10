package com.umivale.licitaciones.service;

import com.umivale.licitaciones.model.Licitacion;
import com.umivale.licitaciones.model.ResultadoBusqueda;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimilitudServiceTest {

    private SimilitudService service;
    private List<Licitacion> muestra;

    @BeforeEach
    void setUp() {
        service = new SimilitudService();
        muestra = new CsvLicitacionLoader().cargarDesdeRecurso("/data/mock.csv");
    }

    @Test
    void buscarSoporteUsuariosEncuentraSimilaresYOrdenaPorPuntuacion() {
        List<ResultadoBusqueda> resultados = service.buscarSimilares(
                "soporte a usuarios y puestos de trabajo", "Servicios", muestra
        );

        assertFalse(resultados.isEmpty(), "Debe devolver resultados comparables");
        // Comprobar orden descendente de similitud
        for (int i = 1; i < resultados.size(); i++) {
            assertTrue(
                    resultados.get(i - 1).getPuntuacionSimilitud() >= resultados.get(i).getPuntuacionSimilitud(),
                    "Los resultados deben venir ordenados de mayor a menor similitud"
            );
        }
        // Ningún resultado debe ser de Suministros ni anterior a 2024
        assertTrue(resultados.stream().allMatch(r -> "Servicios".equalsIgnoreCase(r.getTipoContrato())));
        assertTrue(resultados.stream().noneMatch(r -> "EXP-2022-099".equals(r.getExpediente())));
    }

    @Test
    void buscarConSinonimosEncuentraLicitacionesSinPalabraExacta() {
        List<ResultadoBusqueda> resultados = service.buscarSimilares(
                "helpdesk microinformatico", "Servicios", muestra
        );

        assertFalse(resultados.isEmpty(), "Debe encontrar resultados usando sinónimos del dominio");
        assertTrue(
                resultados.stream().anyMatch(r -> r.getObjeto().toLowerCase().contains("atencion a usuarios")),
                "Debe detectar 'atención a usuarios' como equivalente a 'helpdesk'"
        );
    }

    @Test
    void tipoContratoObligatorioNoMezclaServiciosConSuministros() {
        List<ResultadoBusqueda> soloServicios = service.buscarSimilares(
                "puestos de trabajo", "Servicios", muestra
        );
        assertTrue(soloServicios.stream().noneMatch(r -> "EXP-2026-011".equals(r.getExpediente())),
                "El suministro de ordenadores no debe mezclarse con contratos de Servicios");

        List<ResultadoBusqueda> soloSuministros = service.buscarSimilares(
                "puestos de trabajo", "Suministros", muestra
        );
        assertTrue(soloSuministros.stream().anyMatch(r -> "EXP-2026-011".equals(r.getExpediente())));
    }

    @Test
    void aIgualSimilitudLaLicitacionCompletaVaAntesQueLaIncompleta() {
        Licitacion incompleta = new Licitacion(
                "EXP-INC", "Desarrollo de aplicaciones Java", "Único",
                "Servicios", "72200000", "Mutua Ejemplo", "Mutua",
                null, null, "2026-01-10"
        );
        Licitacion completa = new Licitacion(
                "EXP-COMP", "Desarrollo de aplicaciones Java", "Único",
                "Servicios", "72200000", "Mutua Ejemplo", "Mutua",
                120000.0, 24, "2026-01-10"
        );

        List<ResultadoBusqueda> resultados = service.buscarSimilares(
                "desarrollo aplicaciones java", "Servicios", List.of(incompleta, completa)
        );

        assertEquals(2, resultados.size());
        assertEquals("EXP-COMP", resultados.get(0).getExpediente(),
                "A igual parecido, la licitación completa debe ir por delante de la que tiene datos faltantes");
    }

    @Test
    void consultaVaciaDevuelveListaVacia() {
        assertTrue(service.buscarSimilares("   ", "Servicios", muestra).isEmpty());
    }
    @Test
void horizonteTemporalIncluyeDesde2024YExcluyeAniosAnteriores() {
    Licitacion de2023 = new Licitacion(
            "EXP-2023",
            "Desarrollo de aplicaciones Java",
            "Único",
            "Servicios",
            "72200000",
            "Mutua Ejemplo",
            "Mutua",
            120000.0,
            24,
            "2023-12-31"
    );

    Licitacion de2024 = new Licitacion(
            "EXP-2024",
            "Desarrollo de aplicaciones Java",
            "Único",
            "Servicios",
            "72200000",
            "Mutua Ejemplo",
            "Mutua",
            120000.0,
            24,
            "2024-01-01"
    );

    List<ResultadoBusqueda> resultados = service.buscarSimilares(
            "desarrollo aplicaciones java",
            "Servicios",
            List.of(de2023, de2024)
    );

    assertTrue(resultados.stream()
            .anyMatch(r -> "EXP-2024".equals(r.getExpediente())));

    assertFalse(resultados.stream()
            .anyMatch(r -> "EXP-2023".equals(r.getExpediente())));
}

    @Test
    void filtroTodosCombinaServiciosYSuministros() {
        List<ResultadoBusqueda> todos = service.buscarSimilares(
                "puestos de trabajo", "Todos", muestra
        );
        assertTrue(todos.stream().anyMatch(r -> "Servicios".equalsIgnoreCase(r.getTipoContrato())),
                "Con filtro Todos deben aparecer contratos de Servicios");
        assertTrue(todos.stream().anyMatch(r -> "Suministros".equalsIgnoreCase(r.getTipoContrato())),
                "Con filtro Todos deben aparecer contratos de Suministros");
    }

    @Test
    void licitacionSinObjetoNoSePuntuaNiLanzaError() {
        Licitacion sinObjeto = new Licitacion(
                "EXP-SIN-OBJ", "", "Único", "Servicios", "72611000",
                "Mutua Ejemplo", "Mutua", 50000.0, 12, "2026-01-10"
        );
        List<ResultadoBusqueda> resultados = service.buscarSimilares(
                "soporte usuarios", "Servicios", List.of(sinObjeto)
        );
        assertTrue(resultados.isEmpty(), "Una licitación sin objeto no debe puntuarse");
    }

    @Test
    void fechasFormatoEspanyolYSoloAnioRespetanCorteTemporal() {
        Licitacion fin2023 = new Licitacion(
                "EXP-ES-2023", "Soporte tecnico CAU", "Único", "Servicios",
                "72611000", "Mutua Ejemplo", "Mutua", 100000.0, 12, "31/12/2023"
        );
        Licitacion inicio2024 = new Licitacion(
                "EXP-ES-2024", "Soporte tecnico CAU", "Único", "Servicios",
                "72611000", "Mutua Ejemplo", "Mutua", 100000.0, 12, "01/01/2024"
        );
        Licitacion soloAnio2026 = new Licitacion(
                "EXP-Y-2026", "Soporte tecnico CAU", "Único", "Servicios",
                "72611000", "Mutua Ejemplo", "Mutua", 100000.0, 12, "2026"
        );

        List<ResultadoBusqueda> desde2024 = service.buscarSimilares(
                "soporte cau", "Servicios", List.of(fin2023, inicio2024, soloAnio2026)
        );
        assertFalse(desde2024.stream().anyMatch(r -> "EXP-ES-2023".equals(r.getExpediente())));
        assertTrue(desde2024.stream().anyMatch(r -> "EXP-ES-2024".equals(r.getExpediente())));
        assertTrue(desde2024.stream().anyMatch(r -> "EXP-Y-2026".equals(r.getExpediente())));

        service.setAnioMinimo(2023);
        List<ResultadoBusqueda> desde2023 = service.buscarSimilares(
                "soporte cau", "Servicios", List.of(fin2023, inicio2024)
        );
        assertTrue(desde2023.stream().anyMatch(r -> "EXP-ES-2023".equals(r.getExpediente())));
    }

    @Test
    void descartaTrampaCarteleriaEnDisenoUi() {
        Licitacion carteleria = new Licitacion(
                "CART-01", "Diseño de material informativo y publicitario (carteles, folletos, vinilos)",
                "Único", "Servicios", "79822500", "Entidad Cultura", "Administración Local",
                null, 504789.75, null, "01/10/2025", "https://contrataciondelestado.es"
        );
        List<ResultadoBusqueda> resultados = service.buscarSimilares(
                "diseno interfaz ui ux maquetacion html css", "Servicios", 99204.30, "72000000", List.of(carteleria)
        );
        assertFalse(resultados.isEmpty());
        assertFalse(resultados.get(0).isRelevante(), "Cartelería publicitaria no debe marcarse como relevante para UI/UX");
        assertTrue(resultados.get(0).getExplicacion().contains("Aviso ámbito"));
    }

    @Test
    void descartaTrampaBarrerasFrenadoEnCuadrosDeMando() {
        Licitacion barreras = new Licitacion(
                "BARR-01", "Modificación de los cuadros de mando de las barreras de frenado",
                "Único", "Servicios", "34741000", "Ministerio de Defensa", "Administración General",
                390036.48, 468043.78, null, "08/07/2026", "https://contrataciondelestado.es"
        );
        List<ResultadoBusqueda> resultados = service.buscarSimilares(
                "migracion cuadro mando power bi business intelligence", "Servicios", 896783.08, "72000000", List.of(barreras)
        );
        assertFalse(resultados.isEmpty());
        assertFalse(resultados.get(0).isRelevante(), "Barreras de frenado no debe marcarse como relevante para Power BI");
    }
}
