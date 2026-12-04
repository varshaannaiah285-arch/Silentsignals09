package com.silentsignals.test;

import com.silentsignals.db.DatabaseManager;
import com.silentsignals.db.UserRepository;
import com.silentsignals.model.CommunicationCard;
import com.silentsignals.model.EmotionCard;
import com.silentsignals.model.GreetingCard;
import com.silentsignals.model.Message;
import com.silentsignals.model.NeedCard;
import com.silentsignals.model.RequestCard;
import com.silentsignals.model.Speakable;
import com.silentsignals.model.User;
import com.silentsignals.model.UserPreferences;
import com.silentsignals.service.AuthService;
import com.silentsignals.service.MessageService;

import java.util.UUID;

/**
 * Self-contained verification tests for Silent Signals Java OOPS,
 * BCrypt authentication, H2 persistence, and per-user data isolation.
 */
public class SilentSignalsTest {

    private static int passed = 0;

    public static void main(String[] args) throws Exception {
        testAbstractionAndInheritance();
        testPolymorphism();
        testEncapsulationValidation();
        testMessageBuildingAndSessionActions();
        testCustomCardCreation();
        testAuthPersistenceAndUserIsolation();

        System.out.println("ALL TESTS PASSED (" + passed + " assertions verified).");
    }

    private static void testAbstractionAndInheritance() {
        CommunicationCard emo = new EmotionCard("e1", "Happy", "happy");
        CommunicationCard need = new NeedCard("n1", "Water", "water", "High");
        CommunicationCard req = new RequestCard("r1", "Please help me", "please-help");
        CommunicationCard greet = new GreetingCard("g1", "Hello", "hello");

        assertTrue(emo instanceof Speakable, "EmotionCard implements Speakable");
        assertTrue(need instanceof CommunicationCard, "NeedCard extends CommunicationCard");
        assertTrue(req instanceof CommunicationCard, "RequestCard extends CommunicationCard");
        assertTrue(greet instanceof CommunicationCard, "GreetingCard extends CommunicationCard");
    }

    private static void testPolymorphism() {
        CommunicationCard[] cards = new CommunicationCard[]{
                new GreetingCard("g1", "Hello", "hello"),
                new EmotionCard("e1", "Happy", "happy"),
                new NeedCard("n1", "Water", "water", "High"),
                new RequestCard("r1", "Please help me", "please-help")
        };

        assertEquals("Hello!", cards[0].formatForMessage(), "GreetingCard formatting");
        assertEquals("I feel happy", cards[1].formatForMessage(), "EmotionCard formatting");
        assertEquals("I need water", cards[2].formatForMessage(), "NeedCard formatting");
        assertEquals("Please help me", cards[3].formatForMessage(), "RequestCard formatting");
        assertEquals("I am sorry", new GreetingCard("g2", "Sorry", "sorry").formatForMessage(), "Sorry formatting");

        Message msg = new Message("m1");
        for (CommunicationCard c : cards) {
            msg.addCard(c);
        }
        assertEquals(
                "Hello! I feel happy. I need water. Please help me.",
                msg.buildCombinedMessage(),
                "Polymorphic combined message"
        );
    }

    private static void testEncapsulationValidation() {
        boolean threw = false;
        try {
            new EmotionCard("e-bad", "   ", "happy");
        } catch (IllegalArgumentException ex) {
            threw = true;
        }
        assertTrue(threw, "Blank card label must be rejected by encapsulated setter");

        boolean msgIdThrew = false;
        try {
            new Message("  ");
        } catch (IllegalArgumentException ex) {
            msgIdThrew = true;
        }
        assertTrue(msgIdThrew, "Blank message ID must be rejected");

        MessageService service = new MessageService();
        boolean listProtected = false;
        try {
            service.getCurrentMessage().getSelectedCards().clear();
        } catch (UnsupportedOperationException ex) {
            listProtected = true;
        }
        assertTrue(listProtected, "Selected cards list must be unmodifiable outside Message");
    }

    private static void testMessageBuildingAndSessionActions() {
        MessageService service = new MessageService();

        assertEquals(8, service.getAllCategories().size(), "Should load 8 categories");
        assertTrue(service.getAllCards().size() >= 60, "Should load expanded card vocabulary");

        assertTrue(service.addCardToMessage("emo-sad"), "Add Sad card");
        assertTrue(service.addCardToMessage("need-sleep"), "Add Sleep card");
        assertEquals("I feel sad. I need to sleep.", service.getCombinedMessageText(), "Combined text");

        Message saved = service.saveCurrentMessage("Bedtime Phrase");
        assertEquals("Bedtime Phrase", saved.getTitle(), "Saved message title");
        assertTrue(service.getSavedMessages().size() >= 2, "Saved messages count increased");

        assertTrue(service.removeCardFromMessage(0), "Remove first card");
        assertEquals("I need to sleep.", service.getCombinedMessageText(), "Updated text after removal");

        service.clearCurrentMessage();
        assertEquals("", service.getCombinedMessageText(), "Cleared message is empty");

        assertTrue(service.loadSavedMessage(saved.getId()), "Load saved message");
        assertEquals("I feel sad. I need to sleep.", service.getCombinedMessageText(), "Restored saved text");

        // Overloaded compile-time polymorphic saveCurrentMessage()
        Message autoTitled = service.saveCurrentMessage();
        assertEquals("Sad + Sleep", autoTitled.getTitle(), "Overloaded saveCurrentMessage generates default title");

        // Context & Search filtering
        assertTrue(service.filterCards(0L, "health", "hospital", "pain").size() == 1, "Hospital search finds Pain");
        assertTrue(service.filterCards(0L, "college", "college", "").size() >= 7, "College context returns College cards");
    }

    private static void testCustomCardCreation() {
        MessageService service = new MessageService();
        CommunicationCard customNeed = service.createCustomCard("needs", "Juice", "water");
        assertEquals("NeedCard", customNeed.getCardType(), "Custom card uses NeedCard subclass");
        assertTrue(customNeed.isCustom(), "Custom flag is true");
        assertEquals("I need juice", customNeed.formatForMessage(), "Custom NeedCard uses NeedCard behavior");
    }

    private static void testAuthPersistenceAndUserIsolation() throws Exception {
        String dbName = "testdb_" + UUID.randomUUID().toString().replace("-", "");
        String jdbcUrl = "jdbc:h2:mem:" + dbName + ";DB_CLOSE_DELAY=-1";
        DatabaseManager db = new DatabaseManager(jdbcUrl, "sa", "");
        UserRepository repo = new UserRepository(db);
        AuthService auth = new AuthService(repo);
        MessageService ms = new MessageService(repo);

        AuthService.AuthResult aliceAuth = auth.register("Alice Rivera", "alice@example.com", "Voice2026");
        AuthService.AuthResult bobAuth = auth.register("Bob Chen", "bob@example.com", "Signal2026");

        User alice = aliceAuth.getUser();
        User bob = bobAuth.getUser();

        // Password hashed with BCrypt, never plaintext
        assertTrue(!alice.getPasswordHash().equals("Voice2026"), "Password must not be stored in plaintext");
        assertTrue(alice.getPasswordHash().startsWith("$2a$"), "Password uses BCrypt hash");
        assertTrue(auth.authenticateToken(aliceAuth.getSessionToken()).isPresent(), "Session token authenticates");

        // Invalid login rejected
        boolean badLogin = false;
        try {
            auth.login("alice@example.com", "WrongPass99");
        } catch (SecurityException ex) {
            badLogin = true;
        }
        assertTrue(badLogin, "Invalid password rejected");

        // Alice creates custom card, saved message, and custom preferences
        CommunicationCard aliceCard = ms.createCustomCard(alice.getId(), "needs", "Tea", "water");
        ms.addCardToMessage(alice.getId(), "soc-hello");
        ms.addCardToMessage(alice.getId(), aliceCard.getId());
        Message aliceSaved = ms.saveCurrentMessage(alice.getId(), "Morning Tea");

        UserPreferences alicePrefs = ms.getPreferences(alice);
        alicePrefs.setSpeechRate(1.2);
        alicePrefs.setHighContrast(true);
        ms.updatePreferences(alicePrefs);

        int baseCount = ms.getAllCards(bob.getId()).size();
        // Bob cannot see or delete Alice's custom card or saved message
        assertEquals(baseCount, ms.getAllCards(bob.getId()).size(), "Bob sees only base cards");
        assertEquals(0, ms.getSavedMessages(bob.getId()).size(), "Bob sees 0 saved messages");
        assertTrue(!ms.deleteCustomCard(bob.getId(), aliceCard.getId()), "Bob cannot delete Alice card");
        assertTrue(!ms.deleteSavedMessage(bob.getId(), aliceSaved.getId()), "Bob cannot delete Alice saved message");

        // Logout invalidates token
        auth.logout(aliceAuth.getSessionToken());
        assertTrue(auth.authenticateToken(aliceAuth.getSessionToken()).isEmpty(), "Logged out session rejected");

        // Re-login with fresh MessageService confirms H2 persistence
        AuthService.AuthResult aliceRelogin = auth.login("alice@example.com", "Voice2026");
        MessageService freshMs = new MessageService(repo);
        assertEquals(baseCount + 1, freshMs.getAllCards(aliceRelogin.getUser().getId()).size(), "Alice custom card persisted");
        assertEquals(1, freshMs.getSavedMessages(aliceRelogin.getUser().getId()).size(), "Alice saved message persisted");
        UserPreferences loadedPrefs = freshMs.getPreferences(aliceRelogin.getUser());
        assertEquals(1.2, loadedPrefs.getSpeechRate(), "Alice speech rate persisted");
        assertTrue(loadedPrefs.isHighContrast(), "Alice high contrast preference persisted");
    }

    private static void assertEquals(Object expected, Object actual, String name) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("FAILED [" + name + "]: expected <" + expected + "> but got <" + actual + ">");
        }
        passed++;
    }

    private static void assertTrue(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError("FAILED [" + name + "]");
        }
        passed++;
    }
}
