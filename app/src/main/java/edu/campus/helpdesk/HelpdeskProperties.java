package edu.campus.helpdesk;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("helpdesk")
public record HelpdeskProperties(int maxFailedLogins, Duration lockDuration, Duration idleTimeout, boolean demoLogins) {
}
