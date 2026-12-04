package com.silentsignals.model;

/**
 * Abstract base class representing a visual communication card.
 *
 * OOPS Concepts Demonstrated:
 * 1. ABSTRACTION: Declared abstract with abstract methods that subclasses must implement.
 * 2. ENCAPSULATION: All fields are private and accessed safely via getters and setters.
 */
public abstract class CommunicationCard implements Speakable {

    private String id;
    private String label;
    private String iconKey;
    private String categoryId;
    private boolean custom;

    protected CommunicationCard(String id, String label, String iconKey, String categoryId, boolean custom) {
        setId(id);
        setLabel(label);
        setIconKey(iconKey);
        setCategoryId(categoryId);
        this.custom = custom;
    }

    // --- Encapsulated Getters & Setters with Validation ---

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Card ID cannot be empty.");
        }
        this.id = id.trim();
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        if (label == null || label.trim().isEmpty()) {
            throw new IllegalArgumentException("Card label cannot be empty.");
        }
        this.label = label.trim();
    }

    public String getIconKey() {
        return iconKey;
    }

    public void setIconKey(String iconKey) {
        this.iconKey = (iconKey == null || iconKey.trim().isEmpty()) ? "message" : iconKey.trim();
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        if (categoryId == null || categoryId.trim().isEmpty()) {
            throw new IllegalArgumentException("Category ID cannot be empty.");
        }
        this.categoryId = categoryId.trim();
    }

    public boolean isCustom() {
        return custom;
    }

    public void setCustom(boolean custom) {
        this.custom = custom;
    }

    // --- Abstract Methods (Polymorphic behavior defined by subclasses) ---

    /**
     * Converts the card label into a meaningful phrase when building a message.
     */
    public abstract String formatForMessage();

    /**
     * Returns the card's pastel background color hex code for its category.
     */
    public abstract String getCardColor();

    /**
     * Returns the specific card type name (e.g., "EmotionCard").
     */
    public abstract String getCardType();

    /**
     * Returns a short description of how this card behaves in a sentence.
     */
    public abstract String getBehaviorTag();

    // --- Interface Implementation (Speakable) ---

    @Override
    public String getSpokenText() {
        return formatForMessage();
    }

    @Override
    public String getDisplaySummary() {
        return getCardType() + ": " + getLabel() + " -> \"" + formatForMessage() + "\"";
    }
}
