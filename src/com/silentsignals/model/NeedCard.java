package com.silentsignals.model;

/**
 * Represents a Basic Need communication card (e.g., Water, Food, Washroom, Medicine).
 */
public class NeedCard extends CommunicationCard {

    private String urgencyLevel;

    public NeedCard(String id, String label, String iconKey, String urgencyLevel, boolean custom) {
        super(id, label, iconKey, "needs", custom);
        setUrgencyLevel(urgencyLevel);
        withContexts("home", "hospital", "everyday");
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
        if ("hungry".equals(lower) || "thirsty".equals(lower)) {
            return "I am " + lower;
        }
        if ("sleep".equals(lower) || "rest".equals(lower)) {
            return "I need to " + lower;
        }
        if ("washroom".equals(lower) || "restroom".equals(lower)) {
            return "I need the " + lower;
        }
        return "I need " + lower;
    }

    @Override
    public String getCardColor() {
        return "#DDE8DE";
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
