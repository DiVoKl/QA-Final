package edu.campus.helpdesk.service;

import edu.campus.helpdesk.model.Attachment;
import edu.campus.helpdesk.model.Notification;
import edu.campus.helpdesk.model.Priority;
import edu.campus.helpdesk.model.Role;
import edu.campus.helpdesk.model.Solution;
import edu.campus.helpdesk.model.Status;
import edu.campus.helpdesk.model.StatusChange;
import edu.campus.helpdesk.model.Ticket;
import edu.campus.helpdesk.model.TicketComment;
import edu.campus.helpdesk.model.UserAccount;
import edu.campus.helpdesk.repo.AttachmentRepository;
import edu.campus.helpdesk.repo.CommentRepository;
import edu.campus.helpdesk.repo.NotificationRepository;
import edu.campus.helpdesk.repo.SolutionRepository;
import edu.campus.helpdesk.repo.StatusChangeRepository;
import edu.campus.helpdesk.repo.TicketRepository;
import edu.campus.helpdesk.repo.UserRepository;
import edu.campus.helpdesk.security.CurrentUser;
import java.time.Clock;
import java.time.Instant;
import java.util.Arrays;
import java.util.Map;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Everything that changes a ticket. Each method checks the user's right and the ticket's status first. */
@Service
@Transactional
public class TicketService {

    private final TicketAccess access;
    private final TicketValidator validator;
    private final TicketRepository tickets;
    private final UserRepository users;
    private final AttachmentRepository attachments;
    private final CommentRepository comments;
    private final SolutionRepository solutions;
    private final StatusChangeRepository history;
    private final NotificationRepository notifications;
    private final Clock clock;

    TicketService(TicketAccess access, TicketValidator validator, TicketRepository tickets, UserRepository users,
            AttachmentRepository attachments, CommentRepository comments, SolutionRepository solutions,
            StatusChangeRepository history, NotificationRepository notifications, Clock clock) {
        this.access = access;
        this.validator = validator;
        this.tickets = tickets;
        this.users = users;
        this.attachments = attachments;
        this.comments = comments;
        this.solutions = solutions;
        this.history = history;
        this.notifications = notifications;
        this.clock = clock;
    }

    // ---- Reporter

    public Long create(NewTicket request, CurrentUser user) {
        access.requireRole(user, Role.REPORTER);
        Map<String, String> errors = validator.validate(request);
        if (!errors.isEmpty()) {
            throw new InvalidTicketException(errors);
        }
        Ticket ticket = tickets.save(new Ticket(access.account(user),
                TicketValidator.findCategory(request.category()).orElseThrow(),
                Texts.clean(request.description()), clock.instant()));
        request.files().forEach(file -> attach(ticket, file));
        return ticket.getId();
    }

    public void close(Long ticketId, CurrentUser user) {
        Ticket ticket = access.ownedBy(ticketId, user);
        requireStatus(ticket, "Only a Resolved ticket can be closed.", Status.RESOLVED);
        changeStatus(ticket, Status.CLOSED, access.account(user));
    }

    /** Returns the ticket to its previous agent, or to New if that agent is no longer active (REQ-27). */
    public void reopen(Long ticketId, CurrentUser user) {
        Ticket ticket = access.ownedBy(ticketId, user);
        requireStatus(ticket, "Only a Resolved or Closed ticket can be reopened.", Status.RESOLVED, Status.CLOSED);
        boolean agentIsActive = ticket.getAgent() != null && ticket.getAgent().isActiveAgent();
        if (!agentIsActive) {
            ticket.setAgent(null);
        }
        changeStatus(ticket, agentIsActive ? Status.ASSIGNED : Status.NEW, access.account(user));
    }

    // ---- Reporter and Support Agent

    public void comment(Long ticketId, String text, CurrentUser user) {
        Ticket ticket = access.visibleTo(ticketId, user);
        if (user.role() == Role.MANAGER) {
            throw new AccessDeniedException("The Manager cannot comment");
        }
        if (ticket.getStatus() == Status.CLOSED) {
            throw new RuleViolationException("A Closed ticket cannot receive comments.");
        }
        String cleaned = Texts.require(text, "Write a comment before sending it.");
        comments.save(new TicketComment(ticket, access.account(user), cleaned, clock.instant()));
    }

    // ---- Support Agent

    public void startWork(Long ticketId, CurrentUser user) {
        Ticket ticket = access.assignedTo(ticketId, user);
        requireStatus(ticket, "Only an Assigned ticket can be started.", Status.ASSIGNED);
        changeStatus(ticket, Status.IN_PROGRESS, access.account(user));
    }

    /** A solution belongs to one resolution, so a reopened ticket always needs a new one (REQ-35). */
    public void resolve(Long ticketId, String solution, CurrentUser user) {
        Ticket ticket = access.assignedTo(ticketId, user);
        requireStatus(ticket, "Only a ticket that is In Progress can be resolved.", Status.IN_PROGRESS);
        String cleaned = Texts.require(solution, "A solution is required before the ticket can be resolved.");
        UserAccount agent = access.account(user);
        Instant now = clock.instant();
        solutions.save(new Solution(ticket, agent, cleaned, now));
        ticket.setResolvedAt(now);
        changeStatus(ticket, Status.RESOLVED, agent);
    }

    // ---- Manager

    public void assign(Long ticketId, Long agentId, CurrentUser user) {
        Ticket ticket = access.managedBy(ticketId, user);
        requireStatus(ticket, "Only a New ticket can be assigned.", Status.NEW);
        ticket.setAgent(activeAgent(agentId));
        changeStatus(ticket, Status.ASSIGNED, access.account(user));
    }

    public void reassign(Long ticketId, Long agentId, CurrentUser user) {
        Ticket ticket = access.managedBy(ticketId, user);
        requireStatus(ticket, "Only an Assigned or In Progress ticket can be reassigned.",
                Status.ASSIGNED, Status.IN_PROGRESS);
        UserAccount agent = activeAgent(agentId);
        if (ticket.isAssignedTo(agent.getId())) {
            throw new RuleViolationException("The ticket is already assigned to this agent.");
        }
        ticket.setAgent(agent);
    }

    public void setPriority(Long ticketId, String priority, CurrentUser user) {
        Ticket ticket = access.managedBy(ticketId, user);
        ticket.setPriority(Arrays.stream(Priority.values())
                .filter(value -> value.name().equals(priority))
                .findFirst()
                .orElseThrow(() -> new RuleViolationException("Select Low, Normal, High or Urgent.")));
    }

    // ---- Shared steps

    private void attach(Ticket ticket, UploadedFile file) {
        FileType type = FileType.of(file.name(), file.content()).orElseThrow();
        attachments.save(new Attachment(ticket, file.name(), type.contentType(), file.content().length, file.content()));
    }

    private UserAccount activeAgent(Long agentId) {
        if (agentId == null) {
            throw new RuleViolationException("Select an agent.");
        }
        return users.findById(agentId)
                .filter(account -> account.getRole() == Role.AGENT)
                .orElseThrow(() -> new RuleViolationException("Only an active agent can be assigned."));
    }

    private static void requireStatus(Ticket ticket, String message, Status... allowed) {
        if (!Arrays.asList(allowed).contains(ticket.getStatus())) {
            throw new RuleViolationException(message);
        }
    }

    /** The only place where a status changes, so history and notifications can never be forgotten. */
    private void changeStatus(Ticket ticket, Status newStatus, UserAccount actor) {
        Instant now = clock.instant();
        history.save(new StatusChange(ticket, ticket.getStatus(), newStatus, actor, now));
        ticket.setStatus(newStatus);
        if (!ticket.isOwnedBy(actor.getId())) {
            notifications.save(new Notification(ticket, ticket.getOwner(), newStatus, now));
        }
    }
}
