package com.silentsignals.model;

/**
 * Represents a Request communication card (e.g., I want, Please stop, Wait, Open).
 */
public class RequestCard extends CommunicationCard {

    private boolean polite;

    public RequestCard(String id, String label, String iconKey, boolean polite, boolean custom) {
        super(id, label, iconKey, "requests", custom);
        this.polite = polite;
        withContexts("home", "college", "hospital", "everyday");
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
        if (lower.startsWith("please") || lower.startsWith("i ") || lower.startsWith("can ") || lower.startsWith("excuse")) {
            return text;
        }
        if ("again".equals(lower) || "more".equals(lower)) {
            return text + ", please";
        }
        return polite ? "Please " + lower : text;
    }

    @Override
    public String getCardColor() {
        return "#FADBC7";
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
