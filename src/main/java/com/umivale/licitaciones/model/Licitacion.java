package com.umivale.licitaciones.model;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Representa una licitación pública (o un lote independiente de una licitación)
 * procedente de la Plataforma de Contratación del Sector Público (PLACSP).
 */
public class Licitacion {

    // Texto estándar que se muestra siempre que falte un dato (regla: nunca inventar valores)
    public static final String DATO_NO_DISPONIBLE = "Dato no disponible";

    // Atributos inmutables (final) de cada licitación o lote
    private final String expediente;       // Código oficial del expediente (ej. SER-26-0171-MIC)
    private final String objeto;           // Descripción del contrato
    private final String lote;             // Número de lote (Lote 1, Lote 2) o "Único" si no hay lotes
    private final String tipoContrato;     // Servicios, Suministros u Obras
    private final String cpv;              // Código(s) CPV de clasificación del contrato
    private final String organismo;        // Entidad pública o mutua que licita
    private final String tipoOrganismo;    // Mutua, Sanitario, Administración General, etc.
    private final Double importe;          // Presupuesto Base de Licitación (PBL) sin IVA; null si falta
    private final Double valorEstimado;    // Valor Estimado (VE) sin IVA; null si falta (nunca se copia del PBL)
    private final Integer duracionMeses;   // Duración en meses; null si no consta
    private final String fechaPublicacion; // Fecha tal como viene del CSV (ISO, dd/MM/yyyy o año)
    private final String enlacePlacsp;     // URL oficial de la ficha en PLACSP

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
        // Normalizamos cada texto: si viene vacío, nulo o con guion, se guarda "Dato no disponible"
        this.expediente = normalizarTexto(expediente);
        this.objeto = normalizarTexto(objeto);
        // Si no se especifica lote, asumimos que es un contrato de lote único
        this.lote = normalizarLote(lote);
        this.tipoContrato = normalizarTexto(tipoContrato);
        this.cpv = normalizarTexto(cpv);
        this.organismo = normalizarTexto(organismo);
        this.tipoOrganismo = normalizarTexto(tipoOrganismo);
        // Solo guardamos números positivos; si son null o <= 0 se quedan en null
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
        // Reutilizamos el constructor completo pasando null en VE y "Dato no disponible" en el enlace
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
        // Convertimos el presupuesto en texto a Double y rellenamos el resto como "Dato no disponible"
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

    // Si el texto está vacío o no disponible, devuelve la constante estándar; si no, limpia espacios
    private static String normalizarTexto(String valor) {
        if (esDatoNoDisponible(valor)) {
            return DATO_NO_DISPONIBLE;
        }
        return valor.trim();
    }

    // Si el lote viene vacío o no disponible, se asigna "Único"
    private static String normalizarLote(String valor) {
        if (esDatoNoDisponible(valor)) {
            return "Único";
        }
        return valor.trim();
    }

    /**
     * Convierte una cadena de dinero o número a Double (quitando €, espacios y cambiando coma por punto).
     * Devuelve null si el texto no es un número positivo válido.
     */
    public static Double parsearDouble(String texto) {
        if (texto == null) {
            return null;
        }
        // Quitamos el símbolo del euro y espacios en blanco
        String limpio = texto.trim().replace("€", "").replace(" ", "");
        if (esDatoNoDisponible(limpio)) {
            return null;
        }
        try {
            // Convertimos coma decimal española a punto y parseamos
            double valor = Double.parseDouble(limpio.replace(",", "."));
            return valor > 0 ? valor : null;
        } catch (NumberFormatException e) {
            // Si el usuario escribió letras o algo inválido, devolvemos null sin romper el programa
            return null;
        }
    }

    /**
     * Convierte una cadena a entero positivo (para duración en meses). Devuelve null si no es válido.
     */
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

    // Getters básicos de acceso a los atributos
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

    // Getters formateados para mostrar directamente en la interfaz gráfica (con € o "Dato no disponible")
    public String getImporteFormateado() {
        return formatearMoneda(importe);
    }

    public String getValorEstimadoFormateado() {
        return formatearMoneda(valorEstimado);
    }

    // Formatea un número como moneda en formato español (ej. 145.000,00 €) o devuelve "Dato no disponible"
    private static String formatearMoneda(Double cantidad) {
        if (cantidad == null) {
            return DATO_NO_DISPONIBLE;
        }
        NumberFormat formato = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES"));
        return formato.format(cantidad);
    }

    // Devuelve la duración legible ("1 mes", "24 meses") o "Dato no disponible"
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
            // Formato ISO (2026-02-15) o solo año (2026): cogemos los 4 primeros dígitos
            if (limpia.matches("^\\d{4}(-\\d{2}-\\d{2})?$")) {
                return Integer.parseInt(limpia.substring(0, 4));
            }
            // Formato español PLACSP (18/06/2026 o 18-06-2026): cogemos los 4 últimos dígitos
            if (limpia.matches("^\\d{2}[/-]\\d{2}[/-]\\d{4}$")) {
                return Integer.parseInt(limpia.substring(6, 10));
            }
            return null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Indica cuántos campos opcionales clave tienen información real (regla de desempate de UMivale:
     * a igual similitud, aparecen primero las licitaciones más completas).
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

    // Devuelve true si falta alguno de los datos principales (para avisar en la explicación)
    public boolean tieneDatosFaltantes() {
        return (importe == null && valorEstimado == null)
                || duracionMeses == null
                || esDatoNoDisponible(cpv)
                || esDatoNoDisponible(organismo);
    }

    /**
     * Comprueba si una cadena representa un valor ausente (nulo, vacío, guion o "Dato no disponible").
     */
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
