package com.umivale.licitaciones.model;

import java.util.Locale;

/**
 * Representa un resultado individual devuelto por el buscador de similitud,
 * vinculando la licitación original con su puntuación (0-100), si es relevante
 * y una explicación comprensible en lenguaje claro.
 */
public class ResultadoBusqueda {

    private final Licitacion licitacion;       // Licitación evaluada
    private final double puntuacionSimilitud;  // Porcentaje calculado entre 0.0 y 100.0
    private final boolean relevante;           // true = "Relevante", false = "Menos parecida"
    private final String explicacion;          // Texto que justifica por qué se parece o por qué se degrada

    /**
     * Construye el resultado acotando la puntuación entre 0 y 100 y protegiendo explicaciones vacías.
     */
    public ResultadoBusqueda(
            Licitacion licitacion,
            double puntuacionSimilitud,
            boolean relevante,
            String explicacion) {
        this.licitacion = licitacion;
        // Limitamos la nota al rango [0.0, 100.0] para evitar porcentajes fuera de rango
        this.puntuacionSimilitud = Math.max(0.0, Math.min(100.0, puntuacionSimilitud));
        this.relevante = relevante;
        // Si no llega explicación, ponemos un mensaje genérico por defecto
        this.explicacion = (explicacion == null || explicacion.isBlank())
                ? "Coincidencia calculada sobre los datos disponibles."
                : explicacion;
    }

    public Licitacion getLicitacion() {
        return licitacion;
    }

    public double getPuntuacionSimilitud() {
        return puntuacionSimilitud;
    }

    public boolean isRelevante() {
        return relevante;
    }

    // Etiqueta legible que se muestra en la columna "Relevancia" de la tabla JavaFX
    public String getEtiquetaRelevancia() {
        return relevante ? "Relevante" : "Menos parecida";
    }

    public String getExplicacion() {
        return explicacion;
    }

    // --- Getters expuestos para que PropertyValueFactory de JavaFX lea cada columna directamente ---

    // Formatea la puntuación con 1 decimal y el símbolo % (ej. "87,9 %")
    public String getSimilitudFormateada() {
        return String.format(Locale.forLanguageTag("es-ES"), "%.1f %%", puntuacionSimilitud);
    }

    public String getExpediente() {
        return licitacion.getExpediente();
    }

    public String getObjeto() {
        return licitacion.getObjeto();
    }

    public String getLote() {
        return licitacion.getLote();
    }

    public String getTipoContrato() {
        return licitacion.getTipoContrato();
    }

    public String getCpv() {
        return licitacion.getCpv();
    }

    public String getOrganismo() {
        return licitacion.getOrganismo();
    }

    public String getTipoOrganismo() {
        return licitacion.getTipoOrganismo();
    }

    public String getImporteFormateado() {
        return licitacion.getImporteFormateado();
    }

    public String getValorEstimadoFormateado() {
        return licitacion.getValorEstimadoFormateado();
    }

    public String getDuracionFormateada() {
        return licitacion.getDuracionFormateada();
    }

    public String getFechaPublicacion() {
        return licitacion.getFechaPublicacion();
    }

    public String getEnlacePlacsp() {
        return licitacion.getEnlacePlacsp();
    }
}
