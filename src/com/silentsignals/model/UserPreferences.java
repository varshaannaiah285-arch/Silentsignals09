package com.silentsignals.model;

/**
 * Encapsulates per-user accessibility and profile preferences persisted in H2.
 */
public class UserPreferences {

    private long userId;
    private String profileName;
    private double speechRate;
    private boolean largeCards;
    private boolean highContrast;
    private boolean autoSpeakCard;
    private boolean showIntro;

    public UserPreferences(
            long userId,
            String profileName,
            double speechRate,
            boolean largeCards,
            boolean highContrast,
            boolean autoSpeakCard,
            boolean showIntro) {
        this.userId = userId;
        setProfileName(profileName);
        setSpeechRate(speechRate);
        this.largeCards = largeCards;
        this.highContrast = highContrast;
        this.autoSpeakCard = autoSpeakCard;
        this.showIntro = showIntro;
    }

    public static UserPreferences defaultsFor(long userId, String fullName) {
        String firstWord = (fullName == null || fullName.trim().isEmpty())
                ? "User"
                : fullName.trim().split("\\s+")[0];
        if (firstWord.length() > 24) {
            firstWord = firstWord.substring(0, 24);
        }
        return new UserPreferences(userId, firstWord, 1.0, false, false, false, true);
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getProfileName() {
        return profileName;
    }

    public void setProfileName(String profileName) {
        String cleaned = (profileName == null || profileName.trim().isEmpty()) ? "User" : profileName.trim();
        this.profileName = cleaned.length() > 24 ? cleaned.substring(0, 24) : cleaned;
    }

    public double getSpeechRate() {
        return speechRate;
    }

    public void setSpeechRate(double speechRate) {
        if (speechRate < 0.6) {
            this.speechRate = 0.6;
        } else if (speechRate > 1.4) {
            this.speechRate = 1.4;
        } else {
            this.speechRate = Math.round(speechRate * 10.0) / 10.0;
        }
    }

    public boolean isLargeCards() {
        return largeCards;
    }

    public void setLargeCards(boolean largeCards) {
        this.largeCards = largeCards;
    }

    public boolean isHighContrast() {
        return highContrast;
    }

    public void setHighContrast(boolean highContrast) {
        this.highContrast = highContrast;
    }

    public boolean isAutoSpeakCard() {
        return autoSpeakCard;
    }

    public void setAutoSpeakCard(boolean autoSpeakCard) {
        this.autoSpeakCard = autoSpeakCard;
    }

    public boolean isShowIntro() {
        return showIntro;
    }

    public void setShowIntro(boolean showIntro) {
        this.showIntro = showIntro;
    }
}
