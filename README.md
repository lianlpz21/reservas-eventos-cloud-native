# Reservas de Eventos - Cloud Native Semana 6

Backend Spring Boot securitizado con Microsoft Entra ID (Azure AD), API Gateway, Amazon S3 y Docker.

## Servicios

- `document-service`: API REST de tickets y generación de PDF.
- `storage-service`: persistencia de PDFs y metadatos en Amazon S3.

## Seguridad

Los dos microservicios funcionan como OAuth2 Resource Server y validan el JWT emitido por Microsoft Entra ID mediante `issuer` y `audience`.

Variables necesarias:

```text
AZURE_ISSUER_URI=https://login.microsoftonline.com/<TENANT_ID>/v2.0
AZURE_AUDIENCE=<BACKEND_API_CLIENT_ID>
```

## Compilar

```powershell
.\mvnw.cmd clean verify
```

## Docker local

1. Copiar `.env.example` como `.env`.
2. Completar `AZURE_ISSUER_URI` y `AZURE_AUDIENCE`.
3. Ejecutar:

```powershell
.\scripts\build-local.ps1
```

API local: `http://localhost:8080/api/tickets`

## Funcionalidades

- Generar ticket PDF y subirlo a S3.
- Consultar tickets por usuario o evento.
- Descargar un ticket o todos los tickets de un usuario/evento.
- Modificar un ticket.
- Eliminar un ticket.
- Obtener estadísticas de ventas y reservas por evento.

La configuración de Microsoft Entra ID, API Gateway y las pruebas de Postman están en `docs/GUIA_CONFIGURACION_SEMANA6.md`.
