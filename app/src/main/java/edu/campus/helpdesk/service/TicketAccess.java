package edu.campus.helpdesk.service;

import edu.campus.helpdesk.model.Role;
import edu.campus.helpdesk.model.Ticket;
import edu.campus.helpdesk.model.UserAccount;
import edu.campus.helpdesk.repo.TicketRepository;
import edu.campus.helpdesk.repo.UserRepository;
import edu.campus.helpdesk.security.CurrentUser;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

/** Loads tickets and users, and refuses everyone who has no right to them (REQ-20, REQ-28, REQ-48). */
@Component
class TicketAccess {

    private final TicketRepository tickets;
    private final UserRepository users;

    TicketAccess(TicketRepository tickets, UserRepository users) {
        this.tickets = tickets;
        this.users = users;
    }

    UserAccount account(CurrentUser user) {
        return users.findById(user.id()).filter(UserAccount::isActive).orElseThrow(TicketAccess::denied);
    }

    void requireRole(CurrentUser user, Role role) {
        if (account(user).getRole() != role) {
            throw denied();
        }
    }

    Ticket visibleTo(Long ticketId, CurrentUser user) {
        Ticket ticket = find(ticketId);
        boolean allowed = switch (account(user).getRole()) {
            case REPORTER -> ticket.isOwnedBy(user.id());
            case AGENT -> ticket.isAssignedTo(user.id());
            case MANAGER -> true;
        };
        if (!allowed) {
            throw denied();
        }
        return ticket;
    }

    Ticket ownedBy(Long ticketId, CurrentUser user) {
        requireRole(user, Role.REPORTER);
        return visibleTo(ticketId, user);
    }

    Ticket assignedTo(Long ticketId, CurrentUser user) {
        requireRole(user, Role.AGENT);
        return visibleTo(ticketId, user);
    }

    Ticket managedBy(Long ticketId, CurrentUser user) {
        requireRole(user, Role.MANAGER);
        return find(ticketId);
    }

    /** A ticket that does not exist is refused in the same way, so that IDs cannot be probed. */
    private Ticket find(Long ticketId) {
        return tickets.findById(ticketId).orElseThrow(TicketAccess::denied);
    }

    private static AccessDeniedException denied() {
        return new AccessDeniedException("Access denied");
    }
}
