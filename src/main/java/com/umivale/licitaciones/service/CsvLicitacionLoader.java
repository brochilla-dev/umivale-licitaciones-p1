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

    /**
     * Carga un CSV empaquetado dentro de src/main/resources (por ejemplo "/data/mock.csv").
     */
    public List<Licitacion> cargarDesdeRecurso(String rutaRecurso) {
        // Abrimos el flujo de lectura buscando el archivo dentro del classpath del proyecto
        InputStream inputStream = getClass().getResourceAsStream(rutaRecurso);
        if (inputStream == null) {
            throw new IllegalArgumentException("No se encontró el archivo CSV en: " + rutaRecurso);
        }
        // Delegamos la lectura en el método común cargarDesdeStream
        return cargarDesdeStream(inputStream);
    }

    /**
     * Carga un CSV externo elegido por el usuario desde su ordenador (botón "Cargar CSV...").
     */
    public List<Licitacion> cargarDesdeArchivo(Path rutaArchivo) {
        // Comprobamos que la ruta sea válida y el archivo exista físicamente
        if (rutaArchivo == null || !Files.exists(rutaArchivo)) {
            throw new IllegalArgumentException("No se encontró el archivo CSV externo: " + rutaArchivo);
        }
        // Abrimos el archivo con try-with-resources para asegurar que se cierra al terminar
        try (InputStream inputStream = Files.newInputStream(rutaArchivo)) {
            return cargarDesdeStream(inputStream);
        } catch (IOException e) {
            throw new RuntimeException("Error al abrir el CSV de licitaciones: " + e.getMessage(), e);
        }
    }

    /**
     * Lee línea por línea un flujo CSV en UTF-8 separado por punto y coma (;)
     * y construye objetos Licitacion sin inventar datos cuando faltan columnas.
     */
    private List<Licitacion> cargarDesdeStream(InputStream inputStream) {
        List<Licitacion> licitaciones = new ArrayList<>();

        // Usamos UTF-8 para leer correctamente tildes, eñes y el símbolo del euro (€)
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String linea;
            boolean esPrimeraLinea = true; // La primera fila es la cabecera y hay que saltarla

            while ((linea = reader.readLine()) != null) {
                if (esPrimeraLinea) {
                    esPrimeraLinea = false;
                    continue; // Saltamos los nombres de columnas
                }
                if (linea.trim().isEmpty()) {
                    continue; // Ignoramos líneas en blanco al final o entre medias
                }

                // El segundo parámetro -1 evita que split descarte celdas vacías al final de la fila
                String[] columnas = linea.split(";", -1);

                if (columnas.length >= 12) {
                    // Formato completo v1.3 de 12 columnas (incluye Valor Estimado y enlace PLACSP)
                    String expediente = limpiarDato(columnas, 0);
                    String objeto = limpiarDato(columnas, 1);
                    String lote = limpiarDato(columnas, 2);
                    String tipoContrato = limpiarDato(columnas, 3);
                    String cpv = limpiarDato(columnas, 4);
                    String organismo = limpiarDato(columnas, 5);
                    String tipoOrganismo = limpiarDato(columnas, 6);
                    Double importe = Licitacion.parsearDouble(obtenerCrudo(columnas, 7));       // PBL
                    Integer duracionMeses = Licitacion.parsearEntero(obtenerCrudo(columnas, 8));
                    String fechaPublicacion = limpiarDato(columnas, 9);
                    Double valorEstimado = Licitacion.parsearDouble(obtenerCrudo(columnas, 10)); // VE
                    String enlacePlacsp = limpiarDato(columnas, 11);

                    licitaciones.add(new Licitacion(
                            expediente, objeto, lote, tipoContrato, cpv,
                            organismo, tipoOrganismo, importe, valorEstimado,
                            duracionMeses, fechaPublicacion, enlacePlacsp
                    ));
                } else if (columnas.length >= 10) {
                    // Formato de 10 columnas (compatible con Sprint 1; VE y enlace quedan como no disponibles)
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
                    // Formato básico de 6 columnas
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

    // Devuelve el texto recortado de una columna, o cadena vacía si no existe
    private String obtenerCrudo(String[] columnas, int indice) {
        if (indice >= columnas.length || columnas[indice] == null) {
            return "";
        }
        return columnas[indice].trim();
    }

    // Si la celda viene vacía, devuelve "Dato no disponible"; si tiene texto, lo devuelve limpio
    private String limpiarDato(String[] columnas, int indice) {
        String valor = obtenerCrudo(columnas, indice);
        if (valor.isEmpty()) {
            return Licitacion.DATO_NO_DISPONIBLE;
        }
        return valor;
    }
}
