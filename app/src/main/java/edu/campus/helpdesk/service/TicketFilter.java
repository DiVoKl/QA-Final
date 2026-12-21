package edu.campus.helpdesk.service;

import edu.campus.helpdesk.model.Category;
import edu.campus.helpdesk.model.Priority;
import edu.campus.helpdesk.model.Status;
import edu.campus.helpdesk.model.Ticket;

/** Filter for a ticket list. A null field means "any". */
public record TicketFilter(Category category, Status status, Priority priority, Long agentId) {

    public static TicketFilter byStatus(Status status) {
        return new TicketFilter(null, status, null, null);
    }

    boolean matches(Ticket ticket) {
        return (category == null || ticket.getCategory() == category)
                && (status == null || ticket.getStatus() == status)
                && (priority == null || ticket.getPriority() == priority)
                && (agentId == null || ticket.isAssignedTo(agentId));
    }
}
