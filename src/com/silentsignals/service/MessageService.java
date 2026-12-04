package com.silentsignals.service;

import com.silentsignals.db.UserRepository;
import com.silentsignals.model.Category;
import com.silentsignals.model.CommunicationCard;
import com.silentsignals.model.EmotionCard;
import com.silentsignals.model.GreetingCard;
import com.silentsignals.model.Message;
import com.silentsignals.model.NeedCard;
import com.silentsignals.model.RequestCard;
import com.silentsignals.model.User;
import com.silentsignals.model.UserPreferences;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manages communication categories, default & user-owned custom cards, per-user active
 * message builders, saved messages, and user preferences backed by H2 persistence.
 *
 * OOPS Concepts:
 * - ENCAPSULATION: Synchronized private state and user-scoped database operations.
 * - POLYMORPHISM: Overloaded saveCurrentMessage() methods (compile-time) and dynamic
 *   CommunicationCard dispatch (runtime).
 */
public class MessageService {

    private static final long DEFAULT_USER_ID = 0L;

    private final UserRepository userRepository;
    private final Map<String, Category> baseCategories = new LinkedHashMap<>();
    private final Map<String, CommunicationCard> defaultCardRegistry = new LinkedHashMap<>();
    private final Map<Long, Message> activeMessages = new HashMap<>();

    // Fallback in-memory stores used when constructed without a database (e.g. unit tests)
    private final Map<Long, List<CommunicationCard>> memoryCustomCards = new HashMap<>();
    private final Map<Long, List<Message>> memorySavedMessages = new HashMap<>();
    private final Map<Long, UserPreferences> memoryPreferences = new HashMap<>();
    private final AtomicInteger idSequence = new AtomicInteger(100);

    public MessageService() {
        this(null);
    }

    public MessageService(UserRepository userRepository) {
        this.userRepository = userRepository;
        initializeDefaultData();
    }

    private void initializeDefaultData() {
        CardCatalog.populateCatalog(baseCategories, defaultCardRegistry);

        // Starter quick-access phrase for standalone in-memory mode
        if (userRepository == null) {
            List<CommunicationCard> starter = new ArrayList<>();
            starter.add(defaultCardRegistry.get("soc-hello"));
            starter.add(defaultCardRegistry.get("req-help"));
            List<Message> defaultSaved = new ArrayList<>();
            defaultSaved.add(new Message("saved-1", "Quick Help Greeting", starter));
            memorySavedMessages.put(DEFAULT_USER_ID, defaultSaved);
        }
    }

    public synchronized List<CommunicationCard> filterCards(
            long userId, String categoryId, String context, String searchQuery) {
        String q = (searchQuery == null) ? "" : searchQuery.trim().toLowerCase();
        String cat = (categoryId == null || categoryId.trim().isEmpty()) ? "all" : categoryId.trim().toLowerCase();
        String ctx = (context == null || context.trim().isEmpty()) ? "all" : context.trim().toLowerCase();

        List<CommunicationCard> filtered = new ArrayList<>();
        for (CommunicationCard card : getAllCards(userId)) {
            if (!"all".equals(cat) && !card.getCategoryId().equalsIgnoreCase(cat)) {
                continue;
            }
            if (!card.matchesContext(ctx)) {
                continue;
            }
            if (!q.isEmpty()
                    && !card.getLabel().toLowerCase().contains(q)
                    && !card.formatForMessage().toLowerCase().contains(q)) {
                continue;
            }
            filtered.add(card);
        }
        return filtered;
    }

    // --- User-Scoped Board & Cards ---

    public synchronized List<Category> getCategoriesForUser(long userId) {
        List<CommunicationCard> customCards = getCustomCards(userId);
        List<Category> result = new ArrayList<>();
        for (Category base : baseCategories.values()) {
            Category copy = new Category(
                    base.getId(), base.getName(), base.getDescription(), base.getColorHex(), base.getBorderHex());
            for (CommunicationCard c : base.getCards()) {
                copy.addCard(c);
            }
            for (CommunicationCard custom : customCards) {
                if (copy.getId().equals(custom.getCategoryId())) {
                    copy.addCard(custom);
                }
            }
            result.add(copy);
        }
        return result;
    }

    public synchronized List<CommunicationCard> getAllCards(long userId) {
        List<CommunicationCard> all = new ArrayList<>(defaultCardRegistry.values());
        all.addAll(getCustomCards(userId));
        return all;
    }

    public synchronized CommunicationCard findCardForUser(long userId, String cardId) {
        CommunicationCard baseCard = defaultCardRegistry.get(cardId);
        if (baseCard != null) {
            return baseCard;
        }
        for (CommunicationCard custom : getCustomCards(userId)) {
            if (custom.getId().equals(cardId)) {
                return custom;
            }
        }
        return null;
    }

    private List<CommunicationCard> getCustomCards(long userId) {
        if (userRepository != null) {
            try {
                return userRepository.findCustomCardsByUser(userId);
            } catch (SQLException ex) {
                throw new IllegalStateException("Failed to load user custom cards.", ex);
            }
        }
        return memoryCustomCards.getOrDefault(userId, Collections.emptyList());
    }

    public synchronized CommunicationCard createCustomCard(long userId, String categoryId, String label, String iconKey) {
        if (label == null || label.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a label for the custom card.");
        }
        String normalizedCat = (categoryId == null) ? "requests" : categoryId.trim().toLowerCase();
        String newId = "custom-" + UUID.randomUUID().toString().substring(0, 8);
        String chosenIcon = (iconKey == null || iconKey.trim().isEmpty()) ? "star" : iconKey.trim();

        CommunicationCard newCard = UserRepository.instantiateCard(newId, normalizedCat, label.trim(), chosenIcon, true);
        if (userRepository != null) {
            try {
                userRepository.insertCustomCard(userId, newCard);
            } catch (SQLException ex) {
                throw new IllegalStateException("Could not save custom card to database.", ex);
            }
        } else {
            memoryCustomCards.computeIfAbsent(userId, k -> new ArrayList<>()).add(newCard);
        }
        return newCard;
    }

    public synchronized boolean deleteCustomCard(long userId, String cardId) {
        if (cardId == null || cardId.trim().isEmpty() || defaultCardRegistry.containsKey(cardId)) {
            return false;
        }
        if (userRepository != null) {
            try {
                return userRepository.deleteCustomCard(userId, cardId);
            } catch (SQLException ex) {
                throw new IllegalStateException("Could not delete custom card.", ex);
            }
        }
        List<CommunicationCard> list = memoryCustomCards.get(userId);
        return list != null && list.removeIf(c -> c.getId().equals(cardId));
    }

    // --- Active Message Building (User-scoped) ---

    public synchronized Message getCurrentMessage(long userId) {
        return activeMessages.computeIfAbsent(userId, id -> new Message("active-" + id));
    }

    public synchronized boolean addCardToMessage(long userId, String cardId) {
        CommunicationCard card = findCardForUser(userId, cardId);
        if (card == null) {
            return false;
        }
        getCurrentMessage(userId).addCard(card);
        return true;
    }

    public synchronized boolean removeCardFromMessage(long userId, int index) {
        return getCurrentMessage(userId).removeCardAt(index);
    }

    public synchronized boolean removeLastCardFromMessage(long userId) {
        return getCurrentMessage(userId).removeLastCard();
    }

    public synchronized void clearCurrentMessage(long userId) {
        getCurrentMessage(userId).clear();
    }

    public synchronized CommunicationCard addTypedPhraseToMessage(long userId, String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Typed message cannot be empty.");
        }
        String tempId = "typed-" + idSequence.incrementAndGet();
        CommunicationCard typedCard = new RequestCard(tempId, text.trim(), "keyboard", false, true);
        getCurrentMessage(userId).addCard(typedCard);
        return typedCard;
    }

    // --- Saved Messages (User-scoped, Compile-time Overloading) ---

    public synchronized Message saveCurrentMessage(long userId) {
        return saveCurrentMessage(userId, null);
    }

    public synchronized Message saveCurrentMessage(long userId, String title) {
        Message active = getCurrentMessage(userId);
        if (active.isEmpty()) {
            throw new IllegalStateException("Select at least one card before saving a message.");
        }
        List<CommunicationCard> snapshotCards = active.getSelectedCards();
        String defaultTitle = buildDefaultTitle(snapshotCards);
        String safeTitle = (title == null || title.trim().isEmpty()) ? defaultTitle : title.trim();
        if (safeTitle.length() > 80) {
            safeTitle = safeTitle.substring(0, 80);
        }

        String msgId = "saved-" + UUID.randomUUID().toString().substring(0, 8);
        Message snapshot = new Message(msgId, safeTitle, snapshotCards);

        if (userRepository != null) {
            try {
                userRepository.insertSavedMessage(userId, snapshot);
            } catch (SQLException ex) {
                throw new IllegalStateException("Could not save message to database.", ex);
            }
        } else {
            memorySavedMessages.computeIfAbsent(userId, k -> new ArrayList<>()).add(0, snapshot);
        }
        return snapshot;
    }

    private String buildDefaultTitle(List<CommunicationCard> cards) {
        StringBuilder sb = new StringBuilder();
        int limit = Math.min(3, cards.size());
        for (int i = 0; i < limit; i++) {
            if (i > 0) sb.append(" + ");
            sb.append(cards.get(i).getLabel());
        }
        return sb.toString();
    }

    public synchronized List<Message> getSavedMessages(long userId) {
        if (userRepository != null) {
            try {
                return Collections.unmodifiableList(userRepository.findSavedMessagesByUser(userId));
            } catch (SQLException ex) {
                throw new IllegalStateException("Could not load saved messages.", ex);
            }
        }
        return Collections.unmodifiableList(new ArrayList<>(
                memorySavedMessages.getOrDefault(userId, Collections.emptyList())));
    }

    public synchronized boolean loadSavedMessage(long userId, String messageId) {
        for (Message saved : getSavedMessages(userId)) {
            if (saved.getId().equals(messageId)) {
                Message active = getCurrentMessage(userId);
                active.clear();
                for (CommunicationCard card : saved.getSelectedCards()) {
                    active.addCard(card);
                }
                return true;
            }
        }
        return false;
    }

    public synchronized boolean deleteSavedMessage(long userId, String messageId) {
        if (userRepository != null) {
            try {
                return userRepository.deleteSavedMessage(userId, messageId);
            } catch (SQLException ex) {
                throw new IllegalStateException("Could not delete saved message.", ex);
            }
        }
        List<Message> list = memorySavedMessages.get(userId);
        return list != null && list.removeIf(msg -> msg.getId().equals(messageId));
    }

    // --- User Preferences (User-scoped) ---

    public synchronized UserPreferences getPreferences(User user) {
        if (userRepository != null) {
            try {
                return userRepository.getPreferences(user.getId(), user.getFullName());
            } catch (SQLException ex) {
                throw new IllegalStateException("Could not load user preferences.", ex);
            }
        }
        return memoryPreferences.computeIfAbsent(
                user.getId(), id -> UserPreferences.defaultsFor(id, user.getFullName()));
    }

    public synchronized UserPreferences updatePreferences(UserPreferences updated) {
        if (userRepository != null) {
            try {
                userRepository.savePreferences(updated);
                return updated;
            } catch (SQLException ex) {
                throw new IllegalStateException("Could not save user preferences.", ex);
            }
        }
        memoryPreferences.put(updated.getUserId(), updated);
        return updated;
    }

    // --- Single-User Convenience Methods (Preserved for OOPS tests) ---

    public synchronized List<Category> getAllCategories() {
        return getCategoriesForUser(DEFAULT_USER_ID);
    }

    public synchronized List<CommunicationCard> getAllCards() {
        return getAllCards(DEFAULT_USER_ID);
    }

    public synchronized List<CommunicationCard> getCardsByCategory(String categoryId) {
        if (categoryId == null || categoryId.isEmpty() || "all".equalsIgnoreCase(categoryId)) {
            return getAllCards(DEFAULT_USER_ID);
        }
        for (Category c : getCategoriesForUser(DEFAULT_USER_ID)) {
            if (c.getId().equalsIgnoreCase(categoryId)) {
                return c.getCards();
            }
        }
        return Collections.emptyList();
    }

    public synchronized boolean addCardToMessage(String cardId) {
        return addCardToMessage(DEFAULT_USER_ID, cardId);
    }

    public synchronized boolean removeCardFromMessage(int index) {
        return removeCardFromMessage(DEFAULT_USER_ID, index);
    }

    public synchronized boolean removeLastCardFromMessage() {
        return removeLastCardFromMessage(DEFAULT_USER_ID);
    }

    public synchronized void clearCurrentMessage() {
        clearCurrentMessage(DEFAULT_USER_ID);
    }

    public synchronized Message getCurrentMessage() {
        return getCurrentMessage(DEFAULT_USER_ID);
    }

    public synchronized String getCombinedMessageText() {
        return getCurrentMessage(DEFAULT_USER_ID).buildCombinedMessage();
    }

    public synchronized CommunicationCard createCustomCard(String categoryId, String label, String iconKey) {
        return createCustomCard(DEFAULT_USER_ID, categoryId, label, iconKey);
    }

    public synchronized Message saveCurrentMessage() {
        return saveCurrentMessage(DEFAULT_USER_ID);
    }

    public synchronized Message saveCurrentMessage(String title) {
        return saveCurrentMessage(DEFAULT_USER_ID, title);
    }

    public synchronized List<Message> getSavedMessages() {
        return getSavedMessages(DEFAULT_USER_ID);
    }

    public synchronized boolean loadSavedMessage(String messageId) {
        return loadSavedMessage(DEFAULT_USER_ID, messageId);
    }

    public synchronized boolean deleteSavedMessage(String messageId) {
        return deleteSavedMessage(DEFAULT_USER_ID, messageId);
    }
}
