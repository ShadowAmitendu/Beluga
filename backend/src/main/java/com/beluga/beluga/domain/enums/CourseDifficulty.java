package com.beluga.beluga.domain.enums;

public enum CourseDifficulty {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced");

    private final String label;

    CourseDifficulty(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static CourseDifficulty fromValue(String raw) {
        if (raw == null) {
            return BEGINNER;
        }
        for (CourseDifficulty d : values()) {
            if (d.label.equalsIgnoreCase(raw.trim()) || d.name().equalsIgnoreCase(raw.trim())) {
                return d;
            }
        }
        throw new IllegalArgumentException("Invalid course difficulty: " + raw);
    }
}
