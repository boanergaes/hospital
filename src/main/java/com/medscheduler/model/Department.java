package com.medscheduler.model;

public enum Department {
    GENERAL_PRACTICE("General Practice"),
    CARDIOLOGY("Cardiology"),
    NEUROLOGY("Neurology");

    private final String displayName;

    Department(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
