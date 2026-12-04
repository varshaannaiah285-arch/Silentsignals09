package com.silentsignals.model;

/**
 * Represents a Social interaction card (e.g., Good morning, Let's play, Talk to me, I am fine).
 */
public class SocialCard extends CommunicationCard {

    public SocialCard(String id, String label, String iconKey, boolean custom) {
        super(id, label, iconKey, "social", custom);
        withContexts("home", "college", "everyday");
    }

    public SocialCard(String id, String label, String iconKey) {
        this(id, label, iconKey, false);
    }

    @Override
    public String formatForMessage() {
        String text = getLabel();
        if ("talk to me".equalsIgnoreCase(text)) {
            return "Please talk to me";
        }
        return text;
    }

    @Override
    public String getCardColor() {
        return "#DDE4C9";
    }

    @Override
    public String getCardType() {
        return "SocialCard";
    }

    @Override
    public String getBehaviorTag() {
        return "Social Interaction";
    }
}
