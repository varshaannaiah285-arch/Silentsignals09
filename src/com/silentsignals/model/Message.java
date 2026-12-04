package com.silentsignals.model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a message composed of one or more selected CommunicationCard objects.
 *
 * OOPS Concepts:
 * - ENCAPSULATION: Internal card list is private and exposed only as an unmodifiable copy.
 * - POLYMORPHISM: buildCombinedMessage() calls card.formatForMessage() on CommunicationCard
 *   references, executing the overridden method of each concrete subclass at runtime.
 */
public class Message implements Speakable {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a");

    private String id;
    private String title;
    private String createdAt;
    private final List<CommunicationCard> selectedCards;

    public Message(String id) {
        this.id = id;
        this.title = "";
        this.createdAt = LocalTime.now().format(TIME_FMT);
        this.selectedCards = new ArrayList<>();
    }

    /**
     * Copy constructor used when saving a snapshot of the active message.
     */
    public Message(String id, String title, List<CommunicationCard> cards) {
        this.id = id;
        this.title = (title == null) ? "" : title.trim();
        this.createdAt = LocalTime.now().format(TIME_FMT);
        this.selectedCards = new ArrayList<>(cards);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = (title == null) ? "" : title.trim();
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void addCard(CommunicationCard card) {
        if (card != null) {
            selectedCards.add(card);
        }
    }

    public boolean removeCardAt(int index) {
        if (index < 0 || index >= selectedCards.size()) {
            return false;
        }
        selectedCards.remove(index);
        return true;
    }

    public boolean removeLastCard() {
        if (selectedCards.isEmpty()) {
            return false;
        }
        selectedCards.remove(selectedCards.size() - 1);
        return true;
    }

    public void clear() {
        selectedCards.clear();
    }

    public boolean isEmpty() {
        return selectedCards.isEmpty();
    }

    public int size() {
        return selectedCards.size();
    }

    public List<CommunicationCard> getSelectedCards() {
        return Collections.unmodifiableList(selectedCards);
    }

    /**
     * Polymorphically combines all selected cards into a readable, natural sentence.
     */
    public String buildCombinedMessage() {
        if (selectedCards.isEmpty()) {
            return "";
        }

        StringBuilder combined = new StringBuilder();
        for (int i = 0; i < selectedCards.size(); i++) {
            CommunicationCard card = selectedCards.get(i);
            // Dynamic dispatch: invokes EmotionCard / NeedCard / RequestCard / GreetingCard override
            String phrase = card.formatForMessage().trim();
            if (phrase.isEmpty()) {
                continue;
            }
            if (combined.length() > 0) {
                char lastChar = combined.charAt(combined.length() - 1);
                if (lastChar != '!' && lastChar != '?' && lastChar != '.') {
                    combined.append('.');
                }
                combined.append(' ');
            }
            combined.append(phrase);
        }

        if (combined.length() > 0) {
            char lastChar = combined.charAt(combined.length() - 1);
            if (lastChar != '!' && lastChar != '?' && lastChar != '.') {
                combined.append('.');
            }
        }
        return combined.toString();
    }

    @Override
    public String getSpokenText() {
        return buildCombinedMessage();
    }

    @Override
    public String getDisplaySummary() {
        return title.isEmpty() ? buildCombinedMessage() : title + ": " + buildCombinedMessage();
    }
}
