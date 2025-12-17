package com.elcoxie.backend_tienda.controller;

import com.elcoxie.backend_tienda.service.FarmaciasService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/farmacias")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(
    name = "Farmacias de Turno",
    description = "Endpoints para consultar farmacias de turno (datos desde JSON local del MINSAL)"
)
public class FarmaciasController {

    private final FarmaciasService farmaciasService;

    public FarmaciasController(FarmaciasService farmaciasService) {
        this.farmaciasService = farmaciasService;
    }

    /**
     * Devuelve TODAS las farmacias (sin filtros).
     */
    @GetMapping
    @Operation(
        summary = "Obtener farmacias de turno",
        description = "Obtiene la lista de todas las farmacias de turno desde el archivo JSON local"
    )
    public ResponseEntity<List<Map<String, Object>>> obtenerFarmacias() {
        List<Map<String, Object>> farmacias = farmaciasService.obtenerFarmacias();
        return ResponseEntity.ok(farmacias);
    }

    /**
     * Filtra por código de región (fk_region).
     */
    @GetMapping("/region/{region}")
    @Operation(
        summary = "Filtrar farmacias por región",
        description = "Obtiene las farmacias de turno filtradas por código de región (fk_region)"
    )
    public ResponseEntity<List<Map<String, Object>>> obtenerPorRegion(
            @Parameter(description = "Código de la región, por ejemplo \"6\"")
            @PathVariable String region) {

        List<Map<String, Object>> farmacias = farmaciasService.filtrarPorRegion(region);
        return ResponseEntity.ok(farmacias);
    }

    /**
     * Filtra por región + comuna.
     */
    @GetMapping("/region/{region}/comuna/{comuna}")
    @Operation(
        summary = "Filtrar farmacias por región y comuna",
        description = "Obtiene las farmacias de turno filtradas por región (fk_region) y nombre de comuna"
    )
    public ResponseEntity<List<Map<String, Object>>> obtenerPorRegionYComuna(
            @Parameter(description = "Código de la región")
            @PathVariable String region,
            @Parameter(description = "Nombre de la comuna (tal como viene en el JSON)")
            @PathVariable String comuna) {

        List<Map<String, Object>> farmacias =
                farmaciasService.filtrarPorRegionYComuna(region, comuna);
        return ResponseEntity.ok(farmacias);
    }

    /**
     * Filtra por fecha (si el JSON trae un campo "fecha").
     */
    @GetMapping("/fecha/{fecha}")
    @Operation(
        summary = "Filtrar farmacias por fecha",
        description = "Obtiene las farmacias de turno filtradas por fecha (YYYY-MM-DD) si el JSON tiene ese campo"
    )
    public ResponseEntity<List<Map<String, Object>>> obtenerPorFecha(
            @Parameter(description = "Fecha en formato YYYY-MM-DD")
            @PathVariable String fecha) {

        List<Map<String, Object>> farmacias = farmaciasService.filtrarPorFecha(fecha);
        return ResponseEntity.ok(farmacias);
    }

    /**
     * Devuelve la lista de códigos de región presentes en el JSON.
     */
    @GetMapping("/regiones")
    @Operation(
        summary = "Obtener regiones disponibles",
        description = "Obtiene la lista de códigos de regiones únicos presentes en el JSON"
    )
    public ResponseEntity<List<String>> obtenerRegiones() {
        List<String> regiones = farmaciasService.obtenerRegiones();
        return ResponseEntity.ok(regiones);
    }
}
