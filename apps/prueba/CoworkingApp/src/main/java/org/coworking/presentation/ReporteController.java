package org.coworking.presentation;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.coworking.domain.dto.ReporteDTO;
import org.coworking.domain.service.ReporteService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador REST para operaciones de reportes
 */
@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Reportes", description = "API para gestión de reportes del sistema de coworking")
public class ReporteController {

    private final ReporteService reporteService;

    @PostMapping
    @Operation(summary = "Crear un nuevo reporte", description = "Crea un nuevo reporte en el sistema")
    public ResponseEntity<ReporteDTO> createReporte(@RequestBody ReporteDTO reporteDTO) {
        log.info("Solicitud para crear reporte de tipo: {}", reporteDTO.getTipo());

        ReporteDTO createdReporte = reporteService.createReporte(reporteDTO);

        log.info("Reporte creado exitosamente con ID: {}", createdReporte.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(createdReporte);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener reporte por ID", description = "Obtiene un reporte específico por su ID")
    public ResponseEntity<ReporteDTO> getReporteById(
            @Parameter(description = "ID del reporte") @PathVariable Long id) {
        log.info("Solicitud para obtener reporte con ID: {}", id);

        ReporteDTO reporte = reporteService.getReporteById(id);

        log.info("Reporte encontrado con ID: {}", id);
        return ResponseEntity.ok(reporte);
    }

    @GetMapping
    @Operation(summary = "Obtener todos los reportes", description = "Obtiene una lista de todos los reportes")
    public ResponseEntity<List<ReporteDTO>> getAllReportes() {
        log.info("Solicitud para obtener todos los reportes");

        List<ReporteDTO> reportes = reporteService.getAllReportes();

        log.info("Se encontraron {} reportes", reportes.size());
        return ResponseEntity.ok(reportes);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar reporte", description = "Actualiza un reporte existente")
    public ResponseEntity<ReporteDTO> updateReporte(
            @Parameter(description = "ID del reporte") @PathVariable Long id,
            @RequestBody ReporteDTO reporteDTO) {
        log.info("Solicitud para actualizar reporte con ID: {}", id);

        ReporteDTO updatedReporte = reporteService.updateReporte(id, reporteDTO);

        log.info("Reporte actualizado exitosamente con ID: {}", id);
        return ResponseEntity.ok(updatedReporte);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar reporte", description = "Elimina un reporte por su ID")
    public ResponseEntity<Void> deleteReporte(
            @Parameter(description = "ID del reporte") @PathVariable Long id) {
        log.info("Solicitud para eliminar reporte con ID: {}", id);

        reporteService.deleteReporte(id);

        log.info("Reporte eliminado exitosamente con ID: {}", id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tipo/{tipo}")
    @Operation(summary = "Obtener reportes por tipo", description = "Obtiene reportes filtrados por tipo")
    public ResponseEntity<List<ReporteDTO>> getReportesByTipo(
            @Parameter(description = "Tipo de reporte") @PathVariable String tipo) {
        log.info("Solicitud para obtener reportes de tipo: {}", tipo);

        List<ReporteDTO> reportes = reporteService.getReportesByTipo(tipo);

        log.info("Se encontraron {} reportes de tipo {}", reportes.size(), tipo);
        return ResponseEntity.ok(reportes);
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Obtener reportes por usuario", description = "Obtiene reportes generados por un usuario específico")
    public ResponseEntity<List<ReporteDTO>> getReportesByUsuario(
            @Parameter(description = "ID del usuario") @PathVariable Long usuarioId) {
        log.info("Solicitud para obtener reportes del usuario: {}", usuarioId);

        List<ReporteDTO> reportes = reporteService.getReportesByGeneradoPor(usuarioId);

        log.info("Se encontraron {} reportes del usuario {}", reportes.size(), usuarioId);
        return ResponseEntity.ok(reportes);
    }

    @GetMapping("/fecha")
    @Operation(summary = "Obtener reportes por rango de fechas", description = "Obtiene reportes generados en un rango de fechas")
    public ResponseEntity<List<ReporteDTO>> getReportesByFecha(
            @Parameter(description = "Fecha de inicio") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @Parameter(description = "Fecha de fin") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin) {
        log.info("Solicitud para obtener reportes entre fechas: {} - {}", fechaInicio, fechaFin);

        List<ReporteDTO> reportes = reporteService.getReportesByFechaGeneracionBetween(fechaInicio, fechaFin);

        log.info("Se encontraron {} reportes en el rango de fechas", reportes.size());
        return ResponseEntity.ok(reportes);
    }

    @GetMapping("/tipo/{tipo}/usuario/{usuarioId}")
    @Operation(summary = "Obtener reportes por tipo y usuario", description = "Obtiene reportes filtrados por tipo y usuario")
    public ResponseEntity<List<ReporteDTO>> getReportesByTipoAndUsuario(
            @Parameter(description = "Tipo de reporte") @PathVariable String tipo,
            @Parameter(description = "ID del usuario") @PathVariable Long usuarioId) {
        log.info("Solicitud para obtener reportes de tipo {} del usuario {}", tipo, usuarioId);

        List<ReporteDTO> reportes = reporteService.getReportesByTipoAndGeneradoPor(tipo, usuarioId);

        log.info("Se encontraron {} reportes de tipo {} del usuario {}", reportes.size(), tipo, usuarioId);
        return ResponseEntity.ok(reportes);
    }

    @PostMapping("/generar/uso-recursos")
    @Operation(summary = "Generar reporte de uso de recursos", description = "Genera un reporte de uso de recursos en un período específico")
    public ResponseEntity<ReporteDTO> generarReporteUsoRecursos(
            @Parameter(description = "Fecha de inicio") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @Parameter(description = "Fecha de fin") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin,
            @Parameter(description = "ID del usuario generador") @RequestParam Long generadoPor) {
        log.info("Solicitud para generar reporte de uso de recursos: {} - {}", fechaInicio, fechaFin);

        ReporteDTO reporte = reporteService.generarReporteUsoRecursos(fechaInicio, fechaFin, generadoPor);

        log.info("Reporte de uso de recursos generado exitosamente con ID: {}", reporte.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(reporte);
    }

    @PostMapping("/generar/ingresos")
    @Operation(summary = "Generar reporte de ingresos", description = "Genera un reporte de ingresos en un período específico")
    public ResponseEntity<ReporteDTO> generarReporteIngresos(
            @Parameter(description = "Fecha de inicio") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @Parameter(description = "Fecha de fin") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin,
            @Parameter(description = "ID del usuario generador") @RequestParam Long generadoPor) {
        log.info("Solicitud para generar reporte de ingresos: {} - {}", fechaInicio, fechaFin);

        ReporteDTO reporte = reporteService.generarReporteIngresos(fechaInicio, fechaFin, generadoPor);

        log.info("Reporte de ingresos generado exitosamente con ID: {}", reporte.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(reporte);
    }

    @PostMapping("/generar/ocupacion")
    @Operation(summary = "Generar reporte de ocupación", description = "Genera un reporte de ocupación en un período específico")
    public ResponseEntity<ReporteDTO> generarReporteOcupacion(
            @Parameter(description = "Fecha de inicio") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @Parameter(description = "Fecha de fin") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin,
            @Parameter(description = "ID del usuario generador") @RequestParam Long generadoPor) {
        log.info("Solicitud para generar reporte de ocupación: {} - {}", fechaInicio, fechaFin);

        ReporteDTO reporte = reporteService.generarReporteOcupacion(fechaInicio, fechaFin, generadoPor);

        log.info("Reporte de ocupación generado exitosamente con ID: {}", reporte.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(reporte);
    }

    @PostMapping("/generar/usuarios")
    @Operation(summary = "Generar reporte de usuarios", description = "Genera un reporte de usuarios en un período específico")
    public ResponseEntity<ReporteDTO> generarReporteUsuarios(
            @Parameter(description = "Fecha de inicio") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @Parameter(description = "Fecha de fin") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin,
            @Parameter(description = "ID del usuario generador") @RequestParam Long generadoPor) {
        log.info("Solicitud para generar reporte de usuarios: {} - {}", fechaInicio, fechaFin);

        ReporteDTO reporte = reporteService.generarReporteUsuarios(fechaInicio, fechaFin, generadoPor);

        log.info("Reporte de usuarios generado exitosamente con ID: {}", reporte.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(reporte);
    }

    @GetMapping("/recientes")
    @Operation(summary = "Obtener reportes recientes", description = "Obtiene reportes generados en los últimos 30 días")
    public ResponseEntity<List<ReporteDTO>> getReportesRecientes() {
        log.info("Solicitud para obtener reportes recientes");

        List<ReporteDTO> reportes = reporteService.getReportesRecientes();

        log.info("Se encontraron {} reportes recientes", reportes.size());
        return ResponseEntity.ok(reportes);
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar reportes por título", description = "Busca reportes que contengan el texto especificado en el título")
    public ResponseEntity<List<ReporteDTO>> buscarReportesPorTitulo(
            @Parameter(description = "Texto a buscar en el título") @RequestParam String titulo) {
        log.info("Solicitud para buscar reportes con título: {}", titulo);

        List<ReporteDTO> reportes = reporteService.buscarReportesPorTitulo(titulo);

        log.info("Se encontraron {} reportes que coinciden con el título '{}'", reportes.size(), titulo);
        return ResponseEntity.ok(reportes);
    }

    @GetMapping("/estadisticas/tipo")
    @Operation(summary = "Obtener estadísticas por tipo", description = "Obtiene estadísticas de reportes agrupados por tipo")
    public ResponseEntity<List<Object[]>> getEstadisticasPorTipo() {
        log.info("Solicitud para obtener estadísticas por tipo de reporte");

        List<Object[]> estadisticas = reporteService.getEstadisticasPorTipo();

        log.info("Se obtuvieron estadísticas para {} tipos de reporte", estadisticas.size());
        return ResponseEntity.ok(estadisticas);
    }

    @GetMapping("/count")
    @Operation(summary = "Contar total de reportes", description = "Obtiene el número total de reportes en el sistema")
    public ResponseEntity<Long> getTotalReportes() {
        log.info("Solicitud para contar total de reportes");

        long total = reporteService.getTotalReportes();

        log.info("Total de reportes en el sistema: {}", total);
        return ResponseEntity.ok(total);
    }

    @GetMapping("/count/tipo/{tipo}")
    @Operation(summary = "Contar reportes por tipo", description = "Obtiene el número de reportes de un tipo específico")
    public ResponseEntity<Long> getTotalReportesPorTipo(
            @Parameter(description = "Tipo de reporte") @PathVariable String tipo) {
        log.info("Solicitud para contar reportes de tipo: {}", tipo);

        long total = reporteService.getTotalReportesPorTipo(tipo);

        log.info("Total de reportes de tipo {}: {}", tipo, total);
        return ResponseEntity.ok(total);
    }
}
