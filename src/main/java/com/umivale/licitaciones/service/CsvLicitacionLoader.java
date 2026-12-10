package com.umivale.licitaciones.service;

import com.umivale.licitaciones.model.Licitacion;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Carga licitaciones desde un archivo CSV incluido en resources o desde disco local.
 * Soporta formato de 6 columnas, 10 columnas y 12 columnas (con Valor Estimado y enlace PLACSP).
 */
public class CsvLicitacionLoader {

    public List<Licitacion> cargarDesdeRecurso(String rutaRecurso) {
        InputStream inputStream = getClass().getResourceAsStream(rutaRecurso);
        if (inputStream == null) {
            throw new IllegalArgumentException("No se encontró el archivo CSV en: " + rutaRecurso);
        }
        return cargarDesdeStream(inputStream);
    }

    public List<Licitacion> cargarDesdeArchivo(Path rutaArchivo) {
        if (rutaArchivo == null || !Files.exists(rutaArchivo)) {
            throw new IllegalArgumentException("No se encontró el archivo CSV externo: " + rutaArchivo);
        }
        try (InputStream inputStream = Files.newInputStream(rutaArchivo)) {
            return cargarDesdeStream(inputStream);
        } catch (IOException e) {
            throw new RuntimeException("Error al abrir el CSV de licitaciones: " + e.getMessage(), e);
        }
    }

    private List<Licitacion> cargarDesdeStream(InputStream inputStream) {
        List<Licitacion> licitaciones = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String linea;
            boolean esPrimeraLinea = true;

            while ((linea = reader.readLine()) != null) {
                if (esPrimeraLinea) {
                    esPrimeraLinea = false;
                    continue;
                }
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] columnas = linea.split(";", -1);

                if (columnas.length >= 12) {
                    String expediente = limpiarDato(columnas, 0);
                    String objeto = limpiarDato(columnas, 1);
                    String lote = limpiarDato(columnas, 2);
                    String tipoContrato = limpiarDato(columnas, 3);
                    String cpv = limpiarDato(columnas, 4);
                    String organismo = limpiarDato(columnas, 5);
                    String tipoOrganismo = limpiarDato(columnas, 6);
                    Double importe = Licitacion.parsearDouble(obtenerCrudo(columnas, 7));
                    Integer duracionMeses = Licitacion.parsearEntero(obtenerCrudo(columnas, 8));
                    String fechaPublicacion = limpiarDato(columnas, 9);
                    Double valorEstimado = Licitacion.parsearDouble(obtenerCrudo(columnas, 10));
                    String enlacePlacsp = limpiarDato(columnas, 11);

                    licitaciones.add(new Licitacion(
                            expediente, objeto, lote, tipoContrato, cpv,
                            organismo, tipoOrganismo, importe, valorEstimado,
                            duracionMeses, fechaPublicacion, enlacePlacsp
                    ));
                } else if (columnas.length >= 10) {
                    String expediente = limpiarDato(columnas, 0);
                    String objeto = limpiarDato(columnas, 1);
                    String lote = limpiarDato(columnas, 2);
                    String tipoContrato = limpiarDato(columnas, 3);
                    String cpv = limpiarDato(columnas, 4);
                    String organismo = limpiarDato(columnas, 5);
                    String tipoOrganismo = limpiarDato(columnas, 6);
                    Double importe = Licitacion.parsearDouble(obtenerCrudo(columnas, 7));
                    Integer duracionMeses = Licitacion.parsearEntero(obtenerCrudo(columnas, 8));
                    String fechaPublicacion = limpiarDato(columnas, 9);

                    licitaciones.add(new Licitacion(
                            expediente, objeto, lote, tipoContrato, cpv,
                            organismo, tipoOrganismo, importe, duracionMeses, fechaPublicacion
                    ));
                } else {
                    String expediente = limpiarDato(columnas, 0);
                    String titulo = limpiarDato(columnas, 1);
                    String tipoContrato = limpiarDato(columnas, 2);
                    String organismo = limpiarDato(columnas, 3);
                    String presupuesto = limpiarDato(columnas, 4);
                    String fechaLimite = limpiarDato(columnas, 5);

                    licitaciones.add(new Licitacion(
                            expediente, titulo, tipoContrato, organismo, presupuesto, fechaLimite
                    ));
                }
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Error al leer el CSV de licitaciones: " + e.getMessage(), e);
        }

        return licitaciones;
    }

    private String obtenerCrudo(String[] columnas, int indice) {
        if (indice >= columnas.length || columnas[indice] == null) {
            return "";
        }
        return columnas[indice].trim();
    }

    private String limpiarDato(String[] columnas, int indice) {
        String valor = obtenerCrudo(columnas, indice);
        if (valor.isEmpty()) {
            return Licitacion.DATO_NO_DISPONIBLE;
        }
        return valor;
    }
}
