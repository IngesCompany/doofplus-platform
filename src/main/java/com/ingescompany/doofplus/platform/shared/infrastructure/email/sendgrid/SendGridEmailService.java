package com.ingescompany.doofplus.platform.shared.infrastructure.email.sendgrid;

import com.ingescompany.doofplus.platform.shared.application.outboundservices.email.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

/**
 * {@link EmailService} implemented with the SendGrid v3 Mail Send API.
 * The API key and the sender come from the {@code sendgrid.*} properties. Without them, the email is only logged,
 * so the platform and its tests run without a SendGrid account.
 */
@Slf4j
@Component
public class SendGridEmailService implements EmailService {
    private static final String BASE_URL = "https://api.sendgrid.com";
    private static final String MAIL_SEND_PATH = "/v3/mail/send";

    private final RestClient restClient;
    private final String apiKey;
    private final String fromEmail;

    @Autowired
    public SendGridEmailService(@Value("${sendgrid.api-key:}") String apiKey,
                                @Value("${sendgrid.from-email:}") String fromEmail) {
        this(RestClient.builder().baseUrl(BASE_URL).build(), apiKey, fromEmail);
    }

    SendGridEmailService(RestClient restClient, String apiKey, String fromEmail) {
        this.restClient = restClient;
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.fromEmail = fromEmail == null ? "" : fromEmail.trim();
    }

    /**
     * {@inheritDoc}
     * A failure of SendGrid is logged and never thrown, so the operation that sends the email is not undone.
     */
    @Override
    public void send(String to, String subject, String body) {
        if (to == null || to.isBlank()) {
            log.warn("Email not sent: the recipient is empty");
            return;
        }
        if (apiKey.isBlank() || fromEmail.isBlank()) {
            log.info("SendGrid is not configured (SENDGRID_API_KEY, SENDGRID_FROM_EMAIL); email to {}: {}\n{}",
                    to, subject, body);
            return;
        }
        try {
            restClient.post()
                    .uri(MAIL_SEND_PATH)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(mailSendRequest(to.trim(), subject, body))
                    .retrieve()
                    .toBodilessEntity();
            log.info("Email sent to {}: {}", to, subject);
        } catch (RestClientException exception) {
            log.error("SendGrid could not send the email to {}: {}", to, exception.getMessage());
        }
    }

    private Map<String, Object> mailSendRequest(String to, String subject, String body) {
        return Map.of(
                "personalizations", List.of(Map.of("to", List.of(Map.of("email", to)))),
                "from", Map.of("email", fromEmail, "name", "DoofPlus"),
                "subject", subject == null ? "" : subject,
                "content", List.of(Map.of("type", "text/plain", "value", body == null ? "" : body)));
    }
}
