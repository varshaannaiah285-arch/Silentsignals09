package com.silentsignals.web;

import com.silentsignals.model.CommunicationCard;
import com.silentsignals.model.Message;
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
import java.util.Map;

/**
 * Lightweight built-in Java HTTP server serving the Silent Signals web UI
 * and REST JSON API endpoints without external frameworks.
 */
public class SilentSignalsServer {

    private final int port;
    private final Path webRoot;
    private final MessageService messageService;
    private HttpServer server;

    public SilentSignalsServer(int port, Path webRoot, MessageService messageService) {
        this.port = port;
        this.webRoot = webRoot;
        this.messageService = messageService;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/api/board", this::handleGetBoard);
        server.createContext("/api/message/add", this::handleAddCard);
        server.createContext("/api/message/remove", this::handleRemoveCard);
        server.createContext("/api/message/backspace", this::handleBackspace);
        server.createContext("/api/message/clear", this::handleClearMessage);
        server.createContext("/api/message/save", this::handleSaveMessage);
        server.createContext("/api/message/load", this::handleLoadSavedMessage);
        server.createContext("/api/message/delete-saved", this::handleDeleteSavedMessage);
        server.createContext("/api/cards/custom", this::handleCreateCustomCard);
        server.createContext("/api/message/typed", this::handleTypedPhrase);
        server.createContext("/", this::handleStaticFiles);

        server.setExecutor(null);
        server.start();
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private void handleGetBoard(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        sendBoardState(exchange, 200);
    }

    private void handleAddCard(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        Map<String, String> body = readJsonBody(exchange);
        String cardId = body.get("cardId");
        if (!messageService.addCardToMessage(cardId)) {
            sendJson(exchange, 404, JsonUtil.errorJson("Card not found: " + cardId));
            return;
        }
        sendBoardState(exchange, 200);
    }

    private void handleRemoveCard(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        Map<String, String> body = readJsonBody(exchange);
        try {
            int index = Integer.parseInt(body.getOrDefault("index", "-1"));
            if (!messageService.removeCardFromMessage(index)) {
                sendJson(exchange, 400, JsonUtil.errorJson("Invalid card index"));
                return;
            }
            sendBoardState(exchange, 200);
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
        messageService.removeLastCardFromMessage();
        sendBoardState(exchange, 200);
    }

    private void handleClearMessage(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        messageService.clearCurrentMessage();
        sendBoardState(exchange, 200);
    }

    private void handleSaveMessage(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        Map<String, String> body = readJsonBody(exchange);
        try {
            Message saved = messageService.saveCurrentMessage(body.get("title"));
            String payload = "{\"savedMessage\":" + JsonUtil.messageToJson(saved)
                    + ",\"board\":" + currentBoardJson() + "}";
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
        Map<String, String> body = readJsonBody(exchange);
        String messageId = body.get("messageId");
        if (!messageService.loadSavedMessage(messageId)) {
            sendJson(exchange, 404, JsonUtil.errorJson("Saved message not found"));
            return;
        }
        sendBoardState(exchange, 200);
    }

    private void handleDeleteSavedMessage(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        Map<String, String> body = readJsonBody(exchange);
        String messageId = body.get("messageId");
        if (!messageService.deleteSavedMessage(messageId)) {
            sendJson(exchange, 404, JsonUtil.errorJson("Saved message not found"));
            return;
        }
        sendBoardState(exchange, 200);
    }

    private void handleCreateCustomCard(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        Map<String, String> body = readJsonBody(exchange);
        try {
            CommunicationCard card = messageService.createCustomCard(
                    body.get("categoryId"),
                    body.get("label"),
                    body.get("iconKey")
            );
            String payload = "{\"createdCard\":" + JsonUtil.cardToJson(card)
                    + ",\"board\":" + currentBoardJson() + "}";
            sendJson(exchange, 201, payload);
        } catch (IllegalArgumentException ex) {
            sendJson(exchange, 400, JsonUtil.errorJson(ex.getMessage()));
        }
    }

    private void handleTypedPhrase(HttpExchange exchange) throws IOException {
        if (handlePreflight(exchange)) return;
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, JsonUtil.errorJson("Method not allowed"));
            return;
        }
        Map<String, String> body = readJsonBody(exchange);
        try {
            messageService.addTypedPhraseToMessage(body.get("text"));
            sendBoardState(exchange, 200);
        } catch (IllegalArgumentException ex) {
            sendJson(exchange, 400, JsonUtil.errorJson(ex.getMessage()));
        }
    }

    private void handleStaticFiles(HttpExchange exchange) throws IOException {
        String rawPath = exchange.getRequestURI().getPath();
        if ("/favicon.ico".equals(rawPath)) {
            addCorsHeaders(exchange.getResponseHeaders());
            exchange.sendResponseHeaders(204, -1);
            return;
        }
        String relativePath = "/".equals(rawPath) ? "index.html" : rawPath.substring(1);

        Path resolved = webRoot.resolve(relativePath).normalize();
        if (!resolved.startsWith(webRoot) || !Files.exists(resolved) || Files.isDirectory(resolved)) {
            sendText(exchange, 404, "text/plain; charset=UTF-8", "404 Not Found");
            return;
        }

        byte[] content = Files.readAllBytes(resolved);
        Headers headers = exchange.getResponseHeaders();
        addCorsHeaders(headers);
        headers.set("Content-Type", getContentType(relativePath));
        headers.set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(200, content.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(content);
        }
    }

    private boolean handlePreflight(HttpExchange exchange) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            addCorsHeaders(exchange.getResponseHeaders());
            exchange.sendResponseHeaders(204, -1);
            return true;
        }
        return false;
    }

    private void addCorsHeaders(Headers headers) {
        headers.set("Access-Control-Allow-Origin", "*");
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

    private String currentBoardJson() {
        return JsonUtil.boardToJson(
                messageService.getAllCategories(),
                messageService.getAllCards(),
                messageService.getCurrentMessage(),
                messageService.getSavedMessages()
        );
    }

    private void sendBoardState(HttpExchange exchange, int status) throws IOException {
        sendJson(exchange, status, currentBoardJson());
    }

    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        sendText(exchange, status, "application/json; charset=UTF-8", json);
    }

    private void sendText(HttpExchange exchange, int status, String contentType, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        Headers headers = exchange.getResponseHeaders();
        addCorsHeaders(headers);
        headers.set("Content-Type", contentType);
        headers.set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
