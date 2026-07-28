package org.jnotify.server.config;

import org.simplejavamail.api.mailer.Mailer;
import org.simplejavamail.api.mailer.config.TransportStrategy;
import org.simplejavamail.mailer.MailerBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MailerConfig {

    @Value("${spring.mail.host}")
    private String host;

    @Value("${spring.mail.port}")
    private int port;

    @Value("${spring.mail.username:#{null}}")
    private String username;

    @Value("${spring.mail.password:#{null}}")
    private String password;

    @Value("${spring.mail.properties.mail.smtp.starttls.enable:false}")
    private boolean starttls;

    @Bean
    public Mailer mailer() {
        var builder = MailerBuilder
                .withSMTPServer(host, port, username, password);

        if (starttls) {
            builder.withTransportStrategy(TransportStrategy.SMTP_TLS);
        } else {
            builder.withTransportStrategy(TransportStrategy.SMTP);
        }

        return builder.buildMailer();
    }
}
