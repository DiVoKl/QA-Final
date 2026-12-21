package edu.campus.helpdesk.model;

public enum Status {
    NEW("New"), ASSIGNED("Assigned"), IN_PROGRESS("In Progress"), RESOLVED("Resolved"), CLOSED("Closed");

    private final String label;

    Status(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
