package com.silentsignals.model;

/**
 * Represents an Emotion communication card (e.g., Happy, Sad, Angry).
 *
 * OOPS Concepts:
 * - INHERITANCE: Extends CommunicationCard.
 * - POLYMORPHISM: Overrides formatForMessage(), getCardColor(), getCardType(), getBehaviorTag().
 */
public class EmotionCard extends CommunicationCard {

    private String moodTone;

    public EmotionCard(String id, String label, String iconKey, String moodTone, boolean custom) {
        super(id, label, iconKey, "emotions", custom);
        setMoodTone(moodTone);
    }

    public EmotionCard(String id, String label, String iconKey) {
        this(id, label, iconKey, "Expressive", false);
    }

    public String getMoodTone() {
        return moodTone;
    }

    public void setMoodTone(String moodTone) {
        this.moodTone = (moodTone == null || moodTone.trim().isEmpty()) ? "Expressive" : moodTone.trim();
    }

    @Override
    public String formatForMessage() {
        return "I feel " + getLabel().toLowerCase();
    }

    @Override
    public String getCardColor() {
        return "#FFE67D";
    }

    @Override
    public String getCardType() {
        return "EmotionCard";
    }

    @Override
    public String getBehaviorTag() {
        return "Emotion (" + moodTone + ")";
    }
}
