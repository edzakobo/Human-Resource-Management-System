package com.hr.manager.model;

public enum EmploymentStatus {
    ACTIVE("Active"),
    ON_LEAVE("On Leave"),
    PROBATION("Probation"),
    EXITED("Exited");

    private final String label;

    EmploymentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
