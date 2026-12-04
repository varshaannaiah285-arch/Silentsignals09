package com.silentsignals.model;

/**
 * Represents a Greeting / Social expression card (e.g., Hello, Thank you, Goodbye, Sorry).
 *
 * OOPS Concepts:
 * - INHERITANCE: Extends CommunicationCard.
 * - POLYMORPHISM: Overrides formatForMessage() with friendly social punctuation.
 */
public class GreetingCard extends CommunicationCard {

    private String socialContext;

    public GreetingCard(String id, String label, String iconKey, String socialContext, boolean custom) {
        super(id, label, iconKey, "greetings", custom);
        setSocialContext(socialContext);
    }

    public GreetingCard(String id, String label, String iconKey) {
        this(id, label, iconKey, "Everyday", false);
    }

    public String getSocialContext() {
        return socialContext;
    }

    public void setSocialContext(String socialContext) {
        this.socialContext = (socialContext == null || socialContext.trim().isEmpty()) ? "Everyday" : socialContext.trim();
    }

    @Override
    public String formatForMessage() {
        String text = getLabel();
        if ("sorry".equalsIgnoreCase(text)) {
            return "I am sorry";
        }
        return text + "!";
    }

    @Override
    public String getCardColor() {
        return "#FFB3D1";
    }

    @Override
    public String getCardType() {
        return "GreetingCard";
    }

    @Override
    public String getBehaviorTag() {
        return "Greeting (" + socialContext + ")";
    }
}
