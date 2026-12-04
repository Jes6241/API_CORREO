package com.escom.correo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Respuesta JSON que devuelve el API despues de procesar una solicitud.
 */
@Schema(description = "Respuesta del API de correo")
public record EmailResponse(

        @Schema(description = "Indica si la operacion fue exitosa", example = "true")
        boolean exito,

        @Schema(description = "Mensaje descriptivo del resultado", example = "Correo enviado correctamente")
        String mensaje,

        @Schema(description = "Destinatario del correo", example = "destinatario@gmail.com")
        String destinatario,

        @Schema(description = "Nombre del archivo adjuntado", example = "reporte.pdf")
        String archivoAdjunto,

        @Schema(description = "Fecha y hora de la respuesta", example = "2026-12-04T10:30:00")
        LocalDateTime fecha
) {
    public static EmailResponse ok(String destinatario, String archivo) {
        return new EmailResponse(true, "Correo enviado correctamente", destinatario, archivo, LocalDateTime.now());
    }

    public static EmailResponse error(String mensaje) {
        return new EmailResponse(false, mensaje, null, null, LocalDateTime.now());
    }
}
