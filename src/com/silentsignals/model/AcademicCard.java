package com.silentsignals.model;

/**
 * Represents a College and learning communication card (e.g., Class, Teacher, Notes, Doubt).
 */
public class AcademicCard extends CommunicationCard {

    public AcademicCard(String id, String label, String iconKey, boolean custom) {
        super(id, label, iconKey, "college", custom);
        withContexts("college");
    }

    public AcademicCard(String id, String label, String iconKey) {
        this(id, label, iconKey, false);
    }

    @Override
    public String formatForMessage() {
        String lower = getLabel().toLowerCase();
        if ("doubt".equals(lower)) {
            return "I have a doubt";
        }
        if ("break".equals(lower)) {
            return "I need a break";
        }
        if ("notes".equals(lower)) {
            return "I need notes";
        }
        return getLabel();
    }

    @Override
    public String getCardColor() {
        return "#FCE4CB";
    }

    @Override
    public String getCardType() {
        return "AcademicCard";
    }

    @Override
    public String getBehaviorTag() {
        return "College & Study";
    }
}
