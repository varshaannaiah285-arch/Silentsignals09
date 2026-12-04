package com.silentsignals.service;

import com.silentsignals.model.Category;
import com.silentsignals.model.CommunicationCard;
import com.silentsignals.model.EmotionCard;
import com.silentsignals.model.GreetingCard;
import com.silentsignals.model.Message;
import com.silentsignals.model.NeedCard;
import com.silentsignals.model.RequestCard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manages in-memory categories, communication cards, active message building,
 * custom cards, and saved session messages.
 *
 * OOPS Concept: ENCAPSULATION & POLYMORPHISM
 * - All internal collections are private and synchronized for safe HTTP access.
 * - Stores and processes subclasses through CommunicationCard base references.
 */
public class MessageService {

    private final Map<String, Category> categories = new LinkedHashMap<>();
    private final Map<String, CommunicationCard> cardRegistry = new LinkedHashMap<>();
    private final Message currentMessage = new Message("active-message");
    private final List<Message> savedMessages = new ArrayList<>();
    private final AtomicInteger idSequence = new AtomicInteger(100);

    public MessageService() {
        initializeDefaultData();
    }

    private void initializeDefaultData() {
        Category emotions = new Category(
                "emotions",
                "Emotions",
                "Express how you are feeling right now",
                "#FFE67D",
                "#E0B828"
        );
        Category needs = new Category(
                "needs",
                "Basic Needs",
                "Communicate essential physical needs quickly",
                "#7CE8A6",
                "#2FA866"
        );
        Category requests = new Category(
                "requests",
                "Requests",
                "Ask for help, items, or an activity",
                "#8EC5FC",
                "#3B82D6"
        );
        Category greetings = new Category(
                "greetings",
                "Greetings",
                "Start or end conversations politely",
                "#FFB3D1",
                "#D95E8C"
        );

        categories.put(emotions.getId(), emotions);
        categories.put(needs.getId(), needs);
        categories.put(requests.getId(), requests);
        categories.put(greetings.getId(), greetings);

        // 1. Emotions: Happy, Sad, Angry, Scared, Excited
        registerCard(new EmotionCard("emo-happy", "Happy", "happy", "Positive", false));
        registerCard(new EmotionCard("emo-sad", "Sad", "sad", "Low", false));
        registerCard(new EmotionCard("emo-angry", "Angry", "angry", "Intense", false));
        registerCard(new EmotionCard("emo-scared", "Scared", "scared", "Alert", false));
        registerCard(new EmotionCard("emo-excited", "Excited", "excited", "Energetic", false));

        // 2. Basic Needs: Water, Food, Restroom, Sleep, Help
        registerCard(new NeedCard("need-water", "Water", "water", "High"));
        registerCard(new NeedCard("need-food", "Food", "food", "Medium"));
        registerCard(new NeedCard("need-restroom", "Restroom", "restroom", "High"));
        registerCard(new NeedCard("need-sleep", "Sleep", "sleep", "Medium"));
        registerCard(new NeedCard("need-help", "Help", "help", "Urgent"));

        // 3. Requests: Please help me, I need something, I want to go outside
        registerCard(new RequestCard("req-help", "Please help me", "please-help"));
        registerCard(new RequestCard("req-something", "I need something", "need-something"));
        registerCard(new RequestCard("req-outside", "I want to go outside", "go-outside"));

        // 4. Greetings: Hello, Thank you, Goodbye, Sorry
        registerCard(new GreetingCard("greet-hello", "Hello", "hello"));
        registerCard(new GreetingCard("greet-thanks", "Thank you", "thank-you"));
        registerCard(new GreetingCard("greet-bye", "Goodbye", "goodbye"));
        registerCard(new GreetingCard("greet-sorry", "Sorry", "sorry"));

        // Starter quick-access saved message for demonstration
        List<CommunicationCard> starter = new ArrayList<>();
        starter.add(cardRegistry.get("greet-hello"));
        starter.add(cardRegistry.get("req-help"));
        savedMessages.add(new Message("saved-1", "Quick Help Greeting", starter));
    }

    private void registerCard(CommunicationCard card) {
        cardRegistry.put(card.getId(), card);
        Category category = categories.get(card.getCategoryId());
        if (category != null) {
            category.addCard(card);
        }
    }

    public synchronized List<Category> getAllCategories() {
        return new ArrayList<>(categories.values());
    }

    public synchronized List<CommunicationCard> getAllCards() {
        return new ArrayList<>(cardRegistry.values());
    }

    public synchronized List<CommunicationCard> getCardsByCategory(String categoryId) {
        if (categoryId == null || categoryId.isEmpty() || "all".equalsIgnoreCase(categoryId)) {
            return getAllCards();
        }
        Category category = categories.get(categoryId.toLowerCase());
        if (category == null) {
            return Collections.emptyList();
        }
        return category.getCards();
    }

    public synchronized CommunicationCard getCardById(String cardId) {
        return cardRegistry.get(cardId);
    }

    public synchronized boolean addCardToMessage(String cardId) {
        CommunicationCard card = cardRegistry.get(cardId);
        if (card == null) {
            return false;
        }
        currentMessage.addCard(card);
        return true;
    }

    public synchronized boolean removeCardFromMessage(int index) {
        return currentMessage.removeCardAt(index);
    }

    public synchronized boolean removeLastCardFromMessage() {
        return currentMessage.removeLastCard();
    }

    public synchronized void clearCurrentMessage() {
        currentMessage.clear();
    }

    public synchronized Message getCurrentMessage() {
        return currentMessage;
    }

    public synchronized String getCombinedMessageText() {
        return currentMessage.buildCombinedMessage();
    }

    /**
     * Creates a new custom card using the appropriate subclass (Polymorphic creation).
     */
    public synchronized CommunicationCard createCustomCard(String categoryId, String label, String iconKey) {
        if (label == null || label.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a label for the custom card.");
        }
        String normalizedCat = (categoryId == null) ? "requests" : categoryId.trim().toLowerCase();
        String newId = "custom-" + idSequence.incrementAndGet();
        String chosenIcon = (iconKey == null || iconKey.trim().isEmpty()) ? "star" : iconKey.trim();

        CommunicationCard newCard;
        switch (normalizedCat) {
            case "emotions":
                newCard = new EmotionCard(newId, label, chosenIcon, "Custom", true);
                break;
            case "needs":
                newCard = new NeedCard(newId, label, chosenIcon, "Custom", true);
                break;
            case "greetings":
                newCard = new GreetingCard(newId, label, chosenIcon, "Custom", true);
                break;
            case "requests":
            default:
                newCard = new RequestCard(newId, label, chosenIcon, true, true);
                break;
        }
        registerCard(newCard);
        return newCard;
    }

    /**
     * Appends a one-time typed phrase from the on-screen keyboard to the message bar.
     */
    public synchronized CommunicationCard addTypedPhraseToMessage(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Typed message cannot be empty.");
        }
        String tempId = "typed-" + idSequence.incrementAndGet();
        CommunicationCard typedCard = new RequestCard(tempId, text.trim(), "keyboard", false, true);
        currentMessage.addCard(typedCard);
        return typedCard;
    }

    public synchronized Message saveCurrentMessage(String title) {
        if (currentMessage.isEmpty()) {
            throw new IllegalStateException("Select at least one card before saving a message.");
        }
        String msgId = "saved-" + idSequence.incrementAndGet();
        String safeTitle = (title == null || title.trim().isEmpty())
                ? "Saved Phrase #" + (savedMessages.size() + 1)
                : title.trim();
        Message snapshot = new Message(msgId, safeTitle, currentMessage.getSelectedCards());
        savedMessages.add(0, snapshot);
        return snapshot;
    }

    public synchronized List<Message> getSavedMessages() {
        return Collections.unmodifiableList(new ArrayList<>(savedMessages));
    }

    public synchronized boolean loadSavedMessage(String messageId) {
        for (Message saved : savedMessages) {
            if (saved.getId().equals(messageId)) {
                currentMessage.clear();
                for (CommunicationCard card : saved.getSelectedCards()) {
                    currentMessage.addCard(card);
                }
                return true;
            }
        }
        return false;
    }

    public synchronized boolean deleteSavedMessage(String messageId) {
        return savedMessages.removeIf(msg -> msg.getId().equals(messageId));
    }
}
