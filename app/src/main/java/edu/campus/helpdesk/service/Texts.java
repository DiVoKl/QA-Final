package edu.campus.helpdesk.service;

/** Shared handling of text that users type in. */
final class Texts {

    static final int MAX_LENGTH = 1_000;

    private Texts() {
    }

    /** Trims the text. Browsers send a line break as two characters, but users see it as one. */
    static String clean(String text) {
        return text == null ? "" : text.replace("\r\n", "\n").strip();
    }

    static int length(String text) {
        return text.codePointCount(0, text.length());
    }

    static String require(String text, String missingMessage) {
        String cleaned = clean(text);
        if (cleaned.isEmpty()) {
            throw new RuleViolationException(missingMessage);
        }
        if (length(cleaned) > MAX_LENGTH) {
            throw new RuleViolationException("The text must be at most 1,000 characters.");
        }
        return cleaned;
    }
}
