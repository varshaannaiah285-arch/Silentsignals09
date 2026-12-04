package com.silentsignals.model;

/**
 * Represents a Home and Daily Life communication card (e.g., Home, Family, Friends, Travel).
 */
public class DailyLifeCard extends CommunicationCard {

    public DailyLifeCard(String id, String label, String iconKey, boolean custom) {
        super(id, label, iconKey, "daily", custom);
        withContexts("home", "everyday");
    }

    public DailyLifeCard(String id, String label, String iconKey) {
        this(id, label, iconKey, false);
    }

    @Override
    public String formatForMessage() {
        return getLabel();
    }

    @Override
    public String getCardColor() {
        return "#DDEADF";
    }

    @Override
    public String getCardType() {
        return "DailyLifeCard";
    }

    @Override
    public String getBehaviorTag() {
        return "Home & Daily Life";
    }
}
