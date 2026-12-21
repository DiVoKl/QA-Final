package edu.campus.helpdesk.service;

/** A request that breaks a business rule. The message is shown to the user. */
public class RuleViolationException extends RuntimeException {

    public RuleViolationException(String message) {
        super(message);
    }
}
