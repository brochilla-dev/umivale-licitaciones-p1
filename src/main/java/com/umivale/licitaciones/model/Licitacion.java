package com.umivale.licitaciones.model;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Representa una licitación pública (o un lote independiente de una licitación)
 * procedente de la Plataforma de Contratación del Sector Público.
 */
public class Licitacion {

    public static final String DATO_NO_DISPONIBLE = "Dato no disponible";

    private final String expediente;
    private final String objeto;
    private final String lote;
    private final String tipoContrato;
    private final String cpv;
    private final String organismo;
    private final String tipoOrganismo;
    private final Double importe;
    private final Double valorEstimado;
    private final Integer duracionMeses;
    private final String fechaPublicacion;
    private final String enlacePlacsp;

    /**
     * Constructor completo (v1.3): distingue importe/PBL de Valor Estimado (VE) y guarda enlace PLACSP.
     * Nunca sustituye VE por PBL cuando VE no está informado.
     */
    public Licitacion(
            String expediente,
            String objeto,
            String lote,
            String tipoContrato,
            String cpv,
            String organismo,
            String tipoOrganismo,
            Double importe,
            Double valorEstimado,
            Integer duracionMeses,
            String fechaPublicacion,
            String enlacePlacsp) {
        this.expediente = normalizarTexto(expediente);
        this.objeto = normalizarTexto(objeto);
        this.lote = normalizarLote(lote);
        this.tipoContrato = normalizarTexto(tipoContrato);
        this.cpv = normalizarTexto(cpv);
        this.organismo = normalizarTexto(organismo);
        this.tipoOrganismo = normalizarTexto(tipoOrganismo);
        this.importe = (importe != null && importe > 0) ? importe : null;
        this.valorEstimado = (valorEstimado != null && valorEstimado > 0) ? valorEstimado : null;
        this.duracionMeses = (duracionMeses != null && duracionMeses > 0) ? duracionMeses : null;
        this.fechaPublicacion = normalizarTexto(fechaPublicacion);
        this.enlacePlacsp = normalizarTexto(enlacePlacsp);
    }

    /**
     * Constructor de 10 campos (compatible con formato CSV anterior; deja VE y enlace como no disponibles).
     */
    public Licitacion(
            String expediente,
            String objeto,
            String lote,
            String tipoContrato,
            String cpv,
            String organismo,
            String tipoOrganismo,
            Double importe,
            Integer duracionMeses,
            String fechaPublicacion) {
        this(
                expediente, objeto, lote, tipoContrato, cpv, organismo, tipoOrganismo,
                importe, null, duracionMeses, fechaPublicacion, DATO_NO_DISPONIBLE
        );
    }

    /**
     * Constructor simplificado de 6 campos (compatible con formato CSV básico).
     */
    public Licitacion(
            String expediente,
            String titulo,
            String tipoContrato,
            String organismo,
            String presupuesto,
            String fechaLimite) {
        this(
                expediente,
                titulo,
                "Único",
                tipoContrato,
                DATO_NO_DISPONIBLE,
                organismo,
                DATO_NO_DISPONIBLE,
                parsearDouble(presupuesto),
                null,
                null,
                fechaLimite,
                DATO_NO_DISPONIBLE
        );
    }

    private static String normalizarTexto(String valor) {
        if (esDatoNoDisponible(valor)) {
            return DATO_NO_DISPONIBLE;
        }
        return valor.trim();
    }

    private static String normalizarLote(String valor) {
        if (esDatoNoDisponible(valor)) {
            return "Único";
        }
        return valor.trim();
    }

    public static Double parsearDouble(String texto) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.trim().replace("€", "").replace(" ", "");
        if (esDatoNoDisponible(limpio)) {
            return null;
        }
        try {
            double valor = Double.parseDouble(limpio.replace(",", "."));
            return valor > 0 ? valor : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer parsearEntero(String texto) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.trim();
        if (esDatoNoDisponible(limpio)) {
            return null;
        }
        try {
            int valor = Integer.parseInt(limpio);
            return valor > 0 ? valor : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public String getExpediente() {
        return expediente;
    }

    public String getObjeto() {
        return objeto;
    }

    public String getTitulo() {
        return objeto;
    }

    public String getLote() {
        return lote;
    }

    public String getTipoContrato() {
        return tipoContrato;
    }

    public String getCpv() {
        return cpv;
    }

    public String getOrganismo() {
        return organismo;
    }

    public String getTipoOrganismo() {
        return tipoOrganismo;
    }

    public Double getImporte() {
        return importe;
    }

    /**
     * Valor Estimado (VE) sin IVA. Devuelve null si no consta (nunca se sustituye por PBL).
     */
    public Double getValorEstimado() {
        return valorEstimado;
    }

    public Integer getDuracionMeses() {
        return duracionMeses;
    }

    public String getFechaPublicacion() {
        return fechaPublicacion;
    }

    public String getEnlacePlacsp() {
        return enlacePlacsp;
    }

    public String getImporteFormateado() {
        return formatearMoneda(importe);
    }

    public String getValorEstimadoFormateado() {
        return formatearMoneda(valorEstimado);
    }

    private static String formatearMoneda(Double cantidad) {
        if (cantidad == null) {
            return DATO_NO_DISPONIBLE;
        }
        NumberFormat formato = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES"));
        return formato.format(cantidad);
    }

    public String getDuracionFormateada() {
        if (duracionMeses == null) {
            return DATO_NO_DISPONIBLE;
        }
        return duracionMeses + (duracionMeses == 1 ? " mes" : " meses");
    }

    /**
     * Extrae el año de publicación soportando formatos YYYY-MM-DD, dd/MM/yyyy y YYYY.
     * Devuelve null si la fecha no está disponible o no tiene un formato reconocible.
     */
    public Integer getAnioPublicacion() {
        if (esDatoNoDisponible(fechaPublicacion)) {
            return null;
        }
        String limpia = fechaPublicacion.trim();
        try {
            // Formato ISO: YYYY-MM-DD o solo año: YYYY
            if (limpia.matches("^\\d{4}(-\\d{2}-\\d{2})?$")) {
                return Integer.parseInt(limpia.substring(0, 4));
            }
            // Formato español PLACSP: dd/MM/yyyy o dd-MM-yyyy
            if (limpia.matches("^\\d{2}[/-]\\d{2}[/-]\\d{4}$")) {
                return Integer.parseInt(limpia.substring(6, 10));
            }
            return null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Indica cuántos campos opcionales clave tienen información real (regla de desempate de UMivale).
     */
    public int contarCamposCompletos() {
        int completos = 0;
        if (importe != null) completos++;
        if (valorEstimado != null) completos++;
        if (duracionMeses != null) completos++;
        if (!esDatoNoDisponible(cpv)) completos++;
        if (!esDatoNoDisponible(organismo)) completos++;
        if (!esDatoNoDisponible(tipoOrganismo)) completos++;
        return completos;
    }

    public boolean tieneDatosFaltantes() {
        return (importe == null && valorEstimado == null)
                || duracionMeses == null
                || esDatoNoDisponible(cpv)
                || esDatoNoDisponible(organismo);
    }

    public static boolean esDatoNoDisponible(String valor) {
        if (valor == null) {
            return true;
        }
        String limpio = valor.trim();
        return limpio.isEmpty()
                || limpio.equals("—")
                || limpio.equals("-")
                || limpio.equalsIgnoreCase(DATO_NO_DISPONIBLE)
                || limpio.equalsIgnoreCase("No disponible");
    }

    @Override
    public String toString() {
        return expediente + " (" + lote + ") - " + objeto;
    }
}
