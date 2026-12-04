package com.silentsignals.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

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
    private final Set<String> contexts = new LinkedHashSet<>();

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

    public Set<String> getContexts() {
        return Collections.unmodifiableSet(contexts);
    }

    public CommunicationCard withContexts(String... situationContexts) {
        if (situationContexts != null) {
            for (String ctx : situationContexts) {
                if (ctx != null && !ctx.trim().isEmpty()) {
                    this.contexts.add(ctx.trim().toLowerCase());
                }
            }
        }
        return this;
    }

    public boolean matchesContext(String context) {
        if (context == null || context.trim().isEmpty() || "all".equalsIgnoreCase(context.trim())) {
            return true;
        }
        return contexts.contains(context.trim().toLowerCase());
    }

    // --- Abstract Methods (Polymorphic behavior defined by subclasses) ---

    public abstract String formatForMessage();

    public abstract String getCardColor();

    public abstract String getCardType();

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
