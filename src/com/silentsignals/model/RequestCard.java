package com.silentsignals.model;

/**
 * Represents a Request communication card (e.g., Please help me, I need something).
 *
 * OOPS Concepts:
 * - INHERITANCE: Extends CommunicationCard.
 * - POLYMORPHISM: Overrides formatForMessage() to preserve polite full-sentence requests.
 */
public class RequestCard extends CommunicationCard {

    private boolean polite;

    public RequestCard(String id, String label, String iconKey, boolean polite, boolean custom) {
        super(id, label, iconKey, "requests", custom);
        this.polite = polite;
    }

    public RequestCard(String id, String label, String iconKey) {
        this(id, label, iconKey, true, false);
    }

    public boolean isPolite() {
        return polite;
    }

    public void setPolite(boolean polite) {
        this.polite = polite;
    }

    @Override
    public String formatForMessage() {
        String text = getLabel();
        String lower = text.toLowerCase();
        if (lower.startsWith("please") || lower.startsWith("i ") || lower.startsWith("can ")) {
            return text;
        }
        return polite ? "Please " + lower : text;
    }

    @Override
    public String getCardColor() {
        return "#8EC5FC";
    }

    @Override
    public String getCardType() {
        return "RequestCard";
    }

    @Override
    public String getBehaviorTag() {
        return polite ? "Polite Request" : "Direct Request";
    }
}
