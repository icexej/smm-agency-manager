package com.smmagency.model;

public enum Role {
    SMM_MANAGER("Social Media Manager"),
    CONTENT_CREATOR("Content Creator"),
    TARGETOLOGIST("Targetologist");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
