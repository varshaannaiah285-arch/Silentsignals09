package com.silentsignals.web;

import com.silentsignals.model.CommunicationCard;
import com.silentsignals.model.Message;
import com.silentsignals.model.User;
import com.silentsignals.model.UserPreferences;
import com.silentsignals.service.AuthService;
import com.silentsignals.service.MessageService;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executors;

/**
 * Lightweight built-in Java HTTP server serving public landing/auth pages,
 * protected user communication dashboard, and authenticated REST APIs.
 */
public class SilentSignalsServer {

    private final String host;
    private final int port;
    private final Path webRoot;
    private final AuthService authService;
    private final MessageService messageService;
    private HttpServer server;

    public SilentSignalsServer(int port, Path webRoot, AuthService authService, MessageService messageService) {
        this("0.0.0.0", port, webRoot, authService, messageService);
    }

    public SilentSignalsServer(String host, int port, Path webRoot, AuthService authService, MessageService messageService) {
        this.host = (host == null || host.trim().isEmpty()) ? "0.0.0.0" : host.trim();
        this.port = port;
        this.webRoot = webRoot;
        this.authService = authService;
        this.messageService = messageService;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(host, port), 0);

        // Health Check
        server.createContext("/health", exchange -> {
            if (handlePreflight(exchange)) return;
            sendJson(exchange, 200, "{\"status\":\"ok\"}");
        });

        // Public & Auth Endpoints
        server.createContext("/api/auth/register", this::handleRegister);
        server.createContext("/api/auth/login", this::handleLogin);
        server.createContext("/api/auth/logout", this::handleLogout);
        server.createContext("/api/auth/me", this::handleMe);
        server.createContext("/api/auth/change-password", this::handleChangePassword);

        // Protected User-Scoped Endpoints
        server.createContext("/api/board", this::handleGetBoard);
        server.createContext("/api/message/add", this::handleAddCard);
        server.createContext("/api/message/remove", this::handleRemoveCard);
        server.createContext("/api/message/backspace", this::handleBackspace);
        server.createContext("/api/message/clear", this::handleClearMessage);
        server.createContext("/api/message/save", this::handleSaveMessage);
        server.createContext("/api/message/load", this::handleLoadSavedMessage);
        server.createContext("/api/message/delete-saved", this::handleDeleteSavedMessage);
        server.createContext("/api/cards/custom", this::handleCreateCustomCard);
        server.createContext("/api/cards/delete", this::handleDeleteCustomCard);
        server.createContext("/api/cards/filter", this::handleFilterCards);
        server.createContext("/api/message/typed", this::handleTypedPhrase);
        server.createContext("/api/preferences", this::handleUpdatePreferences);

        // Pages & Static Assets
        server.createContext("/", this::handlePagesAndAssets);

        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    // --- Authentication Handlers ---

    private void handleRegister(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        Map<String, String> body = readJsonBody(exchange);
        try {
            AuthService.AuthResult result = authService.register(
                    body.get("fullName"),
                    body.get("email"),
                    body.get("password")
            );
            setSessionCookie(exchange, result.getSessionToken(), 7 * 24 * 3600);
            UserPreferences prefs = messageService.getPreferences(result.getUser());
            String payload = "{\"user\":" + JsonUtil.userToJson(result.getUser())
                    + ",\"preferences\":" + JsonUtil.preferencesToJson(prefs) + "}";
            sendJson(exchange, 201, payload);
        } catch (IllegalArgumentException ex) {
            sendJson(exchange, 400, JsonUtil.errorJson(ex.getMessage()));
        } catch (IllegalStateException ex) {
            sendJson(exchange, 409, JsonUtil.errorJson(ex.getMessage()));
        } catch (SQLException ex) {
            sendJson(exchange, 500, JsonUtil.errorJson("Database error during registration."));
        }
    }

    private void handleLogin(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        Map<String, String> body = readJsonBody(exchange);
        try {
            AuthService.AuthResult result = authService.login(
                    body.get("email"),
                    body.get("password")
            );
            setSessionCookie(exchange, result.getSessionToken(), 7 * 24 * 3600);
            UserPreferences prefs = messageService.getPreferences(result.getUser());
            String payload = "{\"user\":" + JsonUtil.userToJson(result.getUser())
                    + ",\"preferences\":" + JsonUtil.preferencesToJson(prefs) + "}";
            sendJson(exchange, 200, payload);
        } catch (IllegalArgumentException ex) {
            sendJson(exchange, 400, JsonUtil.errorJson(ex.getMessage()));
        } catch (SecurityException ex) {
            sendJson(exchange, 401, JsonUtil.errorJson(ex.getMessage()));
        } catch (SQLException ex) {
            sendJson(exchange, 500, JsonUtil.errorJson("Database error during login."));
        }
    }

    private void handleLogout(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        String token = extractSessionToken(exchange);
        try {
            authService.logout(token);
        } catch (SQLException ignored) {
        }
        setSessionCookie(exchange, "", 0);
        sendJson(exchange, 200, "{\"loggedOut\":true}");
    }

    private void handleMe(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        Optional<User> user = authenticateRequest(exchange);
        if (user.isEmpty()) {
            sendJson(exchange, 401, "{\"authenticated\":false}");
            return;
        }
        UserPreferences prefs = messageService.getPreferences(user.get());
        String payload = "{\"authenticated\":true,\"user\":" + JsonUtil.userToJson(user.get())
                + ",\"preferences\":" + JsonUtil.preferencesToJson(prefs) + "}";
        sendJson(exchange, 200, payload);
    }

    private void handleChangePassword(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        User user = requireUser(exchange);
        if (user == null) return;

        Map<String, String> body = readJsonBody(exchange);
        try {
            authService.changePassword(user.getId(), body.get("currentPassword"), body.get("newPassword"));
            sendJson(exchange, 200, "{\"updated\":true}");
        } catch (IllegalArgumentException ex) {
            sendJson(exchange, 400, JsonUtil.errorJson(ex.getMessage()));
        } catch (SecurityException ex) {
            sendJson(exchange, 401, JsonUtil.errorJson(ex.getMessage()));
        } catch (SQLException ex) {
            sendJson(exchange, 500, JsonUtil.errorJson("Could not update password."));
        }
    }

    // --- Protected Board & User-Scoped Endpoints ---

    private void handleGetBoard(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        User user = requireUser(exchange);
        if (user == null) return;
        sendBoardState(exchange, 200, user);
    }

    private void handleAddCard(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        User user = requireUser(exchange);
        if (user == null) return;

        Map<String, String> body = readJsonBody(exchange);
        String cardId = body.get("cardId");
        if (!messageService.addCardToMessage(user.getId(), cardId)) {
            sendJson(exchange, 404, JsonUtil.errorJson("Card not found: " + cardId));
            return;
        }
        sendBoardState(exchange, 200, user);
    }

    private void handleRemoveCard(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        User user = requireUser(exchange);
        if (user == null) return;

        Map<String, String> body = readJsonBody(exchange);
        try {
            int index = Integer.parseInt(body.getOrDefault("index", "-1"));
            if (!messageService.removeCardFromMessage(user.getId(), index)) {
                sendJson(exchange, 400, JsonUtil.errorJson("Invalid card index"));
                return;
            }
            sendBoardState(exchange, 200, user);
        } catch (NumberFormatException ex) {
            sendJson(exchange, 400, JsonUtil.errorJson("Index must be a number"));
        }
    }

    private void handleBackspace(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        User user = requireUser(exchange);
        if (user == null) return;

        messageService.removeLastCardFromMessage(user.getId());
        sendBoardState(exchange, 200, user);
    }

    private void handleClearMessage(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        User user = requireUser(exchange);
        if (user == null) return;

        messageService.clearCurrentMessage(user.getId());
        sendBoardState(exchange, 200, user);
    }

    private void handleSaveMessage(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        User user = requireUser(exchange);
        if (user == null) return;

        Map<String, String> body = readJsonBody(exchange);
        try {
            Message saved = messageService.saveCurrentMessage(user.getId(), body.get("title"));
            String payload = "{\"savedMessage\":" + JsonUtil.messageToJson(saved)
                    + ",\"board\":" + currentBoardJson(user) + "}";
            sendJson(exchange, 201, payload);
        } catch (IllegalStateException ex) {
            sendJson(exchange, 400, JsonUtil.errorJson(ex.getMessage()));
        }
    }

    private void handleLoadSavedMessage(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        User user = requireUser(exchange);
        if (user == null) return;

        Map<String, String> body = readJsonBody(exchange);
        String messageId = body.get("messageId");
        if (!messageService.loadSavedMessage(user.getId(), messageId)) {
            sendJson(exchange, 404, JsonUtil.errorJson("Saved message not found"));
            return;
        }
        sendBoardState(exchange, 200, user);
    }

    private void handleDeleteSavedMessage(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        User user = requireUser(exchange);
        if (user == null) return;

        Map<String, String> body = readJsonBody(exchange);
        String messageId = body.get("messageId");
        if (!messageService.deleteSavedMessage(user.getId(), messageId)) {
            sendJson(exchange, 404, JsonUtil.errorJson("Saved message not found"));
            return;
        }
        sendBoardState(exchange, 200, user);
    }

    private void handleCreateCustomCard(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        User user = requireUser(exchange);
        if (user == null) return;

        Map<String, String> body = readJsonBody(exchange);
        try {
            CommunicationCard card = messageService.createCustomCard(
                    user.getId(),
                    body.get("categoryId"),
                    body.get("label"),
                    body.get("iconKey")
            );
            String payload = "{\"createdCard\":" + JsonUtil.cardToJson(card)
                    + ",\"board\":" + currentBoardJson(user) + "}";
            sendJson(exchange, 201, payload);
        } catch (IllegalArgumentException ex) {
            sendJson(exchange, 400, JsonUtil.errorJson(ex.getMessage()));
        }
    }

    private void handleDeleteCustomCard(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        User user = requireUser(exchange);
        if (user == null) return;

        Map<String, String> body = readJsonBody(exchange);
        String cardId = body.get("cardId");
        if (!messageService.deleteCustomCard(user.getId(), cardId)) {
            sendJson(exchange, 404, JsonUtil.errorJson("Custom card not found"));
            return;
        }
        sendBoardState(exchange, 200, user);
    }

    private void handleFilterCards(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        User user = requireUser(exchange);
        if (user == null) return;

        String query = exchange.getRequestURI().getRawQuery();
        String category = extractQueryParam(query, "category");
        String context = extractQueryParam(query, "context");
        String search = extractQueryParam(query, "q");

        java.util.List<CommunicationCard> filtered = messageService.filterCards(user.getId(), category, context, search);
        StringBuilder sb = new StringBuilder("{\"cards\":[");
        for (int i = 0; i < filtered.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(JsonUtil.cardToJson(filtered.get(i)));
        }
        sb.append("]}");
        sendJson(exchange, 200, sb.toString());
    }

    private String extractQueryParam(String rawQuery, String key) {
        if (rawQuery == null || rawQuery.isEmpty()) return "";
        for (String pair : rawQuery.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0 && key.equals(pair.substring(0, eq))) {
                return java.net.URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
            }
        }
        return "";
    }

    private void handleTypedPhrase(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        User user = requireUser(exchange);
        if (user == null) return;

        Map<String, String> body = readJsonBody(exchange);
        try {
            messageService.addTypedPhraseToMessage(user.getId(), body.get("text"));
            sendBoardState(exchange, 200, user);
        } catch (IllegalArgumentException ex) {
            sendJson(exchange, 400, JsonUtil.errorJson(ex.getMessage()));
        }
    }

    private void handleUpdatePreferences(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        User user = requireUser(exchange);
        if (user == null) return;

        Map<String, String> body = readJsonBody(exchange);
        UserPreferences current = messageService.getPreferences(user);
        if (body.containsKey("profileName")) {
            current.setProfileName(body.get("profileName"));
        }
        if (body.containsKey("speechRate")) {
            try {
                current.setSpeechRate(Double.parseDouble(body.get("speechRate")));
            } catch (NumberFormatException ignored) {
            }
        }
        if (body.containsKey("largeCards")) {
            current.setLargeCards(Boolean.parseBoolean(body.get("largeCards")));
        }
        if (body.containsKey("highContrast")) {
            current.setHighContrast(Boolean.parseBoolean(body.get("highContrast")));
        }
        if (body.containsKey("autoSpeakCard")) {
            current.setAutoSpeakCard(Boolean.parseBoolean(body.get("autoSpeakCard")));
        }
        if (body.containsKey("showIntro")) {
            current.setShowIntro(Boolean.parseBoolean(body.get("showIntro")));
        }
        messageService.updatePreferences(current);
        sendBoardState(exchange, 200, user);
    }

    // --- Page Routing & Static Assets ---

    private void handlePagesAndAssets(HttpExchange exchange) throws IOException {
        String rawPath = exchange.getRequestURI().getPath();
        if ("/favicon.ico".equals(rawPath)) {
            addCorsHeaders(exchange);
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        // Clean routes & protected page redirects
        if ("/".equals(rawPath)) {
            serveFile(exchange, "index.html");
            return;
        }
        if ("/login".equals(rawPath) || "/login.html".equals(rawPath)) {
            if (authenticateRequest(exchange).isPresent()) {
                redirect(exchange, "/app");
                return;
            }
            serveFile(exchange, "login.html");
            return;
        }
        if ("/register".equals(rawPath) || "/signup".equals(rawPath) || "/register.html".equals(rawPath)) {
            if (authenticateRequest(exchange).isPresent()) {
                redirect(exchange, "/app");
                return;
            }
            serveFile(exchange, "register.html");
            return;
        }
        if ("/app".equals(rawPath) || "/dashboard".equals(rawPath) || "/app.html".equals(rawPath)) {
            if (authenticateRequest(exchange).isEmpty()) {
                redirect(exchange, "/login");
                return;
            }
            serveFile(exchange, "app.html");
            return;
        }

        String relativePath = rawPath.substring(1);
        serveFile(exchange, relativePath);
    }

    private void serveFile(HttpExchange exchange, String relativePath) throws IOException {
        Path resolved = webRoot.resolve(relativePath).normalize();
        if (!resolved.startsWith(webRoot) || !Files.exists(resolved) || Files.isDirectory(resolved)) {
            sendText(exchange, 404, "text/plain; charset=UTF-8", "404 Not Found");
            return;
        }

        byte[] content = Files.readAllBytes(resolved);
        Headers headers = exchange.getResponseHeaders();
        addCorsHeaders(exchange);
        headers.set("Content-Type", getContentType(relativePath));
        headers.set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(200, content.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(content);
        }
    }

    private void redirect(HttpExchange exchange, String location) throws IOException {
        Headers headers = exchange.getResponseHeaders();
        headers.set("Location", location);
        headers.set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(302, -1);
    }

    // --- Helpers ---

    private Optional<User> authenticateRequest(HttpExchange exchange) {
        String token = extractSessionToken(exchange);
        if (token == null) {
            return Optional.empty();
        }
        try {
            return authService.authenticateToken(token);
        } catch (SQLException ex) {
            return Optional.empty();
        }
    }

    private User requireUser(HttpExchange exchange) throws IOException {
        Optional<User> user = authenticateRequest(exchange);
        if (user.isEmpty()) {
            sendJson(exchange, 401, JsonUtil.errorJson("Please log in to continue."));
            return null;
        }
        return user.get();
    }

    private String extractSessionToken(HttpExchange exchange) {
        String cookieHeader = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookieHeader == null || cookieHeader.isEmpty()) {
            return null;
        }
        String[] parts = cookieHeader.split(";");
        for (String part : parts) {
            String trimmed = part.trim();
            int eq = trimmed.indexOf('=');
            if (eq > 0) {
                String name = trimmed.substring(0, eq).trim();
                String val = trimmed.substring(eq + 1).trim();
                if (AuthService.SESSION_COOKIE_NAME.equals(name) && !val.isEmpty()) {
                    return val;
                }
            }
        }
        return null;
    }

    private void setSessionCookie(HttpExchange exchange, String token, int maxAgeSeconds) {
        String forwardedProto = exchange.getRequestHeaders().getFirst("X-Forwarded-Proto");
        boolean isHttps = "https".equalsIgnoreCase(forwardedProto);
        String cookie = AuthService.SESSION_COOKIE_NAME + "=" + token
                + "; Path=/; HttpOnly; SameSite=Lax; Max-Age=" + maxAgeSeconds
                + (isHttps ? "; Secure" : "");
        exchange.getResponseHeaders().add("Set-Cookie", cookie);
    }

    private boolean handlePreflight(HttpExchange exchange) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            addCorsHeaders(exchange);
            exchange.sendResponseHeaders(204, -1);
            return true;
        }
        return false;
    }

    private void addCorsHeaders(HttpExchange exchange) {
        Headers headers = exchange.getResponseHeaders();
        String origin = exchange.getRequestHeaders().getFirst("Origin");
        if (origin != null && !origin.isEmpty()) {
            headers.set("Access-Control-Allow-Origin", origin);
            headers.set("Access-Control-Allow-Credentials", "true");
            headers.set("Vary", "Origin");
        } else {
            headers.set("Access-Control-Allow-Origin", "*");
        }
        headers.set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        headers.set("Access-Control-Allow-Headers", "Content-Type");
    }

    private String getContentType(String fileName) {
        if (fileName.endsWith(".html")) return "text/html; charset=UTF-8";
        if (fileName.endsWith(".css")) return "text/css; charset=UTF-8";
        if (fileName.endsWith(".js")) return "application/javascript; charset=UTF-8";
        if (fileName.endsWith(".svg")) return "image/svg+xml";
        if (fileName.endsWith(".png")) return "image/png";
        return "application/octet-stream";
    }

    private Map<String, String> readJsonBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            return JsonUtil.parseFlatJson(body);
        }
    }

    private String currentBoardJson(User user) {
        long userId = user.getId();
        return JsonUtil.boardToJson(
                user,
                messageService.getPreferences(user),
                messageService.getCategoriesForUser(userId),
                messageService.getAllCards(userId),
                messageService.getCurrentMessage(userId),
                messageService.getSavedMessages(userId)
        );
    }

    private void sendBoardState(HttpExchange exchange, int status, User user) throws IOException {
        sendJson(exchange, status, currentBoardJson(user));
    }

    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        sendText(exchange, status, "application/json; charset=UTF-8", json);
    }

    private void sendText(HttpExchange exchange, int status, String contentType, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        Headers headers = exchange.getResponseHeaders();
        addCorsHeaders(exchange);
        headers.set("Content-Type", contentType);
        headers.set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
