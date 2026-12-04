package com.silentsignals.model;

/**
 * Represents an Everyday Communication card (e.g., Yes, No, Thank you, Hello, I don't understand).
 */
public class GreetingCard extends CommunicationCard {

    private String socialContext;

    public GreetingCard(String id, String label, String iconKey, String socialContext, boolean custom) {
        super(id, label, iconKey, "everyday", custom);
        setSocialContext(socialContext);
        withContexts("home", "college", "hospital", "everyday");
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
        String lower = text.toLowerCase();
        if ("sorry".equals(lower)) {
            return "I am sorry";
        }
        if ("yes".equals(lower) || "no".equals(lower) || "maybe".equals(lower) || "please".equals(lower) || lower.startsWith("i ")) {
            return text;
        }
        return text + "!";
    }

    @Override
    public String getCardColor() {
        return "#E6DDF3";
    }

    @Override
    public String getCardType() {
        return "GreetingCard";
    }

    @Override
    public String getBehaviorTag() {
        return "Everyday (" + socialContext + ")";
    }
}
