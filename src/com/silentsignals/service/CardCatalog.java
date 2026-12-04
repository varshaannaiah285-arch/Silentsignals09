package com.silentsignals.service;

import com.silentsignals.model.AcademicCard;
import com.silentsignals.model.Category;
import com.silentsignals.model.CommunicationCard;
import com.silentsignals.model.DailyLifeCard;
import com.silentsignals.model.EmotionCard;
import com.silentsignals.model.GreetingCard;
import com.silentsignals.model.HealthCard;
import com.silentsignals.model.NeedCard;
import com.silentsignals.model.RequestCard;
import com.silentsignals.model.SocialCard;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Centralized, maintainable catalog of communication categories and starter cards
 * across Emotions, Basic Needs, Requests, Communication, Social, Health,
 * College, and Home & Daily Life.
 */
public final class CardCatalog {

    private CardCatalog() {
    }

    public static void populateCatalog(
            Map<String, Category> categories,
            Map<String, CommunicationCard> cardRegistry) {

        categories.put("emotions", new Category(
                "emotions", "Emotions", "Express how you feel inside", "#FBD9DD", "#EABCC2"));
        categories.put("needs", new Category(
                "needs", "Basic Needs", "Immediate physical comfort and essentials", "#DDE8DE", "#B7CEBA"));
        categories.put("requests", new Category(
                "requests", "Requests", "Ask for actions, pauses, or assistance", "#FADBC7", "#E6BEA4"));
        categories.put("everyday", new Category(
                "everyday", "Communication", "Quick answers and polite everyday words", "#E6DDF3", "#C8BBE0"));
        categories.put("social", new Category(
                "social", "Social", "Greet and connect warmly with others", "#DDE4C9", "#BCC6A2"));
        categories.put("health", new Category(
                "health", "Health", "Describe symptoms and medical needs", "#D8E3F6", "#B3C4E3"));
        categories.put("college", new Category(
                "college", "College", "Classes, teachers, notes, and campus life", "#FCE4CB", "#E5C5A3"));
        categories.put("daily", new Category(
                "daily", "Home & Daily Life", "Home routines, loved ones, and outings", "#DDEADF", "#B5CEB9"));

        List<CommunicationCard> cards = new ArrayList<>();

        // 1. Emotions
        cards.add(new EmotionCard("emo-happy", "Happy", "happy", "Positive", false));
        cards.add(new EmotionCard("emo-sad", "Sad", "sad", "Low", false));
        cards.add(new EmotionCard("emo-angry", "Angry", "angry", "Intense", false));
        cards.add(new EmotionCard("emo-scared", "Scared", "scared", "Alert", false));
        cards.add(new EmotionCard("emo-excited", "Excited", "excited", "Energetic", false));
        cards.add(new EmotionCard("emo-confused", "Confused", "confused", "Uncertain", false));
        cards.add(new EmotionCard("emo-tired", "Tired", "tired", "Low Energy", false));
        cards.add(new EmotionCard("emo-lonely", "Lonely", "lonely", "Quiet", false));
        cards.add(new EmotionCard("emo-worried", "Worried", "worried", "Anxious", false));
        cards.add(new EmotionCard("emo-calm", "Calm", "calm", "Peaceful", false));
        cards.add(new EmotionCard("emo-grateful", "Grateful", "grateful", "Warm", false));

        // 2. Basic Needs
        cards.add(new NeedCard("need-water", "Water", "water", "High").withContexts("home", "college", "hospital", "everyday"));
        cards.add(new NeedCard("need-food", "Food", "food", "Medium").withContexts("home", "college", "hospital", "everyday"));
        cards.add(new NeedCard("need-washroom", "Washroom", "restroom", "High").withContexts("home", "college", "hospital", "everyday"));
        cards.add(new NeedCard("need-sleep", "Sleep", "sleep", "Medium").withContexts("home", "hospital"));
        cards.add(new NeedCard("need-rest", "Rest", "rest", "Medium").withContexts("home", "college", "hospital"));
        cards.add(new NeedCard("need-help", "Help", "help", "Urgent").withContexts("home", "college", "hospital", "everyday"));
        cards.add(new NeedCard("need-medicine", "Medicine", "medicine", "High").withContexts("home", "hospital"));
        cards.add(new NeedCard("need-hungry", "Hungry", "hungry", "Medium").withContexts("home", "college", "everyday"));
        cards.add(new NeedCard("need-thirsty", "Thirsty", "thirsty", "Medium").withContexts("home", "college", "hospital", "everyday"));
        cards.add(new NeedCard("need-blanket", "Blanket", "blanket", "Normal").withContexts("home", "hospital"));

        // 3. Requests
        cards.add(new RequestCard("req-want", "I want", "want"));
        cards.add(new RequestCard("req-need", "I need", "need"));
        cards.add(new RequestCard("req-stop", "Please stop", "stop"));
        cards.add(new RequestCard("req-wait", "Wait", "wait"));
        cards.add(new RequestCard("req-come", "Come here", "come-here"));
        cards.add(new RequestCard("req-again", "Again", "again"));
        cards.add(new RequestCard("req-more", "More", "more"));
        cards.add(new RequestCard("req-open", "Open", "open"));
        cards.add(new RequestCard("req-close", "Close", "close"));
        cards.add(new RequestCard("req-help", "Please help me", "please-help"));
        cards.add(new RequestCard("req-excuse", "Excuse me", "excuse-me"));

        // 4. Communication (Everyday)
        cards.add(new GreetingCard("ev-yes", "Yes", "yes"));
        cards.add(new GreetingCard("ev-no", "No", "no"));
        cards.add(new GreetingCard("ev-thanks", "Thank you", "thank-you"));
        cards.add(new GreetingCard("ev-sorry", "Sorry", "sorry"));
        cards.add(new GreetingCard("ev-understand", "I don't understand", "not-understand"));
        cards.add(new GreetingCard("ev-please", "Please", "please"));
        cards.add(new GreetingCard("ev-maybe", "Maybe", "maybe"));

        // 5. Social
        cards.add(new SocialCard("soc-hello", "Hello", "hello").withContexts("home", "college", "hospital", "everyday"));
        cards.add(new SocialCard("soc-bye", "Goodbye", "goodbye").withContexts("home", "college", "hospital", "everyday"));
        cards.add(new SocialCard("soc-morning", "Good morning", "sunrise"));
        cards.add(new SocialCard("soc-night", "Good night", "moon").withContexts("home"));
        cards.add(new SocialCard("soc-talk", "Talk to me", "chat").withContexts("home", "college", "hospital", "everyday"));
        cards.add(new SocialCard("soc-play", "Let's play", "play").withContexts("home", "college"));
        cards.add(new SocialCard("soc-fine", "I am fine", "thumbs-up").withContexts("home", "college", "hospital", "everyday"));
        cards.add(new SocialCard("soc-how", "How are you?", "wave-chat"));

        // 6. Health
        cards.add(new HealthCard("hlth-pain", "Pain", "pain"));
        cards.add(new HealthCard("hlth-headache", "Headache", "headache"));
        cards.add(new HealthCard("hlth-fever", "Fever", "fever"));
        cards.add(new HealthCard("hlth-stomach", "Stomach ache", "stomach"));
        cards.add(new HealthCard("hlth-doctor", "Doctor", "doctor"));
        cards.add(new HealthCard("hlth-sick", "I feel sick", "sick"));
        cards.add(new HealthCard("hlth-dizzy", "Dizzy", "dizzy"));

        // 7. College
        cards.add(new AcademicCard("col-class", "Class", "classroom"));
        cards.add(new AcademicCard("col-teacher", "Teacher", "teacher"));
        cards.add(new AcademicCard("col-notes", "Notes", "notes"));
        cards.add(new AcademicCard("col-assignment", "Assignment", "assignment"));
        cards.add(new AcademicCard("col-doubt", "Doubt", "doubt"));
        cards.add(new AcademicCard("col-library", "Library", "library"));
        cards.add(new AcademicCard("col-break", "Break", "break"));
        cards.add(new AcademicCard("col-exam", "Exam", "exam"));

        // 8. Home and Daily Life
        cards.add(new DailyLifeCard("day-home", "Home", "home"));
        cards.add(new DailyLifeCard("day-family", "Family", "family"));
        cards.add(new DailyLifeCard("day-friends", "Friends", "friends").withContexts("home", "college", "everyday"));
        cards.add(new DailyLifeCard("day-travel", "Travel", "travel").withContexts("everyday"));
        cards.add(new DailyLifeCard("day-shopping", "Shopping", "shopping").withContexts("everyday"));
        cards.add(new DailyLifeCard("day-bathroom", "Bathroom", "bathroom").withContexts("home"));
        cards.add(new DailyLifeCard("day-kitchen", "Kitchen", "kitchen").withContexts("home"));
        cards.add(new DailyLifeCard("day-phone", "Phone", "phone").withContexts("home", "college", "hospital", "everyday"));

        for (CommunicationCard card : cards) {
            cardRegistry.put(card.getId(), card);
            Category category = categories.get(card.getCategoryId());
            if (category != null) {
                category.addCard(card);
            }
        }
    }
}
