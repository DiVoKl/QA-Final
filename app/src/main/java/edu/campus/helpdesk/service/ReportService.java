package edu.campus.helpdesk.service;

import edu.campus.helpdesk.model.Category;
import edu.campus.helpdesk.model.Role;
import edu.campus.helpdesk.model.Status;
import edu.campus.helpdesk.model.Ticket;
import edu.campus.helpdesk.repo.TicketRepository;
import edu.campus.helpdesk.security.CurrentUser;
import java.time.Duration;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Ticket counts and the average resolution time (REQ-43, REQ-44). */
@Service
@Transactional(readOnly = true)
public class ReportService {

    private static final Set<Status> FINISHED = EnumSet.of(Status.RESOLVED, Status.CLOSED);

    private final TicketAccess access;
    private final TicketRepository tickets;

    ReportService(TicketAccess access, TicketRepository tickets) {
        this.access = access;
        this.tickets = tickets;
    }

    public Report create(CurrentUser user) {
        access.requireRole(user, Role.MANAGER);
        List<Ticket> all = tickets.findAll();
        return new Report(all.size(),
                count(all, Status.class, Ticket::getStatus),
                count(all, Category.class, Ticket::getCategory),
                averageResolution(all));
    }

    /** Counts every value of the enum, including those with no ticket. */
    private static <E extends Enum<E>> Map<E, Long> count(List<Ticket> tickets, Class<E> type, Function<Ticket, E> field) {
        Map<E, Long> counts = new EnumMap<>(type);
        for (E value : type.getEnumConstants()) {
            counts.put(value, tickets.stream().filter(ticket -> field.apply(ticket) == value).count());
        }
        return counts;
    }

    private static Duration averageResolution(List<Ticket> tickets) {
        List<Duration> times = tickets.stream()
                .filter(ticket -> FINISHED.contains(ticket.getStatus()))
                .map(ticket -> Duration.between(ticket.getCreatedAt(), ticket.getResolvedAt()))
                .toList();
        return times.isEmpty() ? null : times.stream().reduce(Duration.ZERO, Duration::plus).dividedBy(times.size());
    }
}
