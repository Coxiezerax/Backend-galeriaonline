package com.elcoxie.backend_tienda.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FarmaciasService {

    private static final String JSON_PATH = "farmacias_minsal.json";

    // Cache en memoria
    private List<Map<String, Object>> cacheTodas;
    private long lastFetchTime = 0;
    private static final long CACHE_DURATION = 3600000; // 1 hora

    /**
     * Carga TODAS las farmacias desde el JSON local del classpath.
     * Usa un cache simple en memoria para no leer el archivo en cada request.
     */
    private List<Map<String, Object>> cargarTodasDesdeJson() {
        try {
            // Si el cache es válido, lo usamos
            if (cacheTodas != null &&
                    (System.currentTimeMillis() - lastFetchTime) < CACHE_DURATION) {
                return cacheTodas;
            }

            ClassPathResource resource = new ClassPathResource(JSON_PATH);
            try (InputStream is = resource.getInputStream()) {
                String json = new String(is.readAllBytes(), StandardCharsets.UTF_8);

                ObjectMapper mapper = new ObjectMapper();
                List<Map<String, Object>> lista = mapper.readValue(
                        json,
                        new TypeReference<List<Map<String, Object>>>() {}
                );

                this.cacheTodas = lista;
                this.lastFetchTime = System.currentTimeMillis();

                System.out.println("✅ Farmacias cargadas desde JSON local. Total: " + lista.size());
                return lista;
            }
        } catch (Exception e) {
            System.err.println("❌ Error leyendo JSON local de farmacias: "
                    + e.getClass().getSimpleName() + " - " + e.getMessage());
            if (cacheTodas != null) return cacheTodas;
            return List.of();
        }
    }

    /**
     * Devuelve la "base" de farmacias:
     *  - Si el JSON tiene registros para la fecha de HOY (hora Chile), devuelve solo esos.
     *  - Si NO hay ninguna farmacia para hoy, devuelve TODAS las farmacias del JSON.
     */
    private List<Map<String, Object>> obtenerBaseHoyOFallback() {
        String hoyIso = LocalDate.now(ZoneId.of("America/Santiago"))
                .format(DateTimeFormatter.ISO_LOCAL_DATE);

        List<Map<String, Object>> todas = cargarTodasDesdeJson();

        // Filtramos solo las que tengan la fecha de HOY
        List<Map<String, Object>> soloHoy = todas.stream()
                .filter(f -> hoyIso.equals(String.valueOf(f.get("fecha"))))
                .collect(Collectors.toList());

        if (soloHoy.isEmpty()) {
            System.out.println("⚠️ No hay farmacias para la fecha " + hoyIso +
                    ". Devolviendo todas las del JSON (" + todas.size() + ").");
            return todas;
        }

        return soloHoy;
    }

    /**
     * Endpoint principal: devuelve farmacias "de turno".
     * En la práctica:
     *  - hoy si hay registros para hoy
     *  - o todas si el JSON es de otra fecha.
     */
    public List<Map<String, Object>> obtenerFarmacias() {
        return obtenerBaseHoyOFallback();
    }

    /**
     * Si alguna vez quieres todas sin filtrar ni por fecha.
     */
    public List<Map<String, Object>> obtenerTodasSinFiltrar() {
        return cargarTodasDesdeJson();
    }

    // ───────────── FILTROS ─────────────

    /**
     * Filtra por código de región (fk_region) sobre la base de hoy/fallback.
     */
    public List<Map<String, Object>> filtrarPorRegion(String region) {
        String regionNormalizada = region == null ? "" : region.trim();

        return obtenerBaseHoyOFallback().stream()
                .filter(f -> f.get("fk_region") != null
                        && f.get("fk_region").toString().equals(regionNormalizada))
                .collect(Collectors.toList());
    }

    /**
     * Filtra por región + nombre de comuna sobre la base de hoy/fallback.
     */
    public List<Map<String, Object>> filtrarPorRegionYComuna(String region, String comuna) {
        String regionNormalizada = region == null ? "" : region.trim();
        String comunaNormalizada = comuna == null ? "" : comuna.trim();

        return obtenerBaseHoyOFallback().stream()
                .filter(f -> f.get("fk_region") != null
                        && f.get("fk_region").toString().equals(regionNormalizada))
                .filter(f -> f.get("comuna_nombre") != null
                        && f.get("comuna_nombre").toString().equalsIgnoreCase(comunaNormalizada))
                .collect(Collectors.toList());
    }

    /**
     * Filtra por fecha exacta sobre todas las farmacias del JSON.
     * (Sin la lógica de fallback.)
     */
    public List<Map<String, Object>> filtrarPorFecha(String fecha) {
        String fechaNormalizada = fecha == null ? "" : fecha.trim();

        return cargarTodasDesdeJson().stream()
                .filter(f -> f.get("fecha") != null
                        && f.get("fecha").toString().equals(fechaNormalizada))
                .collect(Collectors.toList());
    }

    /**
     * Devuelve la lista de códigos de región únicos presentes en la base hoy/fallback.
     */
    public List<String> obtenerRegiones() {
        return obtenerBaseHoyOFallback().stream()
                .map(f -> f.get("fk_region"))
                .filter(Objects::nonNull)
                .map(Object::toString)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Devuelve comunas únicas para una región dada sobre la base hoy/fallback.
     */
    public List<String> obtenerComunasPorRegion(String region) {
        String regionNormalizada = region == null ? "" : region.trim();

        return obtenerBaseHoyOFallback().stream()
                .filter(f -> f.get("fk_region") != null
                        && f.get("fk_region").toString().equals(regionNormalizada))
                .map(f -> f.get("comuna_nombre"))
                .filter(Objects::nonNull)
                .map(Object::toString)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /**
     * Devuelve todas las fechas distintas presentes en el JSON,
     * ordenadas de más reciente a más antigua.
     */
    public List<String> obtenerFechas() {
        return cargarTodasDesdeJson().stream()
                .map(f -> f.get("fecha"))
                .filter(Objects::nonNull)
                .map(Object::toString)
                .distinct()
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());
    }
}
