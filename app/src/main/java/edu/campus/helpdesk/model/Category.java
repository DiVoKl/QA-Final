package edu.campus.helpdesk.model;

public enum Category {
    EQUIPMENT("Equipment"), NETWORK("Network/Wi-Fi"), LOGIN("Login"), SOFTWARE("Software"), OTHER("Other");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
