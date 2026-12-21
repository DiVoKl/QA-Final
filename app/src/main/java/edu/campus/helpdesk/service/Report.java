package edu.campus.helpdesk.service;

import edu.campus.helpdesk.model.Category;
import edu.campus.helpdesk.model.Status;
import java.time.Duration;
import java.util.Map;

/** The Manager's report. The average is null when no ticket is Resolved or Closed. */
public record Report(long total, Map<Status, Long> byStatus, Map<Category, Long> byCategory, Duration averageResolution) {
}
