# Guion de presentación en Teams - 5 a 10 minutos

## 0:00 - 1:00 | Arquitectura
- Mostrar el repositorio.
- Explicar: Postman -> API Gateway -> document-service -> storage-service -> Amazon S3.
- Indicar que API Gateway y ambos microservicios validan JWT emitidos por Microsoft Entra ID (Azure AD).

## 1:00 - 2:00 | Azure AD y JWT
- Mostrar App Registration `reservas-eventos-api`.
- Mostrar el scope `Tickets.Access`.
- En Postman obtener el token OAuth2.
- Explicar brevemente `iss`, `aud`, expiración y Bearer Token.

## 2:00 - 3:00 | API Gateway
- Mostrar todas las rutas.
- Mostrar el JWT Authorizer.
- Ejecutar una petición sin token y mostrar `401 Unauthorized`.
- Repetir con token válido y mostrar respuesta exitosa.

## 3:00 - 5:30 | Funcionalidades
- POST crear ticket.
- Mostrar el PDF y los metadatos creados en S3.
- GET por usuario y por evento.
- Descargar ZIP por usuario o evento.
- PUT actualizar ticket.
- GET estadísticas por evento.
- DELETE eliminar ticket.

## 5:30 - 6:30 | Docker y EC2
- Ejecutar `docker ps`.
- Mostrar `document-service` y `storage-service` activos.
- Explicar que la URL usada por API Gateway apunta al servicio desplegado en EC2.

## 6:30 - 7:30 | Cierre
- Resumir:
  1. API Gateway securitizado.
  2. Azure AD genera el JWT.
  3. Spring Security valida el JWT.
  4. S3 almacena tickets.
  5. Docker ejecuta los microservicios en EC2.
