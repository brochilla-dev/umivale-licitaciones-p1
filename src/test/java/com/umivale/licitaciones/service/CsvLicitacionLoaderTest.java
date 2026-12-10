package com.umivale.licitaciones.service;

import com.umivale.licitaciones.model.Licitacion;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvLicitacionLoaderTest {

    private final CsvLicitacionLoader loader = new CsvLicitacionLoader();

    @Test
    void cargarMockCsvDevuelveLicitacionesYTrataDatosFaltantes() {
        List<Licitacion> licitaciones = loader.cargarDesdeRecurso("/data/mock.csv");

        assertFalse(licitaciones.isEmpty(), "La muestra local debe contener licitaciones");
        assertEquals(20, licitaciones.size(), "Debe cargar las 20 filas de muestra (incluyendo lotes y casos frontera)");

        // Caso con datos faltantes (EXP-2026-003 no tiene organismo ni duración)
        Licitacion sinDatos = licitaciones.stream()
                .filter(l -> "EXP-2026-003".equals(l.getExpediente()))
                .findFirst()
                .orElseThrow();

        assertEquals(Licitacion.DATO_NO_DISPONIBLE, sinDatos.getOrganismo());
        assertEquals(Licitacion.DATO_NO_DISPONIBLE, sinDatos.getDuracionFormateada());
        assertTrue(sinDatos.tieneDatosFaltantes());

        // Caso de lotes independientes (EXP-2026-001 tiene Lote 1 y Lote 2)
        long lotesExp1 = licitaciones.stream()
                .filter(l -> "EXP-2026-001".equals(l.getExpediente()))
                .count();
        assertEquals(2, lotesExp1, "Los lotes de una licitación deben cargarse como unidades independientes");

        // Caso de fecha formato español dd/MM/yyyy (PLACSP real)
        Licitacion placsp = licitaciones.stream()
                .filter(l -> "SER-26-0171-MIC".equals(l.getExpediente()))
                .findFirst()
                .orElseThrow();
        assertEquals(2026, placsp.getAnioPublicacion());

        // Caso con objeto vacío
        Licitacion sinObjeto = licitaciones.stream()
                .filter(l -> "EXP-2026-014".equals(l.getExpediente()))
                .findFirst()
                .orElseThrow();
        assertEquals(Licitacion.DATO_NO_DISPONIBLE, sinObjeto.getObjeto());
    }

    @Test
    void cargarRecursoInexistenteLanzaIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> loader.cargarDesdeRecurso("/data/no_existe.csv")
        );
        assertTrue(ex.getMessage().contains("No se encontró el archivo CSV"));
    }

    @Test
    void cargarCorpusPlacspYDesdeArchivoExterno() throws IOException {
        List<Licitacion> corpus = loader.cargarDesdeRecurso("/data/corpus_placsp.csv");
        assertEquals(41, corpus.size(), "El corpus PLACSP público debe contener los 41 casos de v1.3");
        assertTrue(corpus.stream().allMatch(l -> l.getEnlacePlacsp().startsWith("https://contrataciondelestado.es")));

        Path tempCsv = Files.createTempFile("umivale-test-", ".csv");
        try {
            Files.writeString(tempCsv,
                    "expediente;objeto;lote;tipoContrato;cpv;organismo;tipoOrganismo;importe;duracionMeses;fechaPublicacion;valorEstimado;enlacePlacsp\n"
                            + "EXT-001;Soporte CAU externo;Único;Servicios;72611000;Mutua Test;Mutua;100000;12;2026-01-15;200000;https://contrataciondelestado.es\n");
            List<Licitacion> cargadas = loader.cargarDesdeArchivo(tempCsv);
            assertEquals(1, cargadas.size());
            assertEquals("EXT-001", cargadas.get(0).getExpediente());
            assertEquals(200000.0, cargadas.get(0).getValorEstimado());
        } finally {
            Files.deleteIfExists(tempCsv);
        }
    }
}
