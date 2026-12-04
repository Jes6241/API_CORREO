package com.escom.correo.exception;

import com.escom.correo.dto.EmailResponse;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.util.stream.Collectors;

/**
 * Convierte las excepciones en respuestas JSON con el codigo HTTP adecuado.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BindException.class)
    public ResponseEntity<EmailResponse> validacion(BindException ex) {
        String detalle = ex.getFieldErrors().stream()
                .map(error -> String.valueOf(error.getDefaultMessage()))
                .collect(Collectors.joining("; "));
        return ResponseEntity.badRequest().body(EmailResponse.error(detalle));
    }

    @ExceptionHandler({HandlerMethodValidationException.class,
            MissingServletRequestParameterException.class,
            MissingServletRequestPartException.class})
    public ResponseEntity<EmailResponse> parametrosInvalidos(Exception ex) {
        return ResponseEntity.badRequest()
                .body(EmailResponse.error("Parámetros inválidos: verifica destinatario, asunto, mensaje y archivo"));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<EmailResponse> archivoGrande(MaxUploadSizeExceededException ex) {
        return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE)
                .body(EmailResponse.error("El archivo excede el tamaño máximo permitido (10 MB)"));
    }

    @ExceptionHandler(MailAuthenticationException.class)
    public ResponseEntity<EmailResponse> autenticacion(MailAuthenticationException ex) {
        log.error("Error de autenticacion SMTP", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(EmailResponse.error("Gmail rechazó las credenciales: verifica el usuario y la contraseña de aplicación"));
    }

    @ExceptionHandler({MailException.class, MessagingException.class})
    public ResponseEntity<EmailResponse> errorCorreo(Exception ex) {
        log.error("Error al enviar el correo", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(EmailResponse.error("No se pudo enviar el correo: " + ex.getMessage()));
    }
}
