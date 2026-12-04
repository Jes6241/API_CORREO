# correo-api

API REST con **Spring Boot 4.2** para enviar correos con archivo adjunto mediante el SMTP de Gmail
(`JavaMailSender` + `MimeMessageHelper`), documentada con **Swagger UI** (springdoc-openapi 3).

## Requisitos
- JDK 21
- Cuenta de Gmail con verificación en 2 pasos y una **contraseña de aplicación**

## Configuración
1. Copia `correo-secreto.properties.ejemplo` como `correo-secreto.properties` (en esta misma carpeta).
2. Escribe tu correo y la contraseña de aplicación de 16 letras, sin espacios.

Ese archivo está en `.gitignore`, así que las credenciales no se suben al repositorio.

## Ejecución
```bash
# Windows
.\mvnw.cmd spring-boot:run
# Linux / macOS
./mvnw spring-boot:run
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## Endpoint
`POST /api/email/send` (`multipart/form-data`)

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| destinatario | string (email) | Sí | Correo del destinatario |
| asunto | string | Sí | Asunto (máx. 150 caracteres) |
| mensaje | string | Sí | Cuerpo del correo |
| esHtml | boolean | No | `true` si el mensaje es HTML |
| archivo | file | Sí | Archivo adjunto (máx. 10 MB) |

Respuestas: `200` enviado, `400` parámetros inválidos, `413` archivo muy grande, `500` error SMTP.

Ejemplo con curl:
```bash
curl -X POST http://localhost:8080/api/email/send \
  -F destinatario=destinatario@gmail.com \
  -F asunto="Prueba" \
  -F mensaje="Hola desde Spring Boot" \
  -F archivo=@reporte.pdf
```

## Problema conocido: `PKIX path building failed`
Si un antivirus (Norton, Avast, Kaspersky...) analiza el correo saliente, intercepta la conexión TLS
y Java no reconoce su certificado. Ejecuta usando el almacén de certificados de Windows:
```bash
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.jvmArguments=-Djavax.net.ssl.trustStoreType=Windows-ROOT"
```
