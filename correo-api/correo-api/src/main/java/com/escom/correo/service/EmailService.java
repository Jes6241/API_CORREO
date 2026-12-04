package com.escom.correo.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Servicio que construye y envia correos electronicos con archivo adjunto
 * usando JavaMailSender (configurado por Spring Boot con las propiedades spring.mail.*).
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String remitente;

    // Inyeccion por constructor del bean JavaMailSender creado por la autoconfiguracion
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Envia un correo con un archivo adjunto.
     *
     * @param destinatario correo del destinatario
     * @param asunto       asunto del correo
     * @param mensaje      cuerpo del correo
     * @param esHtml       true si el cuerpo contiene HTML
     * @param archivo      archivo recibido como multipart/form-data
     */
    public void enviarConAdjunto(String destinatario, String asunto, String mensaje,
                                 boolean esHtml, MultipartFile archivo)
            throws MessagingException, IOException {

        // 1. Se crea un mensaje MIME vacio (soporta texto, HTML y adjuntos)
        MimeMessage mimeMessage = mailSender.createMimeMessage();

        // 2. MimeMessageHelper simplifica el llenado; 'true' = mensaje multipart (necesario para adjuntos)
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
        helper.setFrom(remitente);
        helper.setTo(destinatario);
        helper.setSubject(asunto);
        helper.setText(mensaje, esHtml);

        // 3. Se adjunta el archivo con su nombre original y su tipo MIME
        String nombre = StringUtils.cleanPath(
                archivo.getOriginalFilename() != null ? archivo.getOriginalFilename() : "adjunto");
        helper.addAttachment(nombre, new ByteArrayResource(archivo.getBytes()), archivo.getContentType());

        // 4. Se envia a traves del servidor SMTP (smtp.gmail.com:587 con STARTTLS)
        mailSender.send(mimeMessage);
        log.info("Correo enviado a {} con adjunto '{}' ({} bytes)", destinatario, nombre, archivo.getSize());
    }
}
