package edu.campus.helpdesk.model;

public enum Role {
    REPORTER("Reporter"), AGENT("Support Agent"), MANAGER("Manager");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
