package edu.campus.helpdesk.web;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;

/** Formatting used by the pages, as {@code @formats}. */
@Component("formats")
public class Formats {

    private final DateTimeFormatter dateTime;

    public Formats(Clock clock) {
        this.dateTime = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss").withZone(clock.getZone());
    }

    public String dateTime(Instant instant) {
        return dateTime.format(instant);
    }

    public String duration(Duration duration) {
        if (duration == null) {
            return "N/A";
        }
        StringBuilder text = new StringBuilder();
        if (duration.toDays() > 0) {
            text.append(duration.toDays()).append(" d ");
        }
        if (duration.toHours() > 0) {
            text.append(duration.toHoursPart()).append(" h ");
        }
        if (duration.toMinutes() > 0) {
            text.append(duration.toMinutesPart()).append(" min ");
        }
        return text.append(duration.toSecondsPart()).append(" s").toString();
    }

    public String size(long bytes) {
        return String.format(java.util.Locale.ROOT, "%,d bytes", bytes);
    }
}
