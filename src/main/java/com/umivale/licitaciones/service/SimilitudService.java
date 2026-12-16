package com.umivale.licitaciones.service;

import com.umivale.licitaciones.model.Licitacion;
import com.umivale.licitaciones.model.ResultadoBusqueda;

import java.text.Normalizer;
import java.util.*;

/**
 * Motor de cálculo de similitud entre una descripción libre de necesidad y una lista de licitaciones.
 *
 * Implementa las reglas acordadas con UMivale (adaptado a v1.3 y Sprint 3):
 * - El tipo de contrato es un filtro obligatorio (si no se elige "Todos").
 * - Horizonte temporal configurable (por defecto desde enero de 2024).
 * - Pesos orientativos configurables (objeto ~50%, CPV ~15%, importe VE ~15%, organismo ~10%, antigüedad ~10%).
 * - CPV orientativo: nunca excluye ni penaliza por estar fuera de familia 72 (admite múltiples CPV).
 * - Valor Estimado (VE) opcional: se compara solo con VE (nunca se sustituye VE por PBL).
 *   Rango comparable: entre 1/3 y 3x; desviaciones >= 10x se marcan como fuera de orden de magnitud.
 * - Filtro de ámbito/contexto para descartar falsos positivos no-TI o de distinto enfoque.
 * - Nunca se inventan datos faltantes: solo se puntúa con lo disponible y, a igual similitud,
 *   las licitaciones con datos completos aparecen antes que las incompletas.
 */
public class SimilitudService {

    // Pesos orientativos configurables (suman 1.0 = 100%)
    private double pesoObjeto = 0.50;      // Peso principal: parecido del texto del objeto del contrato
    private double pesoCpv = 0.15;         // Peso orientativo del código CPV (solo si hay CPV de referencia)
    private double pesoOrganismo = 0.10;   // Peso del tipo de organismo (prioridad a mutuas y sanidad)
    private double pesoAntiguedad = 0.10;  // Peso de la fecha de publicación (más reciente puntúa mejor)
    private double pesoImporte = 0.15;     // Peso del tamaño económico según Valor Estimado (VE)

    private int anioMinimo = 2024;         // Horizonte temporal por defecto (últimos 3 años desde 2024)
    private double umbralRelevancia = 35.0; // Nota mínima (sobre 100) para etiquetar como "Relevante"

    // Términos físicos, publicitarios o de suscripción ajenos a contratos TI salvo que el usuario los pida
    private static final Set<String> TERMINOS_AJENOS_DOMINIO_TI = Set.of(
            "carteles", "carteleria", "folletos", "vinilos", "publicitario",
            "alumbrado", "frenado", "barreras", "suscripcion", "gartner"
    );

    // Palabras que indican que la búsqueda trata de cumplimiento normativo / gobernanza
    private static final Set<String> TERMINOS_NORMATIVA = Set.of(
            "cumplimiento", "normativo", "normativa", "reglamento", "gobernanza", "ley", "auditoria"
    );

    // Palabras que indican que la búsqueda pertenece al ámbito clínico o sanitario asistencial
    private static final Set<String> TERMINOS_CLINICOS = Set.of(
            "clinica", "clinico", "clinicos", "medica", "medico", "asistencial", "salud", "historia"
    );

    // Palabras vacías comunes que se ignoran al comparar textos para evitar ruido
    private static final Set<String> STOP_WORDS = Set.of(
            "a", "al", "con", "de", "del", "el", "en", "es", "la", "las", "lo", "los",
            "o", "para", "por", "que", "se", "su", "un", "una", "unas", "unos", "y",
            "contrato", "contratacion", "licitacion", "servicio", "servicios"
    );

    /**
     * Grupos de sinónimos del dominio tecnológico para no depender solo de palabras clave exactas.
     * Si dos palabras están en el mismo conjunto, cuentan como coincidencia semántica (0.75).
     */
    private static final List<Set<String>> GRUPOS_SINONIMOS = List.of(
            Set.of("soporte", "atencion", "usuarios", "usuario", "microinformatico", "microinformatica", "puesto", "puestos", "trabajo", "helpdesk", "cau", "sau", "incidencias"),
            Set.of("desarrollo", "software", "aplicaciones", "aplicacion", "programacion", "mantenimiento", "evolutivo", "web", "java", "sistemas"),
            Set.of("seguridad", "ciberseguridad", "auditoria", "ens", "iso", "proteccion", "consultoria", "normativo", "cumplimiento", "reglamento"),
            Set.of("ia", "inteligencia", "artificial", "asesoramiento", "gobernanza", "datos"),
            Set.of("escriba", "asistente", "virtual", "transcripcion", "dictado", "clinica", "medica", "asistencial"),
            Set.of("interfaz", "ui", "ux", "maquetacion", "html", "css", "diseno", "digital"),
            Set.of("cuadro", "mando", "power", "bi", "business", "intelligence", "migracion", "analitica"),
            Set.of("nube", "cloud", "alojamiento", "hosting", "infraestructura", "servidores", "cpd", "backup"),
            Set.of("redes", "red", "comunicaciones", "equipos", "informaticos", "hardware")
    );

    // Getters y setters de configuración (permiten ajustar horizonte, umbral y pesos desde UI o tests)
    public int getAnioMinimo() {
        return anioMinimo;
    }

    public void setAnioMinimo(int anioMinimo) {
        this.anioMinimo = anioMinimo;
    }

    public double getUmbralRelevancia() {
        return umbralRelevancia;
    }

    public void setUmbralRelevancia(double umbralRelevancia) {
        this.umbralRelevancia = umbralRelevancia;
    }

    public void configurarPesos(double pesoObjeto, double pesoCpv, double pesoImporte, double pesoOrganismo, double pesoAntiguedad) {
        this.pesoObjeto = pesoObjeto;
        this.pesoCpv = pesoCpv;
        this.pesoImporte = pesoImporte;
        this.pesoOrganismo = pesoOrganismo;
        this.pesoAntiguedad = pesoAntiguedad;
    }

    /**
     * Busca y ordena licitaciones comparables para una consulta de texto libre (sin VE ni CPV de referencia).
     */
    public List<ResultadoBusqueda> buscarSimilares(String consulta, String tipoContrato, List<Licitacion> licitaciones) {
        return buscarSimilares(consulta, tipoContrato, null, null, licitaciones);
    }

    /**
     * Busca y ordena licitaciones comparables admitiendo Valor Estimado (VE) y CPV de referencia opcionales.
     */
    public List<ResultadoBusqueda> buscarSimilares(
            String consulta,
            String tipoContrato,
            Double valorEstimadoReferencia,
            String cpvReferencia,
            List<Licitacion> licitaciones) {
        // Si no hay texto de búsqueda o no hay licitaciones cargadas, devolvemos lista vacía
        if (consulta == null || consulta.isBlank() || licitaciones == null || licitaciones.isEmpty()) {
            return List.of();
        }

        // Convertimos la consulta del usuario en palabras limpias sin tildes ni stop words
        Set<String> tokensConsulta = tokenizar(consulta);
        if (tokensConsulta.isEmpty()) {
            return List.of();
        }

        // Validamos los parámetros opcionales de referencia (VE > 0 y CPV no vacío)
        Double veRefValido = (valorEstimadoReferencia != null && valorEstimadoReferencia > 0)
                ? valorEstimadoReferencia
                : null;
        String cpvRefLimpio = (!Licitacion.esDatoNoDisponible(cpvReferencia))
                ? cpvReferencia.trim()
                : null;

        List<ResultadoBusqueda> resultados = new ArrayList<>();

        // Recorremos todas las licitaciones aplicando primero los 3 filtros obligatorios
        for (Licitacion lic : licitaciones) {
            // Filtro 1: Tipo de contrato obligatorio (solo se omite si el usuario eligió "Todos")
            if (tipoContrato != null && !tipoContrato.equalsIgnoreCase("Todos")) {
                if (!lic.getTipoContrato().equalsIgnoreCase(tipoContrato)) {
                    continue;
                }
            }

            // Filtro 2: Horizonte temporal configurable (por defecto >= 2024; 2023 o antes queda fuera)
            Integer anio = lic.getAnioPublicacion();
            if (anio != null && anio < anioMinimo) {
                continue;
            }

            // Filtro 3: Si la licitación no tiene objeto del contrato, no se puede valorar similitud
            if (Licitacion.esDatoNoDisponible(lic.getObjeto())) {
                continue;
            }

            // Calculamos la puntuación y explicación de la licitación candidata
            ResultadoBusqueda resultado = evaluarLicitacion(tokensConsulta, veRefValido, cpvRefLimpio, lic);
            // Solo añadimos resultados que tengan alguna relación (> 0%) con la consulta
            if (resultado.getPuntuacionSimilitud() > 0.0) {
                resultados.add(resultado);
            }
        }

        // Ordenamos: 1º mayor similitud, 2º más campos completos (desempate), 3º orden alfabético
        resultados.sort(Comparator
                .comparingDouble(ResultadoBusqueda::getPuntuacionSimilitud).reversed()
                .thenComparing(r -> r.getLicitacion().contarCamposCompletos(), Comparator.reverseOrder())
                .thenComparing(ResultadoBusqueda::getObjeto));

        return resultados;
    }

    /**
     * Evalúa una única licitación frente a los tokens de la consulta y los criterios opcionales (VE y CPV).
     */
    private ResultadoBusqueda evaluarLicitacion(
            Set<String> tokensConsulta,
            Double veRef,
            String cpvRef,
            Licitacion lic) {
        // Tokenizamos el objeto del contrato de la licitación
        Set<String> tokensObjeto = tokenizar(lic.getObjeto());

        // Criterio 1: Objeto y alcance (coincidencias exactas = 1.0, por sinónimo/raíz = 0.75)
        List<String> coincidenciasExactas = new ArrayList<>();
        List<String> coincidenciasSemanticas = new ArrayList<>();

        for (String tokenQ : tokensConsulta) {
            if (tokensObjeto.contains(tokenQ)) {
                coincidenciasExactas.add(tokenQ);
            } else if (coincidePorSinonimo(tokenQ, tokensObjeto)) {
                coincidenciasSemanticas.add(tokenQ);
            }
        }

        double aciertosObjeto = coincidenciasExactas.size() + 0.75 * coincidenciasSemanticas.size();
        double scoreObjeto = Math.min(1.0, aciertosObjeto / tokensConsulta.size());

        // Si no coincide ni una sola palabra ni sinónimo en el objeto, descartamos para evitar ruido
        if (scoreObjeto == 0.0) {
            return new ResultadoBusqueda(lic, 0.0, false, "Sin coincidencia en el objeto del contrato.");
        }

        // Comprobamos si hay un desajuste grave de ámbito (ej. cartelería, alumbrado, jurídico vs clínico)
        String notaAmbito = evaluarDesajusteAmbito(tokensConsulta, tokensObjeto);
        boolean contextoAjeno = (notaAmbito != null);

        // Acumulamos puntuación ponderada y el peso real aplicado (solo sumamos criterios disponibles)
        double sumaPonderada = scoreObjeto * pesoObjeto;
        double pesoAplicado = pesoObjeto;

        // Criterio 2: CPV orientativo (NUNCA penaliza ni excluye por estar fuera de familia 72)
        double scoreCpv = -1.0;
        boolean tieneCpv = !Licitacion.esDatoNoDisponible(lic.getCpv());
        if (tieneCpv && cpvRef != null) {
            scoreCpv = evaluarSimilitudCpv(cpvRef, lic.getCpv());
            sumaPonderada += scoreCpv * pesoCpv;
            pesoAplicado += pesoCpv;
        }

        // Criterio 3: Valor Estimado (VE) opcional (NUNCA se sustituye VE por PBL)
        Double veLic = lic.getValorEstimado();
        boolean fueraDeOrdenMagnitud = false;
        String notaTamano = null;
        if (veRef != null && veLic != null) {
            // Ratio entre el importe mayor y el menor (siempre >= 1.0)
            double ratio = Math.max(veLic, veRef) / Math.min(veLic, veRef);
            double scoreImporte;
            if (ratio <= 3.0) {
                // Rango comparable de UMivale: entre un tercio (1/3x) y el triple (3x)
                scoreImporte = 1.0 - 0.15 * ((ratio - 1.0) / 2.0);
                notaTamano = String.format(Locale.forLanguageTag("es-ES"), "VE en rango comparable (%.1fx).", ratio);
            } else if (ratio <= 5.0) {
                scoreImporte = 0.45;
                notaTamano = String.format(Locale.forLanguageTag("es-ES"), "VE algo alejado (%.1fx).", ratio);
            } else if (ratio < 10.0) {
                scoreImporte = 0.15;
                notaTamano = String.format(Locale.forLanguageTag("es-ES"), "VE muy alejado (%.1fx).", ratio);
            } else {
                // Regla UMivale v1.3: >= 10x mayor o menor es trampa por tamaño (fuera de orden de magnitud)
                scoreImporte = 0.0;
                fueraDeOrdenMagnitud = true;
                String direccion = (veLic < veRef) ? "menor" : "mayor";
                notaTamano = String.format(Locale.forLanguageTag("es-ES"),
                        "Aviso tamaño: VE unas %.0f veces %s que la referencia (fuera de orden de magnitud).",
                        ratio, direccion);
            }
            sumaPonderada += scoreImporte * pesoImporte;
            pesoAplicado += pesoImporte;
        } else if (veRef != null) {
            // Si falta VE en la licitación, informamos pero NO copiamos el PBL
            notaTamano = "VE no disponible en la licitación (no se sustituye por PBL).";
        }

        // Criterio 4: Tipo de organismo (prioridad a mutuas, sanitario y Seguridad Social, sin excluir otros)
        double scoreOrganismo = 0.0;
        boolean tieneOrganismo = !Licitacion.esDatoNoDisponible(lic.getTipoOrganismo())
                || !Licitacion.esDatoNoDisponible(lic.getOrganismo());
        if (tieneOrganismo) {
            scoreOrganismo = evaluarAfinidadOrganismo(lic);
            sumaPonderada += scoreOrganismo * pesoOrganismo;
            pesoAplicado += pesoOrganismo;
        }

        // Criterio 5: Antigüedad / vigencia (contratos más recientes puntúan mejor)
        Integer anio = lic.getAnioPublicacion();
        if (anio != null) {
            double scoreAnio = (anio >= 2026) ? 1.0 : (anio == 2025 ? 0.85 : 0.70);
            sumaPonderada += scoreAnio * pesoAntiguedad;
            pesoAplicado += pesoAntiguedad;
        }

        // Normalizamos la nota a escala 0-100 dividiendo solo entre los pesos de datos disponibles
        double puntuacionFinal = (pesoAplicado > 0) ? (sumaPonderada / pesoAplicado) * 100.0 : 0.0;
        // Si es trampa de tamaño (>= 10x) o de ámbito ajeno, degradamos su puntuación para bajarla en el ranking
        if (fueraDeOrdenMagnitud || contextoAjeno) {
            puntuacionFinal *= 0.45;
        }
        // Redondeamos a 1 decimal
        puntuacionFinal = Math.round(puntuacionFinal * 10.0) / 10.0;

        // Se etiqueta como "Relevante" si no hay trampas, supera el umbral (35%) y al menos 28% de objeto
        boolean esRelevante = !fueraDeOrdenMagnitud
                && !contextoAjeno
                && puntuacionFinal >= umbralRelevancia
                && scoreObjeto >= 0.28;

        // Generamos la frase explicativa para que el usuario entienda la puntuación sin abrir el pliego
        String explicacion = construirExplicacion(
                lic, scoreObjeto, coincidenciasExactas, coincidenciasSemanticas,
                tieneCpv, scoreCpv, scoreOrganismo, notaTamano, notaAmbito, esRelevante
        );

        return new ResultadoBusqueda(lic, puntuacionFinal, esRelevante, explicacion);
    }

    /**
     * Evalúa coincidencia orientativa de CPV admitiendo varios CPV separados por coma.
     * Nunca devuelve 0 ni excluye relevantes con CPV distinto o mal elegido (base neutral 0.50).
     */
    private double evaluarSimilitudCpv(String cpvRef, String cpvLic) {
        String refDigitos = cpvRef.replaceAll("[^0-9]", "");
        if (refDigitos.length() < 2) {
            return 0.5;
        }
        double mejor = 0.5; // Base neutral orientativa: no castiga CPV distinto/mal elegido
        for (String parte : cpvLic.split("[,;/\\s]+")) {
            String digitos = parte.replaceAll("[^0-9]", "");
            if (digitos.length() < 2) {
                continue;
            }
            if (digitos.equals(refDigitos)) {
                return 1.0; // Coincidencia exacta de CPV (8 dígitos)
            }
            if (digitos.length() >= 4 && refDigitos.length() >= 4
                    && digitos.substring(0, 4).equals(refDigitos.substring(0, 4))) {
                mejor = Math.max(mejor, 0.85); // Misma categoría (4 primeros dígitos)
            } else if (digitos.substring(0, 2).equals(refDigitos.substring(0, 2))) {
                mejor = Math.max(mejor, 0.70); // Misma división (2 primeros dígitos)
            }
        }
        return mejor;
    }

    // Asigna mayor afinidad a mutuas colaboradoras, entidades sanitarias y Seguridad Social
    private double evaluarAfinidadOrganismo(Licitacion lic) {
        String combinado = normalizar(lic.getTipoOrganismo() + " " + lic.getOrganismo());
        if (combinado.contains("mutua") || combinado.contains("umivale")
                || combinado.contains("fremap") || combinado.contains("egarsat")
                || combinado.contains("maz") || combinado.contains("ibermutua")
                || combinado.contains("muface") || combinado.contains("seguridad social")) {
            return 1.0;
        }
        if (combinado.contains("sanitari") || combinado.contains("salud") || combinado.contains("hospital")) {
            return 0.9;
        }
        if (combinado.contains("administracion") || combinado.contains("ministerio")
                || combinado.contains("generalitat") || combinado.contains("junta")
                || combinado.contains("diputacion") || combinado.contains("consejo")
                || combinado.contains("confederacion") || combinado.contains("gerencia")) {
            return 0.65;
        }
        return 0.45;
    }

    /**
     * Detecta casos trampa donde hay palabras compartidas pero el ámbito real es completamente distinto.
     * Devuelve un mensaje explicativo si hay desajuste, o null si el ámbito es coherente.
     */
    private String evaluarDesajusteAmbito(Set<String> tokensConsulta, Set<String> tokensObjeto) {
        // 1. Términos físicos, publicitarios o de suscripción ajenos a servicios técnicos TI salvo que se pidan
        for (String terminoAjeno : TERMINOS_AJENOS_DOMINIO_TI) {
            if (tokensObjeto.contains(terminoAjeno) && !tokensConsulta.contains(terminoAjeno)) {
                return "Aviso ámbito: el objeto pertenece a otro contexto (" + terminoAjeno + ").";
            }
        }

        // 2. Si la consulta pide ámbito clínico/asistencial y el objeto es explícitamente jurídico
        boolean consultaClinica = tokensConsulta.stream().anyMatch(TERMINOS_CLINICOS::contains);
        boolean objetoClinico = tokensObjeto.stream().anyMatch(TERMINOS_CLINICOS::contains);
        if (consultaClinica && !objetoClinico && (tokensObjeto.contains("juridico") || tokensObjeto.contains("juridica"))) {
            return "Aviso ámbito: servicio jurídico ajeno al contexto clínico.";
        }

        // 3. Si la consulta pide cumplimiento/normativa/gobernanza pero el objeto trata solo desarrollo/plan distinto
        boolean consultaNormativa = tokensConsulta.stream().anyMatch(TERMINOS_NORMATIVA::contains);
        boolean objetoNormativo = tokensObjeto.stream().anyMatch(t ->
                TERMINOS_NORMATIVA.contains(t) || "plan".equals(t) || "director".equals(t));
        if (consultaNormativa && !objetoNormativo) {
            return "Aviso ámbito: sin foco en cumplimiento normativo o gobernanza.";
        }

        // 4. Si la consulta exige explícitamente Inteligencia Artificial (IA) pero el objeto trata otra norma sin IA
        boolean consultaIa = tokensConsulta.contains("ia")
                || (tokensConsulta.contains("inteligencia") && tokensConsulta.contains("artificial"));
        boolean objetoIa = tokensObjeto.contains("ia")
                || (tokensObjeto.contains("inteligencia") && tokensObjeto.contains("artificial"));
        if (consultaIa && !objetoIa) {
            return "Aviso ámbito: trata otro ámbito técnico/normativo sin foco en IA.";
        }

        return null;
    }

    /**
     * Construye la explicación legible que aparece en el recuadro inferior de la interfaz.
     */
    private String construirExplicacion(
            Licitacion lic,
            double scoreObjeto,
            List<String> exactas,
            List<String> semanticas,
            boolean tieneCpv,
            double scoreCpv,
            double scoreOrganismo,
            String notaTamano,
            String notaAmbito,
            boolean esRelevante) {

        StringBuilder sb = new StringBuilder();
        sb.append(esRelevante ? "[Relevante] " : "[Menos parecida] ");

        if (!exactas.isEmpty()) {
            sb.append("Coincidencia directa en objeto: ").append(String.join(", ", exactas)).append(". ");
        }
        if (!semanticas.isEmpty()) {
            sb.append("Coincidencia por sinónimos/contexto: ").append(String.join(", ", semanticas)).append(". ");
        }
        sb.append(String.format(Locale.forLanguageTag("es-ES"), "Afinidad de objeto: %.0f%%. ", scoreObjeto * 100));

        // Si pertenece a un lote concreto, indicamos que se evalúa como unidad independiente
        if (!"Único".equalsIgnoreCase(lic.getLote())) {
            sb.append("Unidad comparable: ").append(lic.getLote()).append(" del expediente ").append(lic.getExpediente()).append(". ");
        }

        if (tieneCpv) {
            sb.append("CPV ").append(lic.getCpv());
            if (scoreCpv >= 0.85) {
                sb.append(" (coincide con CPV de referencia)");
            } else {
                sb.append(" (orientativo, sin penalización)");
            }
            sb.append(". ");
        } else {
            sb.append("CPV no disponible. ");
        }

        if (notaTamano != null) {
            sb.append(notaTamano).append(" ");
        }
        if (notaAmbito != null) {
            sb.append(notaAmbito).append(" ");
        }

        if (scoreOrganismo >= 0.9) {
            sb.append("Organismo altamente comparable (").append(lic.getOrganismo()).append("). ");
        } else if (!Licitacion.esDatoNoDisponible(lic.getOrganismo())) {
            sb.append("Organismo: ").append(lic.getOrganismo()).append(". ");
        }

        if (lic.tieneDatosFaltantes()) {
            sb.append("Aviso: contiene algún dato no disponible (valorada solo con información confirmada).");
        }

        return sb.toString().trim();
    }

    // Comprueba si un token de la consulta coincide con alguno del objeto vía sinónimos o raíz común (>= 5 letras)
    private boolean coincidePorSinonimo(String tokenConsulta, Set<String> tokensObjeto) {
        for (Set<String> grupo : GRUPOS_SINONIMOS) {
            if (grupo.contains(tokenConsulta)) {
                for (String tokenObj : tokensObjeto) {
                    if (grupo.contains(tokenObj)) {
                        return true;
                    }
                }
            }
        }
        // Coincidencia por raíz común (>= 5 caracteres) para plurales o derivaciones simples (ej. "soporta"/"soporte")
        if (tokenConsulta.length() >= 5) {
            String raiz = tokenConsulta.substring(0, 5);
            for (String tokenObj : tokensObjeto) {
                if (tokenObj.length() >= 5 && tokenObj.startsWith(raiz)) {
                    return true;
                }
            }
        }
        return false;
    }

    // Divide un texto normalizado en palabras únicas de 2 o más letras ignorando stop words
    private Set<String> tokenizar(String texto) {
        String limpio = normalizar(texto);
        Set<String> tokens = new LinkedHashSet<>();
        for (String palabra : limpio.split("\\s+")) {
            if (palabra.length() >= 2 && !STOP_WORDS.contains(palabra)) {
                tokens.add(palabra);
            }
        }
        return tokens;
    }

    // Convierte a minúsculas, elimina tildes y sustituye signos de puntuación por espacios
    private String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String sinTildes = Normalizer.normalize(texto.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return sinTildes.replaceAll("[^a-z0-9\\s]", " ").trim();
    }
}
