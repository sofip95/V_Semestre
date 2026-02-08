package org.coworking.domain.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.coworking.domain.dto.ReporteDTO;
import org.coworking.domain.service.PagoService;
import org.coworking.domain.service.ReporteService;
import org.coworking.domain.service.ReservaService;
import org.coworking.domain.service.SuscripcionService;
import org.coworking.domain.service.UsuarioService;
import org.coworking.persistence.dao.ReporteDAO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementación del servicio de reportes
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ReporteServiceImpl implements ReporteService {

    private final ReporteDAO reporteDAO;
    private final ReservaService reservaService;
    private final PagoService pagoService;
    private final SuscripcionService suscripcionService;
    private final UsuarioService usuarioService;
    private final ObjectMapper objectMapper;

    @Override
    public ReporteDTO createReporte(ReporteDTO reporteDTO) {
        log.info("Creando nuevo reporte de tipo: {}", reporteDTO.getTipo());

        // Validar datos del reporte
        validateReporteData(reporteDTO);

        // Establecer valores por defecto
        reporteDTO.setFechaGeneracion(LocalDateTime.now());
        reporteDTO.setCreatedAt(LocalDateTime.now());
        reporteDTO.setUpdatedAt(LocalDateTime.now());

        ReporteDTO createdReporte = reporteDAO.save(reporteDTO);
        log.info("Reporte creado exitosamente con ID: {}", createdReporte.getId());

        return createdReporte;
    }

    @Override
    @Transactional(readOnly = true)
    public ReporteDTO getReporteById(Long id) {
        log.debug("Buscando reporte por ID: {}", id);

        return reporteDAO.findById(id)
                .orElseThrow(() -> {
                    log.warn("Reporte no encontrado con ID: {}", id);
                    return new RuntimeException("Reporte no encontrado con ID: " + id);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReporteDTO> getAllReportes() {
        log.debug("Obteniendo todos los reportes");
        return reporteDAO.findAll();
    }

    @Override
    public ReporteDTO updateReporte(Long id, ReporteDTO reporteDTO) {
        log.info("Actualizando reporte ID: {}", id);

        // Verificar que el reporte existe
        getReporteById(id);

        // Validar datos de actualización
        validateReporteUpdateData(reporteDTO);

        reporteDTO.setUpdatedAt(LocalDateTime.now());

        ReporteDTO updatedReporte = reporteDAO.update(id, reporteDTO)
                .orElseThrow(() -> new RuntimeException("Error al actualizar reporte"));

        log.info("Reporte actualizado exitosamente ID: {}", id);
        return updatedReporte;
    }

    @Override
    public void deleteReporte(Long id) {
        log.info("Eliminando reporte ID: {}", id);

        // Verificar que el reporte existe
        getReporteById(id);

        boolean deleted = reporteDAO.deleteById(id);
        if (!deleted) {
            throw new RuntimeException("Error al eliminar reporte con ID: " + id);
        }

        log.info("Reporte eliminado exitosamente ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReporteDTO> getReportesByTipo(String tipo) {
        log.debug("Buscando reportes por tipo: {}", tipo);

        if (tipo == null || tipo.trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de reporte no puede estar vacío");
        }

        return reporteDAO.findByTipo(tipo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReporteDTO> getReportesByGeneradoPor(Long generadoPor) {
        log.debug("Buscando reportes por usuario ID: {}", generadoPor);

        if (generadoPor == null) {
            throw new IllegalArgumentException("El ID del usuario no puede ser nulo");
        }

        return reporteDAO.findByGeneradoPor(generadoPor);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReporteDTO> getReportesByFechaGeneracionBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        log.debug("Buscando reportes entre fechas: {} - {}", fechaInicio, fechaFin);

        if (fechaInicio == null || fechaFin == null) {
            throw new IllegalArgumentException("Las fechas no pueden ser nulas");
        }

        if (fechaInicio.isAfter(fechaFin)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha de fin");
        }

        return reporteDAO.findByFechaGeneracionBetween(fechaInicio, fechaFin);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReporteDTO> getReportesByTipoAndGeneradoPor(String tipo, Long generadoPor) {
        log.debug("Buscando reportes por tipo: {} y usuario: {}", tipo, generadoPor);

        if (tipo == null || tipo.trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de reporte no puede estar vacío");
        }

        if (generadoPor == null) {
            throw new IllegalArgumentException("El ID del usuario no puede ser nulo");
        }

        return reporteDAO.findByTipoAndGeneradoPor(tipo, generadoPor);
    }

    @Override
    public ReporteDTO generarReporteUsoRecursos(LocalDateTime fechaInicio, LocalDateTime fechaFin, Long generadoPor) {
        log.info("Generando reporte de uso de recursos para período: {} - {}", fechaInicio, fechaFin);

        // Placeholder - lógica simplificada para el ejemplo
        int totalReservas = 0;
        BigDecimal totalHoras = BigDecimal.ZERO;

        // Crear datos del reporte
        Map<String, Object> datos = new HashMap<>();
        datos.put("totalReservas", totalReservas);
        datos.put("totalHoras", totalHoras);
        datos.put("reservasPorRecurso", new HashMap<>());
        datos.put("reservasPorUsuario", new HashMap<>());

        return crearReporte("USO_RECURSOS", "Reporte de Uso de Recursos", fechaInicio, fechaFin,
                totalHoras, totalReservas, datos, generadoPor);
    }

    @Override
    public ReporteDTO generarReporteIngresos(LocalDateTime fechaInicio, LocalDateTime fechaFin, Long generadoPor) {
        log.info("Generando reporte de ingresos para período: {} - {}", fechaInicio, fechaFin);

        // Placeholder - lógica simplificada para el ejemplo
        BigDecimal totalIngresos = BigDecimal.ZERO;
        int totalPagos = 0;

        // Crear datos del reporte
        Map<String, Object> datos = new HashMap<>();
        datos.put("totalIngresos", totalIngresos);
        datos.put("totalPagos", totalPagos);
        datos.put("ingresosPorMetodo", new HashMap<>());
        datos.put("ingresosPorSuscripcion", new HashMap<>());

        return crearReporte("INGRESOS", "Reporte de Ingresos", fechaInicio, fechaFin,
                totalIngresos, totalPagos, datos, generadoPor);
    }

    @Override
    public ReporteDTO generarReporteOcupacion(LocalDateTime fechaInicio, LocalDateTime fechaFin, Long generadoPor) {
        log.info("Generando reporte de ocupación para período: {} - {}", fechaInicio, fechaFin);

        // Placeholder - lógica simplificada para el ejemplo
        int totalReservas = 0;
        BigDecimal porcentajeOcupacionPromedio = BigDecimal.ZERO;

        // Crear datos del reporte
        Map<String, Object> datos = new HashMap<>();
        datos.put("totalReservas", totalReservas);
        datos.put("porcentajeOcupacionPromedio", porcentajeOcupacionPromedio);
        datos.put("ocupacionPorRecurso", new HashMap<>());

        return crearReporte("OCUPACION", "Reporte de Ocupación", fechaInicio, fechaFin,
                porcentajeOcupacionPromedio, totalReservas, datos, generadoPor);
    }

    @Override
    public ReporteDTO generarReporteUsuarios(LocalDateTime fechaInicio, LocalDateTime fechaFin, Long generadoPor) {
        log.info("Generando reporte de usuarios para período: {} - {}", fechaInicio, fechaFin);

        // Placeholder - lógica simplificada para el ejemplo
        int totalUsuarios = 0;
        int usuariosConSuscripcion = 0;

        // Crear datos del reporte
        Map<String, Object> datos = new HashMap<>();
        datos.put("totalUsuarios", totalUsuarios);
        datos.put("usuariosConSuscripcion", usuariosConSuscripcion);
        datos.put("usuariosPorTipoSuscripcion", new HashMap<>());
        datos.put("actividadPorUsuario", new HashMap<>());

        return crearReporte("USUARIOS", "Reporte de Usuarios", fechaInicio, fechaFin,
                BigDecimal.valueOf(usuariosConSuscripcion), totalUsuarios, datos, generadoPor);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReporteDTO> getReportesRecientes() {
        log.debug("Obteniendo reportes recientes (últimos 30 días)");
        LocalDateTime fechaDesde = LocalDateTime.now().minusDays(30);
        return reporteDAO.findReportesRecientes(fechaDesde);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReporteDTO> buscarReportesPorTitulo(String titulo) {
        log.debug("Buscando reportes por título: {}", titulo);

        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título no puede estar vacío");
        }

        return reporteDAO.findByTituloContainingIgnoreCase(titulo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getEstadisticasPorTipo() {
        log.debug("Obteniendo estadísticas de reportes por tipo");
        return reporteDAO.getEstadisticasPorTipo();
    }

    @Override
    @Transactional(readOnly = true)
    public long getTotalReportes() {
        log.debug("Contando total de reportes");
        return reporteDAO.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long getTotalReportesPorTipo(String tipo) {
        log.debug("Contando reportes por tipo: {}", tipo);
        return reporteDAO.countByTipo(tipo);
    }

    private ReporteDTO crearReporte(String tipo, String titulo, LocalDateTime fechaInicio, 
                                  LocalDateTime fechaFin, BigDecimal valorTotal, Integer cantidadRegistros,
                                  Map<String, Object> datos, Long generadoPor) {
        ReporteDTO reporteDTO = ReporteDTO.builder()
                .titulo(titulo)
                .tipo(tipo)
                .fechaInicio(fechaInicio)
                .fechaFin(fechaFin)
                .valorTotal(valorTotal)
                .cantidadRegistros(cantidadRegistros)
                .datos(convertirDatosAJson(datos))
                .generadoPor(generadoPor)
                .build();

        return createReporte(reporteDTO);
    }

    private String convertirDatosAJson(Map<String, Object> datos) {
        try {
            return objectMapper.writeValueAsString(datos);
        } catch (Exception e) {
            log.error("Error al convertir datos a JSON: {}", e.getMessage());
            return "{}";
        }
    }

    private Map<String, Object> calcularReservasPorRecurso(List<ReporteDTO> reservas) {
        // Lógica para calcular reservas por recurso
        Map<String, Object> reservasPorRecurso = new HashMap<>();
        // Implementar lógica específica
        return reservasPorRecurso;
    }

    private Map<String, Object> calcularReservasPorUsuario(List<ReporteDTO> reservas) {
        // Lógica para calcular reservas por usuario
        Map<String, Object> reservasPorUsuario = new HashMap<>();
        // Implementar lógica específica
        return reservasPorUsuario;
    }

    private Map<String, Object> calcularIngresosPorMetodo(List<ReporteDTO> pagos) {
        // Lógica para calcular ingresos por método de pago
        Map<String, Object> ingresosPorMetodo = new HashMap<>();
        // Implementar lógica específica
        return ingresosPorMetodo;
    }

    private Map<String, Object> calcularIngresosPorSuscripcion(List<ReporteDTO> pagos) {
        // Lógica para calcular ingresos por tipo de suscripción
        Map<String, Object> ingresosPorSuscripcion = new HashMap<>();
        // Implementar lógica específica
        return ingresosPorSuscripcion;
    }

    private Map<String, Object> calcularOcupacionPorRecurso(List<ReporteDTO> reservas) {
        // Lógica para calcular ocupación por recurso
        Map<String, Object> ocupacionPorRecurso = new HashMap<>();
        // Implementar lógica específica
        return ocupacionPorRecurso;
    }

    private BigDecimal calcularPorcentajeOcupacionPromedio(List<ReporteDTO> reservas) {
        // Lógica para calcular porcentaje promedio de ocupación
        return BigDecimal.ZERO; // Placeholder
    }

    private Map<String, Object> calcularUsuariosPorTipoSuscripcion(List<ReporteDTO> suscripciones) {
        // Lógica para calcular usuarios por tipo de suscripción
        Map<String, Object> usuariosPorTipo = new HashMap<>();
        // Implementar lógica específica
        return usuariosPorTipo;
    }

    private Map<String, Object> calcularActividadPorUsuario(List<ReporteDTO> usuarios) {
        // Lógica para calcular actividad por usuario
        Map<String, Object> actividadPorUsuario = new HashMap<>();
        // Implementar lógica específica
        return actividadPorUsuario;
    }

    private void validateReporteData(ReporteDTO reporteDTO) {
        if (reporteDTO.getTitulo() == null || reporteDTO.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("El título del reporte es obligatorio");
        }

        if (reporteDTO.getTipo() == null || reporteDTO.getTipo().trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de reporte es obligatorio");
        }

        if (reporteDTO.getFechaInicio() == null || reporteDTO.getFechaFin() == null) {
            throw new IllegalArgumentException("Las fechas de inicio y fin son obligatorias");
        }

        if (reporteDTO.getFechaInicio().isAfter(reporteDTO.getFechaFin())) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha de fin");
        }

        if (reporteDTO.getGeneradoPor() == null) {
            throw new IllegalArgumentException("El ID del usuario generador es obligatorio");
        }

        if (reporteDTO.getTitulo().length() > 100) {
            throw new IllegalArgumentException("El título no puede exceder 100 caracteres");
        }

        if (reporteDTO.getTipo().length() > 20) {
            throw new IllegalArgumentException("El tipo no puede exceder 20 caracteres");
        }
    }

    private void validateReporteUpdateData(ReporteDTO reporteDTO) {
        if (reporteDTO.getTitulo() != null && reporteDTO.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("El título no puede estar vacío");
        }

        if (reporteDTO.getTipo() != null && reporteDTO.getTipo().trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo no puede estar vacío");
        }

        if (reporteDTO.getTitulo() != null && reporteDTO.getTitulo().length() > 100) {
            throw new IllegalArgumentException("El título no puede exceder 100 caracteres");
        }

        if (reporteDTO.getTipo() != null && reporteDTO.getTipo().length() > 20) {
            throw new IllegalArgumentException("El tipo no puede exceder 20 caracteres");
        }
    }
}
