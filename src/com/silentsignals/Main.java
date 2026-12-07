package com.silentsignals;

import com.silentsignals.db.DatabaseManager;
import com.silentsignals.db.UserRepository;
import com.silentsignals.service.AuthService;
import com.silentsignals.service.MessageService;
import com.silentsignals.web.SilentSignalsServer;

import java.net.BindException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Entry point for the Silent Signals Non-Verbal Communication Assistant.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        int port = resolvePort(args);
        String host = "0.0.0.0";

        Path webRoot = Paths.get("web").toAbsolutePath().normalize();
        if (!Files.exists(webRoot)) {
            throw new IllegalStateException("Web directory not found at: " + webRoot);
        }

        DatabaseManager databaseManager = new DatabaseManager();
        UserRepository userRepository = new UserRepository(databaseManager);
        AuthService authService = new AuthService(userRepository);
        MessageService messageService = new MessageService(userRepository);

        SilentSignalsServer server = new SilentSignalsServer(host, port, webRoot, authService, messageService);
        try {
            server.start();
        } catch (BindException ex) {
            System.err.println("Port " + port + " is already in use. Stop the existing server or run with another port.");
            System.exit(1);
            return;
        }

        System.out.println("====================================================");
        System.out.println("  Silent Signals - Non-Verbal Communication Assistant");
        System.out.println("  Listening on: http://" + host + ":" + port + "/");
        System.out.println("  Landing Page: /");
        System.out.println("  Login Page:   /login");
        System.out.println("  Dashboard:    /app");
        System.out.println("  H2 Database:  ./data/silentsignals");
        System.out.println("  Press Ctrl+C to stop the server.");
        System.out.println("====================================================");
    }

    private static int resolvePort(String[] args) {
        if (args.length > 0 && args[0] != null && !args[0].trim().isEmpty()) {
            try {
                return Integer.parseInt(args[0].trim());
            } catch (NumberFormatException ex) {
                System.err.println("Invalid port argument '" + args[0] + "'. Checking PORT env var.");
            }
        }
        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.trim().isEmpty()) {
            try {
                return Integer.parseInt(envPort.trim());
            } catch (NumberFormatException ex) {
                System.err.println("Invalid PORT environment variable '" + envPort + "'. Using default port 8080.");
            }
        }
        return 8080;
    }
}
