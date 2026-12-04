package com.silentsignals.web;

import com.silentsignals.model.Category;
import com.silentsignals.model.CommunicationCard;
import com.silentsignals.model.Message;
import com.silentsignals.model.User;
import com.silentsignals.model.UserPreferences;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lightweight, zero-dependency JSON serialization & flat-object parsing helper
 * for beginner-friendly Java HTTP communication.
 */
public final class JsonUtil {

    private JsonUtil() {
    }

    public static String escape(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(text.length() + 16);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '\\': sb.append("\\\\"); break;
                case '"': sb.append("\\\""); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    public static String userToJson(User user) {
        return "{"
                + "\"id\":" + user.getId() + ","
                + "\"fullName\":\"" + escape(user.getFullName()) + "\","
                + "\"email\":\"" + escape(user.getEmail()) + "\""
                + "}";
    }

    public static String preferencesToJson(UserPreferences prefs) {
        return "{"
                + "\"profileName\":\"" + escape(prefs.getProfileName()) + "\","
                + "\"speechRate\":" + prefs.getSpeechRate() + ","
                + "\"largeCards\":" + prefs.isLargeCards() + ","
                + "\"highContrast\":" + prefs.isHighContrast() + ","
                + "\"autoSpeakCard\":" + prefs.isAutoSpeakCard() + ","
                + "\"showIntro\":" + prefs.isShowIntro()
                + "}";
    }

    public static String cardToJson(CommunicationCard card) {
        StringBuilder ctxJson = new StringBuilder("[");
        int idx = 0;
        for (String ctx : card.getContexts()) {
            if (idx++ > 0) ctxJson.append(',');
            ctxJson.append('"').append(escape(ctx)).append('"');
        }
        ctxJson.append(']');

        return "{"
                + "\"id\":\"" + escape(card.getId()) + "\","
                + "\"label\":\"" + escape(card.getLabel()) + "\","
                + "\"iconKey\":\"" + escape(card.getIconKey()) + "\","
                + "\"categoryId\":\"" + escape(card.getCategoryId()) + "\","
                + "\"custom\":" + card.isCustom() + ","
                + "\"cardType\":\"" + escape(card.getCardType()) + "\","
                + "\"cardColor\":\"" + escape(card.getCardColor()) + "\","
                + "\"formattedPhrase\":\"" + escape(card.formatForMessage()) + "\","
                + "\"behaviorTag\":\"" + escape(card.getBehaviorTag()) + "\","
                + "\"contexts\":" + ctxJson
                + "}";
    }

    public static String categoryToJson(Category cat) {
        return "{"
                + "\"id\":\"" + escape(cat.getId()) + "\","
                + "\"name\":\"" + escape(cat.getName()) + "\","
                + "\"description\":\"" + escape(cat.getDescription()) + "\","
                + "\"colorHex\":\"" + escape(cat.getColorHex()) + "\","
                + "\"borderHex\":\"" + escape(cat.getBorderHex()) + "\","
                + "\"cardCount\":" + cat.getCards().size()
                + "}";
    }

    public static String messageToJson(Message msg) {
        StringBuilder cardsJson = new StringBuilder("[");
        List<CommunicationCard> selected = msg.getSelectedCards();
        for (int i = 0; i < selected.size(); i++) {
            if (i > 0) cardsJson.append(',');
            cardsJson.append(cardToJson(selected.get(i)));
        }
        cardsJson.append(']');

        return "{"
                + "\"id\":\"" + escape(msg.getId()) + "\","
                + "\"title\":\"" + escape(msg.getTitle()) + "\","
                + "\"createdAt\":\"" + escape(msg.getCreatedAt()) + "\","
                + "\"combinedText\":\"" + escape(msg.buildCombinedMessage()) + "\","
                + "\"cards\":" + cardsJson
                + "}";
    }

    public static String boardToJson(
            User user,
            UserPreferences preferences,
            List<Category> categories,
            List<CommunicationCard> cards,
            Message currentMessage,
            List<Message> savedMessages) {
        StringBuilder sb = new StringBuilder();
        sb.append('{');
        sb.append("\"user\":").append(userToJson(user)).append(',');
        sb.append("\"preferences\":").append(preferencesToJson(preferences)).append(',');

        sb.append("\"categories\":[");
        for (int i = 0; i < categories.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(categoryToJson(categories.get(i)));
        }
        sb.append("],");

        sb.append("\"cards\":[");
        for (int i = 0; i < cards.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(cardToJson(cards.get(i)));
        }
        sb.append("],");

        sb.append("\"currentMessage\":").append(messageToJson(currentMessage)).append(',');

        sb.append("\"savedMessages\":[");
        for (int i = 0; i < savedMessages.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(messageToJson(savedMessages.get(i)));
        }
        sb.append("]}");

        return sb.toString();
    }

    public static String errorJson(String message) {
        return "{\"error\":\"" + escape(message) + "\"}";
    }

    public static Map<String, String> parseFlatJson(String json) {
        Map<String, String> result = new LinkedHashMap<>();
        if (json == null) {
            return result;
        }
        String trimmed = json.trim();
        if (trimmed.length() < 2 || trimmed.charAt(0) != '{') {
            return result;
        }

        int i = 1;
        int n = trimmed.length();
        while (i < n) {
            while (i < n && (Character.isWhitespace(trimmed.charAt(i)) || trimmed.charAt(i) == ',')) {
                i++;
            }
            if (i >= n || trimmed.charAt(i) == '}') {
                break;
            }
            if (trimmed.charAt(i) != '"') {
                break;
            }
            int[] nextIdx = new int[1];
            String key = readJsonString(trimmed, i, nextIdx);
            i = nextIdx[0];

            while (i < n && (Character.isWhitespace(trimmed.charAt(i)) || trimmed.charAt(i) == ':')) {
                i++;
            }
            if (i >= n) {
                break;
            }
            if (trimmed.charAt(i) == '"') {
                String value = readJsonString(trimmed, i, nextIdx);
                i = nextIdx[0];
                result.put(key, value);
            } else {
                int start = i;
                while (i < n && trimmed.charAt(i) != ',' && trimmed.charAt(i) != '}') {
                    i++;
                }
                result.put(key, trimmed.substring(start, i).trim());
            }
        }
        return result;
    }

    private static String readJsonString(String s, int quoteStart, int[] nextIndex) {
        StringBuilder sb = new StringBuilder();
        int i = quoteStart + 1;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(i + 1);
                switch (next) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    default: sb.append(next); break;
                }
                i += 2;
            } else if (c == '"') {
                nextIndex[0] = i + 1;
                return sb.toString();
            } else {
                sb.append(c);
                i++;
            }
        }
        nextIndex[0] = i;
        return sb.toString();
    }
}
