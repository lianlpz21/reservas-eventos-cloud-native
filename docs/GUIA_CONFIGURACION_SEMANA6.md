# Guía de configuración - Semana 6

## 1. Microsoft Entra ID (Azure AD)

### Registro de la API

1. Ir a **Microsoft Entra ID > App registrations > New registration**.
2. Nombre: `reservas-eventos-api`.
3. Tipo de cuenta: **Single tenant**.
4. Registrar la aplicación y copiar:
   - **Directory (tenant) ID**.
   - **Application (client) ID**.
5. En **Expose an API**, aceptar el Application ID URI `api://<BACKEND_API_CLIENT_ID>`.
6. En **Manifest**, dejar `api.requestedAccessTokenVersion` en `2`. Esto hace que el access token sea v2 y que el claim `aud` corresponda al Application (client) ID de la API.
6. Agregar un scope:
   - Scope name: `Tickets.Access`
   - Who can consent: `Admins and users`
   - State: Enabled.

### Registro del cliente de Postman

1. Crear otra App Registration: `postman-reservas-eventos`.
2. En **Authentication**, agregar plataforma **Mobile and desktop applications** o una redirect URI compatible con Postman.
3. Agregar como redirect URI: `https://oauth.pstmn.io/v1/callback`.
4. En **API permissions > Add a permission > My APIs**, seleccionar `reservas-eventos-api`.
5. Agregar permiso delegado `Tickets.Access`.

### Valores usados por Spring Boot

```text
AZURE_ISSUER_URI=https://login.microsoftonline.com/<TENANT_ID>/v2.0
AZURE_AUDIENCE=<BACKEND_API_CLIENT_ID>
```

Ambos microservicios usan los mismos valores para validar `iss`, firma, expiración y `aud` del JWT.

## 2. Obtener el JWT en Postman

En **Authorization > OAuth 2.0 > Get New Access Token**:

```text
Grant Type: Authorization Code (With PKCE)
Callback URL: https://oauth.pstmn.io/v1/callback
Auth URL: https://login.microsoftonline.com/<TENANT_ID>/oauth2/v2.0/authorize
Access Token URL: https://login.microsoftonline.com/<TENANT_ID>/oauth2/v2.0/token
Client ID: <POSTMAN_CLIENT_ID>
Scope: api://<BACKEND_API_CLIENT_ID>/Tickets.Access openid profile
Client Authentication: Send client credentials in body (sin secret para cliente público)
Code Challenge Method: SHA-256
```

Iniciar sesión, aceptar el consentimiento y usar el `access_token` como Bearer Token.

## 3. AWS API Gateway

Crear una **HTTP API** en API Gateway.

### Integración

- Integration type: HTTP.
- Backend: `http://<EC2_PUBLIC_DNS>:8080`.
- Registrar las rutas externas de `document-service`:

```text
POST   /api/tickets
GET    /api/tickets/{ticketId}
GET    /api/tickets/{ticketId}/download
GET    /api/tickets/user/{userId}
GET    /api/tickets/user/{userId}/download
GET    /api/tickets/event/{eventId}
GET    /api/tickets/event/{eventId}/download
PUT    /api/tickets/{ticketId}
DELETE /api/tickets/{ticketId}
GET    /api/tickets/event/{eventId}/statistics
```

### JWT Authorizer

En **Authorization > Manage authorizers > Create**:

```text
Authorizer type: JWT
Identity source: $request.header.Authorization
Issuer: https://login.microsoftonline.com/<TENANT_ID>/v2.0
Audience: <BACKEND_API_CLIENT_ID>
Authorization scope de cada ruta: Tickets.Access
```

Adjuntar el authorizer a **todas** las rutas. Si se configura autorización por scopes, usar `Tickets.Access`.

## 4. Docker en EC2

En EC2 crear un archivo `.env` con:

```text
DOCKERHUB_USER=<usuario>
IMAGE_TAG=latest
AWS_REGION=us-east-1
S3_BUCKET=reservas-eventos-lian-2026
AWS_ACCESS_KEY_ID=<credencial AWS Academy si corresponde>
AWS_SECRET_ACCESS_KEY=<credencial AWS Academy si corresponde>
AWS_SESSION_TOKEN=<token temporal AWS Academy si corresponde>
AZURE_ISSUER_URI=https://login.microsoftonline.com/<TENANT_ID>/v2.0
AZURE_AUDIENCE=<BACKEND_API_CLIENT_ID>
```

Luego:

```bash
docker compose --env-file .env -f docker-compose.aws.yml pull
docker compose --env-file .env -f docker-compose.aws.yml up -d
docker compose --env-file .env -f docker-compose.aws.yml ps
```

## 5. Pruebas requeridas en Postman

Usar como `baseUrl` la URL del stage de API Gateway. Todas las pruebas funcionales deben enviarse con Bearer Token.

### Crear ticket

`POST {{baseUrl}}/api/tickets`

```json
{
  "userId": "USR002",
  "userName": "Usuario Demo",
  "eventId": "EVT002",
  "eventName": "Cloud Native Fest 2026",
  "eventDate": "2026-12-20",
  "price": 35000,
  "status": "CONFIRMED"
}
```

### Evidencia de seguridad

1. Ejecutar una petición sin token: debe responder `401 Unauthorized`.
2. Ejecutar la misma petición con JWT válido: debe responder correctamente.

### Resto de endpoints

Usar la colección `postman/CDY2204_S6.postman_collection.json`.

## 6. Capturas obligatorias para el informe

1. App Registration `reservas-eventos-api` mostrando Tenant ID y Client ID.
2. `Expose an API` mostrando `Tickets.Access`.
3. Postman obteniendo token OAuth2 (ocultar el token completo en el informe).
4. API Gateway con todas las rutas.
5. JWT Authorizer con issuer y audience.
6. Prueba sin token con `401`.
7. POST de creación con `201` y respuesta con `ticketId`, `pdfKey` y `metadataKey`.
8. S3 mostrando `ticket.pdf` y `metadata.json`.
9. Descarga por usuario o evento.
10. PUT de actualización.
11. DELETE con `204`.
12. Estadísticas por evento.
13. Docker `ps` en EC2 mostrando ambos contenedores.
14. Video Teams de 5 a 10 minutos.
