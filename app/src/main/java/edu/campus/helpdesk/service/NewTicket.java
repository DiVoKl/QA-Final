package edu.campus.helpdesk.service;

import java.util.List;

/** What a Reporter filled in on the New Ticket page, not yet checked. */
public record NewTicket(String category, String description, List<UploadedFile> files) {
}
