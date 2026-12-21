package edu.campus.helpdesk.service;

import edu.campus.helpdesk.model.Role;
import edu.campus.helpdesk.model.Solution;
import edu.campus.helpdesk.model.Status;
import edu.campus.helpdesk.model.StatusChange;
import edu.campus.helpdesk.model.Ticket;
import edu.campus.helpdesk.model.TicketComment;
import edu.campus.helpdesk.model.UserAccount;
import edu.campus.helpdesk.repo.AttachmentInfo;
import java.util.List;

/**
 * Everything the ticket page shows, including which actions to offer.
 * The page only hides what is not allowed: TicketService checks every action again.
 */
public record TicketDetails(Ticket ticket, AttachmentInfo attachment, List<TicketComment> comments,
        List<Solution> solutions, List<StatusChange> history, List<UserAccount> availableAgents, Role viewer) {

    public boolean canComment() {
        return viewer != Role.MANAGER && !hasStatus(Status.CLOSED);
    }

    public boolean canClose() {
        return viewer == Role.REPORTER && hasStatus(Status.RESOLVED);
    }

    public boolean canReopen() {
        return viewer == Role.REPORTER && (hasStatus(Status.RESOLVED) || hasStatus(Status.CLOSED));
    }

    public boolean canStart() {
        return viewer == Role.AGENT && hasStatus(Status.ASSIGNED);
    }

    public boolean canResolve() {
        return viewer == Role.AGENT && hasStatus(Status.IN_PROGRESS);
    }

    public boolean canAssign() {
        return viewer == Role.MANAGER && hasStatus(Status.NEW);
    }

    public boolean canReassign() {
        return viewer == Role.MANAGER && (hasStatus(Status.ASSIGNED) || hasStatus(Status.IN_PROGRESS));
    }

    public boolean canSetPriority() {
        return viewer == Role.MANAGER;
    }

    private boolean hasStatus(Status status) {
        return ticket.getStatus() == status;
    }
}
