package com.escom.correo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

/**
 * Datos que recibe el endpoint en formato multipart/form-data.
 */
@Schema(description = "Datos del correo a enviar")
public record EmailRequest(

        @Schema(description = "Correo electrónico del destinatario", example = "destinatario@gmail.com",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "El destinatario es obligatorio")
        @Email(message = "El destinatario no tiene un formato de correo válido")
        String destinatario,

        @Schema(description = "Asunto del correo", example = "Prueba de envío desde Spring Boot",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "El asunto es obligatorio")
        @Size(max = 150, message = "El asunto no debe exceder 150 caracteres")
        String asunto,

        @Schema(description = "Cuerpo del mensaje (texto plano o HTML)",
                example = "Hola, te envío el archivo adjunto desde mi API.",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "El mensaje es obligatorio")
        String mensaje,

        @Schema(description = "true si el mensaje está escrito en HTML", example = "false", defaultValue = "false")
        Boolean esHtml,

        @Schema(description = "Archivo a adjuntar (PDF, imagen, etc.). Máximo 10 MB",
                type = "string", format = "binary", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "El archivo adjunto es obligatorio")
        MultipartFile archivo
) {
    public boolean html() {
        return Boolean.TRUE.equals(esHtml);
    }
}
