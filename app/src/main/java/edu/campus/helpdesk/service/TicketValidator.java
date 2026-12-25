package edu.campus.helpdesk.service;

import edu.campus.helpdesk.model.Category;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** The rules for a new ticket (REQ-09 to REQ-16). */
@Component
public class TicketValidator {

    static final int MIN_DESCRIPTION = 10;
    static final int MAX_FILE_BYTES = 10_000_000;

    /** Returns one message per invalid field, or an empty map if the ticket is valid. */
    public Map<String, String> validate(NewTicket ticket) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (findCategory(ticket.category()).isEmpty()) {
            errors.put("category", "Select a category.");
        }
        checkDescription(Texts.clean(ticket.description())).ifPresent(message -> errors.put("description", message));
        checkFiles(ticket.files()).ifPresent(message -> errors.put("attachment", message));
        return errors;
    }

    static Optional<Category> findCategory(String value) {
        return Arrays.stream(Category.values()).filter(category -> category.name().equals(value)).findFirst();
    }

    private static Optional<String> checkDescription(String description) {
        int length = Texts.length(description);
        if (length == 0) {
            return Optional.of("Description is required.");
        }
        if (length < MIN_DESCRIPTION) {
            return Optional.of("Description must be at least 10 characters.");
        }
        if (length > Texts.MAX_LENGTH) {
            return Optional.of("Description must be at most 1,000 characters.");
        }
        return Optional.empty();
    }

    private static Optional<String> checkFiles(List<UploadedFile> files) {
        if (files.size() > 1) {
            return Optional.of("Only one attachment is allowed.");
        }
        for (UploadedFile file : files) {
            if (file.content().length >= MAX_FILE_BYTES) {
                return Optional.of("The attachment must not exceed 10,000,000 bytes (10 MB).");
            }
            if (FileType.of(file.name(), file.content()).isEmpty()) {
                return Optional.of("Only PDF, PNG and JPG files are allowed.");
            }
        }
        return Optional.empty();
    }
}
