package com.beluga.beluga.domain.enums;

public enum QualificationLevel {
    TENTH("10th"),
    TWELFTH("12th"),
    UNDERGRAD("undergrad"),
    POST_GRAD("post-grad"),
    PHD("phd");

    private final String jsonValue;

    QualificationLevel(String jsonValue) {
        this.jsonValue = jsonValue;
    }

    public String getJsonValue() {
        return jsonValue;
    }

    public static QualificationLevel fromValue(String raw) {
        if (raw == null) {
            return UNDERGRAD;
        }
        String normalized = raw.trim().toLowerCase();
        for (QualificationLevel level : values()) {
            if (level.jsonValue.equals(normalized) || level.name().equalsIgnoreCase(normalized)) {
                return level;
            }
        }
        return switch (normalized) {
            case "10", "10th" -> TENTH;
            case "12", "12th" -> TWELFTH;
            case "post_grad", "postgrad", "post-grad" -> POST_GRAD;
            default -> throw new IllegalArgumentException("Invalid qualification level: " + raw);
        };
    }
}
