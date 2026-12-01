package com.ingescompany.doofplus.platform.shared.application.outboundservices.email;

/**
 * Outbound port to send emails from any bounded context (invitations, contact inquiries).
 */
public interface EmailService {

    /**
     * Sends a plain-text email. When the email provider is not configured, it only logs the email and returns.
     *
     * @param to      recipient address
     * @param subject subject of the email
     * @param body    plain-text body of the email
     */
    void send(String to, String subject, String body);
}
