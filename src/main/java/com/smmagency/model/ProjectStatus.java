package com.smmagency.model;

public enum ProjectStatus {
    PLANNED("Planned"),
    ACTIVE("Active"),
    COMPLETED("Completed");

    private final String label;

    ProjectStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
