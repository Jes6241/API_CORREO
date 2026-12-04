package com.escom.correo.controller;

import com.escom.correo.dto.EmailRequest;
import com.escom.correo.dto.EmailResponse;
import com.escom.correo.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Controlador REST que expone el endpoint de envio de correos.
 */
@RestController
@RequestMapping("/api/email")
@Tag(name = "Correo electrónico", description = "Envío de correos con archivo adjunto mediante Gmail SMTP")
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    @Operation(
            summary = "Enviar correo con archivo adjunto",
            description = "Recibe los datos del correo y un archivo en formato multipart/form-data, "
                    + "y lo envía al destinatario a través del servidor SMTP de Gmail.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Correo enviado correctamente",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = EmailResponse.class),
                            examples = @ExampleObject(name = "Envío exitoso", value = """
                                    {"exito": true, "mensaje": "Correo enviado correctamente", "destinatario": "destinatario@gmail.com", "archivoAdjunto": "reporte.pdf", "fecha": "2026-12-04T10:30:00"}
                                    """))),
            @ApiResponse(responseCode = "400", description = "Parámetros inválidos o archivo vacío",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = EmailResponse.class),
                            examples = @ExampleObject(name = "Correo inválido", value = """
                                    {"exito": false, "mensaje": "El destinatario no tiene un formato de correo válido", "destinatario": null, "archivoAdjunto": null, "fecha": "2026-12-04T10:30:00"}
                                    """))),
            @ApiResponse(responseCode = "413", description = "El archivo excede el tamaño máximo (10 MB)",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = EmailResponse.class),
                            examples = @ExampleObject(name = "Archivo muy grande", value = """
                                    {"exito": false, "mensaje": "El archivo excede el tamaño máximo permitido (10 MB)", "destinatario": null, "archivoAdjunto": null, "fecha": "2026-12-04T10:30:00"}
                                    """))),
            @ApiResponse(responseCode = "500", description = "Error al conectar o autenticar con el servidor SMTP",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = EmailResponse.class),
                            examples = @ExampleObject(name = "Credenciales incorrectas", value = """
                                    {"exito": false, "mensaje": "Gmail rechazó las credenciales: verifica el usuario y la contraseña de aplicación", "destinatario": null, "archivoAdjunto": null, "fecha": "2026-12-04T10:30:00"}
                                    """)))
    })
    @PostMapping(value = "/send", consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<EmailResponse> enviarCorreo(@Valid @ModelAttribute EmailRequest request)
            throws MessagingException, IOException {

        MultipartFile archivo = request.archivo();
        if (archivo.isEmpty()) {
            return ResponseEntity.badRequest().body(EmailResponse.error("El archivo adjunto es obligatorio"));
        }

        emailService.enviarConAdjunto(request.destinatario(), request.asunto(), request.mensaje(),
                request.html(), archivo);
        return ResponseEntity.ok(EmailResponse.ok(request.destinatario(), archivo.getOriginalFilename()));
    }
}
