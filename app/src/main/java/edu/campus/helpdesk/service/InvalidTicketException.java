package edu.campus.helpdesk.service;

import java.util.Map;

/** A new ticket that was refused, with one message per invalid field. */
public class InvalidTicketException extends RuntimeException {

    private final transient Map<String, String> errors;

    public InvalidTicketException(Map<String, String> errors) {
        super("The ticket is not valid");
        this.errors = errors;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
