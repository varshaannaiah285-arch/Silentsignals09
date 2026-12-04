package com.silentsignals.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a communication category (Emotions, Basic Needs, Requests, Greetings).
 *
 * OOPS Concept: ENCAPSULATION (private fields, unmodifiable list getter, controlled add method).
 */
public class Category {

    private String id;
    private String name;
    private String description;
    private String colorHex;
    private String borderHex;
    private final List<CommunicationCard> cards;

    public Category(String id, String name, String description, String colorHex, String borderHex) {
        setId(id);
        setName(name);
        setDescription(description);
        setColorHex(colorHex);
        setBorderHex(borderHex);
        this.cards = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Category ID cannot be empty.");
        }
        this.id = id.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = (description == null) ? "" : description.trim();
    }

    public String getColorHex() {
        return colorHex;
    }

    public void setColorHex(String colorHex) {
        this.colorHex = (colorHex == null || colorHex.trim().isEmpty()) ? "#E8EEF2" : colorHex.trim();
    }

    public String getBorderHex() {
        return borderHex;
    }

    public void setBorderHex(String borderHex) {
        this.borderHex = (borderHex == null || borderHex.trim().isEmpty()) ? "#94A3B8" : borderHex.trim();
    }

    public void addCard(CommunicationCard card) {
        if (card != null) {
            this.cards.add(card);
        }
    }

    public List<CommunicationCard> getCards() {
        return Collections.unmodifiableList(cards);
    }
}
