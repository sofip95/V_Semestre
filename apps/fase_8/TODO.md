# TODO List for Modifying Project to "prueba" with Coworking Entities

## Project Setup
- [ ] Change settings.gradle rootProject.name to 'prueba'
- [ ] Change package from com.rafaelperez.tiendaonline to org.coworking
- [ ] Rename main class to CoworkingApplication
- [ ] Update OpenApiConfig package and class references

## Entities (7)
- [x] Create UsuarioEntity
- [x] Create ReservaEntity
- [x] Create RecursoEntity
- [x] Create PagoEntity
- [x] Create NotificacionEntity
- [x] Create SuscripcionEntity
- [x] Create ReporteEntity

## DTOs (Main only, no Create/Update)
- [x] Create UsuarioDTO
- [x] Create ReservaDTO
- [x] Create RecursoDTO
- [x] Create PagoDTO
- [x] Create NotificacionDTO
- [x] Create SuscripcionDTO
- [x] Create ReporteDTO

## Mappers
- [x] Create UsuarioMapper
- [x] Create ReservaMapper
- [x] Create RecursoMapper
- [x] Create PagoMapper
- [x] Create NotificacionMapper
- [x] Create SuscripcionMapper
- [x] Create ReporteMapper

## Repositories
- [x] Create UsuarioRepository
- [x] Create ReservaRepository
- [x] Create RecursoRepository
- [x] Create PagoRepository
- [x] Create NotificacionRepository
- [x] Create SuscripcionRepository
- [x] Create ReporteRepository

## DAOs
- [x] Create UsuarioDAO
- [x] Create ReservaDAO
- [x] Create RecursoDAO
- [x] Create PagoDAO
- [x] Create NotificacionDAO
- [x] Create SuscripcionDAO
- [x] Create ReporteDAO

## Services
- [x] Create UsuarioService
- [x] Create ReservaService
- [x] Create RecursoService
- [x] Create PagoService
- [x] Create NotificacionService
- [x] Create SuscripcionService
- [x] Create ReporteService

## Service Implementations
- [x] Create UsuarioServiceImpl
- [x] Create ReservaServiceImpl
- [x] Create RecursoServiceImpl
- [x] Create PagoServiceImpl
- [x] Create NotificacionServiceImpl
- [x] Create SuscripcionServiceImpl
- [x] Create ReporteServiceImpl

## Controllers
- [x] Create UsuarioController
- [x] Create ReservaController
- [x] Create RecursoController
- [x] Create PagoController
- [x] Create NotificacionController
- [x] Create SuscripcionController
- [x] Create ReporteController

## Cleanup
- [ ] Remove old Product and Seller related files
- [ ] Update application.properties if needed
- [ ] Test the application

## Notes
- Use the structure and patterns from the current "fase_8" project (Product/Seller example)
- Only create main DTOs, no CreateDTO or UpdateDTO
- Adapt fields to coworking domain
- Ensure relationships between entities (e.g., Reserva has Usuario and Recurso)
