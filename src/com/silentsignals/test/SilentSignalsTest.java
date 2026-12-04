package com.silentsignals.test;

import com.silentsignals.model.CommunicationCard;
import com.silentsignals.model.EmotionCard;
import com.silentsignals.model.GreetingCard;
import com.silentsignals.model.Message;
import com.silentsignals.model.NeedCard;
import com.silentsignals.model.RequestCard;
import com.silentsignals.model.Speakable;
import com.silentsignals.service.MessageService;

/**
 * Self-contained verification tests for Silent Signals Java OOPS implementation
 * and MessageService operations (no external test libraries required).
 */
public class SilentSignalsTest {

    private static int passed = 0;

    public static void main(String[] args) {
        testAbstractionAndInheritance();
        testPolymorphism();
        testEncapsulationValidation();
        testMessageBuildingAndSessionActions();
        testCustomCardCreation();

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

        assertEquals(4, service.getAllCategories().size(), "Should load 4 categories");
        assertEquals(17, service.getAllCards().size(), "Should load 17 starter cards");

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
    }

    private static void testCustomCardCreation() {
        MessageService service = new MessageService();
        CommunicationCard customNeed = service.createCustomCard("needs", "Juice", "water");
        assertEquals("NeedCard", customNeed.getCardType(), "Custom card uses NeedCard subclass");
        assertTrue(customNeed.isCustom(), "Custom flag is true");
        assertEquals("I need juice", customNeed.formatForMessage(), "Custom NeedCard uses NeedCard behavior");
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
