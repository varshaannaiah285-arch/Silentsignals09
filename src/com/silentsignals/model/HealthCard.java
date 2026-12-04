package com.silentsignals.model;

/**
 * Represents a Health and medical communication card (e.g., Pain, Headache, Fever, Doctor).
 */
public class HealthCard extends CommunicationCard {

    public HealthCard(String id, String label, String iconKey, boolean custom) {
        super(id, label, iconKey, "health", custom);
        withContexts("hospital", "home");
    }

    public HealthCard(String id, String label, String iconKey) {
        this(id, label, iconKey, false);
    }

    @Override
    public String formatForMessage() {
        String lower = getLabel().toLowerCase();
        if (lower.startsWith("i ")) {
            return getLabel();
        }
        if ("doctor".equals(lower)) {
            return "I need a doctor";
        }
        if ("dizzy".equals(lower)) {
            return "I feel dizzy";
        }
        if ("headache".equals(lower) || "fever".equals(lower) || "stomach ache".equals(lower)) {
            return "I have a " + lower;
        }
        return "I have " + lower;
    }

    @Override
    public String getCardColor() {
        return "#D8E3F6";
    }

    @Override
    public String getCardType() {
        return "HealthCard";
    }

    @Override
    public String getBehaviorTag() {
        return "Health & Symptoms";
    }
}
