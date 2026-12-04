package com.silentsignals.model;

/**
 * Represents a Basic Need communication card (e.g., Water, Food, Restroom, Sleep, Help).
 *
 * OOPS Concepts:
 * - INHERITANCE: Extends CommunicationCard.
 * - POLYMORPHISM: Overrides formatForMessage() to express physical or immediate needs.
 */
public class NeedCard extends CommunicationCard {

    private String urgencyLevel;

    public NeedCard(String id, String label, String iconKey, String urgencyLevel, boolean custom) {
        super(id, label, iconKey, "needs", custom);
        setUrgencyLevel(urgencyLevel);
    }

    public NeedCard(String id, String label, String iconKey, String urgencyLevel) {
        this(id, label, iconKey, urgencyLevel, false);
    }

    public String getUrgencyLevel() {
        return urgencyLevel;
    }

    public void setUrgencyLevel(String urgencyLevel) {
        this.urgencyLevel = (urgencyLevel == null || urgencyLevel.trim().isEmpty()) ? "Normal" : urgencyLevel.trim();
    }

    @Override
    public String formatForMessage() {
        String lower = getLabel().toLowerCase();
        if ("sleep".equals(lower)) {
            return "I need to sleep";
        }
        if ("restroom".equals(lower)) {
            return "I need the restroom";
        }
        return "I need " + lower;
    }

    @Override
    public String getCardColor() {
        return "#7CE8A6";
    }

    @Override
    public String getCardType() {
        return "NeedCard";
    }

    @Override
    public String getBehaviorTag() {
        return "Need (" + urgencyLevel + " priority)";
    }
}
