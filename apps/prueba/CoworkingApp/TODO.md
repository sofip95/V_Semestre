# TODO: Modificar UsuarioServiceImpl y UsuarioEntity en CoworkingApp

## Información Recopilada
- UsuarioDTO tiene campos: id, nombre, email, telefono, rol, estado (String -> cambiar a Boolean), suscripcion (SuscripcionDTO), createdAt, updatedAt.
- UsuarioEntity actual: falta telefono, rol, estado es Boolean incompleto, no tiene relación con suscripcion.
- UsuarioServiceImpl usa campos inexistentes como fechaRegistro, activo; asigna suscripción en createUsuario (debe removerse).
- Ejemplo de fase_8-test-sonarqube: Servicios validan existencia de entidades relacionadas pero no asignan relaciones; mappers manejan persistencia.
- Suscripciones se manejan en SuscripcionService, no en creación de usuario.

## Plan
1. Modificar UsuarioDTO: Cambiar estado de String a Boolean.
2. Actualizar UsuarioEntity: Agregar telefono (String), rol (String), completar estado (Boolean), agregar @OneToOne con SuscripcionEntity.
3. Actualizar UsuarioMapper: Agregar mapeos para telefono, rol, estado, y suscripcion (usando SuscripcionMapper).
4. Actualizar UsuarioServiceImpl: En createUsuario, set estado=true, remover fechaRegistro/activo, ajustar validaciones, no asignar suscripción.
5. Actualizar UsuarioDAO y UsuarioRepository: Cambiar métodos de findByActivoTrue a findByEstadoTrue, etc.
6. Verificar compilación y lógica.

## Pasos Detallados
- [ ] Modificar UsuarioDTO: estado a Boolean.
- [ ] Actualizar UsuarioEntity: agregar campos y relación.
- [ ] Actualizar UsuarioMapper: mapeos nuevos.
- [ ] Actualizar UsuarioServiceImpl: lógica de creación y validaciones.
- [ ] Actualizar UsuarioDAO: métodos para Boolean estado.
- [ ] Actualizar UsuarioRepository: queries para Boolean estado.
- [ ] Compilar y probar cambios.
