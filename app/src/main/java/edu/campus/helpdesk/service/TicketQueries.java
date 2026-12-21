package edu.campus.helpdesk.service;

import edu.campus.helpdesk.model.Attachment;
import edu.campus.helpdesk.model.Role;
import edu.campus.helpdesk.model.Ticket;
import edu.campus.helpdesk.model.UserAccount;
import edu.campus.helpdesk.repo.AttachmentRepository;
import edu.campus.helpdesk.repo.CommentRepository;
import edu.campus.helpdesk.repo.SolutionRepository;
import edu.campus.helpdesk.repo.StatusChangeRepository;
import edu.campus.helpdesk.repo.TicketRepository;
import edu.campus.helpdesk.repo.UserRepository;
import edu.campus.helpdesk.security.CurrentUser;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Everything that reads tickets without changing them. */
@Service
@Transactional(readOnly = true)
public class TicketQueries {

    private static final Comparator<Ticket> NEWEST_FIRST =
            Comparator.comparing(Ticket::getCreatedAt).thenComparing(Ticket::getId).reversed();
    private static final Comparator<Ticket> URGENT_FIRST =
            Comparator.comparing(Ticket::getPriority).reversed().thenComparing(NEWEST_FIRST);

    private final TicketAccess access;
    private final TicketRepository tickets;
    private final UserRepository users;
    private final AttachmentRepository attachments;
    private final CommentRepository comments;
    private final SolutionRepository solutions;
    private final StatusChangeRepository history;

    TicketQueries(TicketAccess access, TicketRepository tickets, UserRepository users,
            AttachmentRepository attachments, CommentRepository comments, SolutionRepository solutions,
            StatusChangeRepository history) {
        this.access = access;
        this.tickets = tickets;
        this.users = users;
        this.attachments = attachments;
        this.comments = comments;
        this.solutions = solutions;
        this.history = history;
    }

    public List<Ticket> ownedBy(CurrentUser user, TicketFilter filter) {
        access.requireRole(user, Role.REPORTER);
        return select(tickets.findByOwnerId(user.id()), filter, NEWEST_FIRST);
    }

    public List<Ticket> assignedTo(CurrentUser user, TicketFilter filter, boolean sortByDate) {
        access.requireRole(user, Role.AGENT);
        return select(tickets.findByAgentId(user.id()), filter, sortByDate ? NEWEST_FIRST : URGENT_FIRST);
    }

    public List<Ticket> all(CurrentUser user, TicketFilter filter) {
        access.requireRole(user, Role.MANAGER);
        return select(tickets.findAll(), filter, NEWEST_FIRST);
    }

    public TicketDetails details(Long ticketId, CurrentUser user) {
        Ticket ticket = access.visibleTo(ticketId, user);
        return new TicketDetails(ticket,
                attachments.findInfoByTicketId(ticketId).orElse(null),
                comments.findByTicketIdOrderById(ticketId),
                solutions.findByTicketIdOrderById(ticketId),
                history.findByTicketIdOrderById(ticketId),
                user.role() == Role.MANAGER ? agentsFor(ticket) : List.of(),
                user.role());
    }

    public Optional<Attachment> attachment(Long ticketId, CurrentUser user) {
        access.visibleTo(ticketId, user);
        return attachments.findByTicketId(ticketId);
    }

    private List<UserAccount> agentsFor(Ticket ticket) {
        return users.findByRoleOrderByName(Role.AGENT).stream()
                .filter(UserAccount::isActive)
                .filter(agent -> !ticket.isAssignedTo(agent.getId()))
                .toList();
    }

    private static List<Ticket> select(List<Ticket> tickets, TicketFilter filter, Comparator<Ticket> order) {
        return tickets.stream().filter(filter::matches).sorted(order).toList();
    }
}
