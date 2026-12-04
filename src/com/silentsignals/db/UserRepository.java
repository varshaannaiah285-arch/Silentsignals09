package com.silentsignals.db;

import com.silentsignals.model.AcademicCard;
import com.silentsignals.model.CommunicationCard;
import com.silentsignals.model.DailyLifeCard;
import com.silentsignals.model.EmotionCard;
import com.silentsignals.model.GreetingCard;
import com.silentsignals.model.HealthCard;
import com.silentsignals.model.Message;
import com.silentsignals.model.NeedCard;
import com.silentsignals.model.RequestCard;
import com.silentsignals.model.SocialCard;
import com.silentsignals.model.User;
import com.silentsignals.model.UserPreferences;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC repository handling all relational persistence in H2, strictly scoped by user_id
 * so users can never access another user's private cards, saved messages, or preferences.
 */
public class UserRepository {

    private final DatabaseManager db;

    public UserRepository(DatabaseManager db) {
        this.db = db;
    }

    public User createUser(String fullName, String email, String passwordHash) throws SQLException {
        String sql = "INSERT INTO users (full_name, email, password_hash) VALUES (?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, fullName);
            ps.setString(2, email.toLowerCase());
            ps.setString(3, passwordHash);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long userId = rs.getLong(1);
                    User user = new User(userId, fullName, email, passwordHash);
                    savePreferences(UserPreferences.defaultsFor(userId, fullName));
                    return user;
                }
            }
        }
        throw new SQLException("Unable to create user record.");
    }

    public Optional<User> findUserByEmail(String email) throws SQLException {
        String sql = "SELECT id, full_name, email, password_hash FROM users WHERE email = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapUser(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<User> findUserById(long userId) throws SQLException {
        String sql = "SELECT id, full_name, email, password_hash FROM users WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapUser(rs));
                }
            }
        }
        return Optional.empty();
    }

    public void updatePasswordHash(long userId, String newHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newHash);
            ps.setLong(2, userId);
            ps.executeUpdate();
        }
    }

    // --- Sessions ---

    public void createSession(String tokenHash, long userId, Instant expiresAt) throws SQLException {
        String sql = "INSERT INTO user_sessions (token_hash, user_id, expires_at) VALUES (?, ?, ?)";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tokenHash);
            ps.setLong(2, userId);
            ps.setTimestamp(3, Timestamp.from(expiresAt));
            ps.executeUpdate();
        }
    }

    public Optional<User> findUserBySessionTokenHash(String tokenHash) throws SQLException {
        String sql = "SELECT u.id, u.full_name, u.email, u.password_hash, s.expires_at "
                + "FROM user_sessions s JOIN users u ON s.user_id = u.id "
                + "WHERE s.token_hash = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tokenHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Timestamp expiresAt = rs.getTimestamp("expires_at");
                    if (expiresAt != null && expiresAt.toInstant().isBefore(Instant.now())) {
                        deleteSession(tokenHash);
                        return Optional.empty();
                    }
                    return Optional.of(mapUser(rs));
                }
            }
        }
        return Optional.empty();
    }

    public void deleteSession(String tokenHash) throws SQLException {
        String sql = "DELETE FROM user_sessions WHERE token_hash = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tokenHash);
            ps.executeUpdate();
        }
    }

    // --- Preferences ---

    public UserPreferences getPreferences(long userId, String fallbackName) throws SQLException {
        String sql = "SELECT user_id, profile_name, speech_rate, large_cards, high_contrast, auto_speak_card, show_intro "
                + "FROM user_preferences WHERE user_id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new UserPreferences(
                            rs.getLong("user_id"),
                            rs.getString("profile_name"),
                            rs.getDouble("speech_rate"),
                            rs.getBoolean("large_cards"),
                            rs.getBoolean("high_contrast"),
                            rs.getBoolean("auto_speak_card"),
                            rs.getBoolean("show_intro")
                    );
                }
            }
        }
        UserPreferences defaults = UserPreferences.defaultsFor(userId, fallbackName);
        savePreferences(defaults);
        return defaults;
    }

    public void savePreferences(UserPreferences prefs) throws SQLException {
        String sql = "MERGE INTO user_preferences (user_id, profile_name, speech_rate, large_cards, high_contrast, auto_speak_card, show_intro) "
                + "KEY (user_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, prefs.getUserId());
            ps.setString(2, prefs.getProfileName());
            ps.setDouble(3, prefs.getSpeechRate());
            ps.setBoolean(4, prefs.isLargeCards());
            ps.setBoolean(5, prefs.isHighContrast());
            ps.setBoolean(6, prefs.isAutoSpeakCard());
            ps.setBoolean(7, prefs.isShowIntro());
            ps.executeUpdate();
        }
    }

    // --- Custom Cards (User-scoped) ---

    public void insertCustomCard(long userId, CommunicationCard card) throws SQLException {
        String sql = "INSERT INTO custom_cards (id, user_id, category_id, label, icon_key) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, card.getId());
            ps.setLong(2, userId);
            ps.setString(3, card.getCategoryId());
            ps.setString(4, card.getLabel());
            ps.setString(5, card.getIconKey());
            ps.executeUpdate();
        }
    }

    public List<CommunicationCard> findCustomCardsByUser(long userId) throws SQLException {
        String sql = "SELECT id, category_id, label, icon_key FROM custom_cards WHERE user_id = ? ORDER BY created_at ASC";
        List<CommunicationCard> cards = new ArrayList<>();
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cards.add(instantiateCard(
                            rs.getString("id"),
                            rs.getString("category_id"),
                            rs.getString("label"),
                            rs.getString("icon_key"),
                            true
                    ));
                }
            }
        }
        return cards;
    }

    public boolean deleteCustomCard(long userId, String cardId) throws SQLException {
        String sql = "DELETE FROM custom_cards WHERE id = ? AND user_id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cardId);
            ps.setLong(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    // --- Saved Messages (User-scoped) ---

    public void insertSavedMessage(long userId, Message message) throws SQLException {
        String msgSql = "INSERT INTO saved_messages (id, user_id, title, created_at_label) VALUES (?, ?, ?, ?)";
        String itemSql = "INSERT INTO saved_message_items (saved_message_id, position_order, card_id, category_id, label, icon_key, custom_flag) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psMsg = conn.prepareStatement(msgSql);
                 PreparedStatement psItem = conn.prepareStatement(itemSql)) {
                psMsg.setString(1, message.getId());
                psMsg.setLong(2, userId);
                psMsg.setString(3, message.getTitle());
                psMsg.setString(4, message.getCreatedAt());
                psMsg.executeUpdate();

                List<CommunicationCard> cards = message.getSelectedCards();
                for (int i = 0; i < cards.size(); i++) {
                    CommunicationCard c = cards.get(i);
                    psItem.setString(1, message.getId());
                    psItem.setInt(2, i);
                    psItem.setString(3, c.getId());
                    psItem.setString(4, c.getCategoryId());
                    psItem.setString(5, c.getLabel());
                    psItem.setString(6, c.getIconKey());
                    psItem.setBoolean(7, c.isCustom());
                    psItem.addBatch();
                }
                psItem.executeBatch();
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Message> findSavedMessagesByUser(long userId) throws SQLException {
        String msgSql = "SELECT id, title, created_at_label FROM saved_messages WHERE user_id = ? ORDER BY created_at DESC";
        String itemSql = "SELECT card_id, category_id, label, icon_key, custom_flag FROM saved_message_items "
                + "WHERE saved_message_id = ? ORDER BY position_order ASC";

        List<Message> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement psMsg = conn.prepareStatement(msgSql);
             PreparedStatement psItem = conn.prepareStatement(itemSql)) {
            psMsg.setLong(1, userId);
            try (ResultSet rsMsg = psMsg.executeQuery()) {
                while (rsMsg.next()) {
                    String msgId = rsMsg.getString("id");
                    String title = rsMsg.getString("title");
                    String createdAt = rsMsg.getString("created_at_label");

                    List<CommunicationCard> cards = new ArrayList<>();
                    psItem.setString(1, msgId);
                    try (ResultSet rsItem = psItem.executeQuery()) {
                        while (rsItem.next()) {
                            cards.add(instantiateCard(
                                    rsItem.getString("card_id"),
                                    rsItem.getString("category_id"),
                                    rsItem.getString("label"),
                                    rsItem.getString("icon_key"),
                                    rsItem.getBoolean("custom_flag")
                            ));
                        }
                    }
                    list.add(new Message(msgId, title, createdAt, cards));
                }
            }
        }
        return list;
    }

    public boolean deleteSavedMessage(long userId, String messageId) throws SQLException {
        String sql = "DELETE FROM saved_messages WHERE id = ? AND user_id = ?";
        try (Connection conn = db.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, messageId);
            ps.setLong(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public static CommunicationCard instantiateCard(
            String id, String categoryId, String label, String iconKey, boolean custom) {
        String normalized = (categoryId == null) ? "requests" : categoryId.trim().toLowerCase();
        switch (normalized) {
            case "emotions":
                return new EmotionCard(id, label, iconKey, custom ? "Custom" : "Expressive", custom);
            case "needs":
                return new NeedCard(id, label, iconKey, custom ? "Custom" : "Normal", custom);
            case "everyday":
            case "greetings":
                return new GreetingCard(id, label, iconKey, custom ? "Custom" : "Everyday", custom);
            case "social":
                return new SocialCard(id, label, iconKey, custom);
            case "health":
                return new HealthCard(id, label, iconKey, custom);
            case "college":
                return new AcademicCard(id, label, iconKey, custom);
            case "daily":
                return new DailyLifeCard(id, label, iconKey, custom);
            case "requests":
            default:
                boolean polite = !(id != null && id.startsWith("typed-"));
                return new RequestCard(id, label, iconKey, polite, custom);
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getLong("id"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("password_hash")
        );
    }
}
