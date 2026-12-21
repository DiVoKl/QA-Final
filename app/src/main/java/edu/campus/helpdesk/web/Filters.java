package edu.campus.helpdesk.web;

/** Reads optional values from a list page's address. */
final class Filters {

    private Filters() {
    }

    /** Returns null, which means "any", when the value is missing or unknown. */
    static <E extends Enum<E>> E parse(Class<E> type, String value) {
        for (E constant : type.getEnumConstants()) {
            if (constant.name().equals(value)) {
                return constant;
            }
        }
        return null;
    }
}
