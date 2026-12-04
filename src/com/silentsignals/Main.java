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
        int port = 8080;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ex) {
                System.err.println("Invalid port number '" + args[0] + "'. Using default port 8080.");
            }
        }

        Path webRoot = Paths.get("web").toAbsolutePath().normalize();
        if (!Files.exists(webRoot)) {
            throw new IllegalStateException("Web directory not found at: " + webRoot);
        }

        DatabaseManager databaseManager = new DatabaseManager();
        UserRepository userRepository = new UserRepository(databaseManager);
        AuthService authService = new AuthService(userRepository);
        MessageService messageService = new MessageService(userRepository);

        SilentSignalsServer server = new SilentSignalsServer(port, webRoot, authService, messageService);
        try {
            server.start();
        } catch (BindException ex) {
            System.err.println("Port " + port + " is already in use. Stop the existing server or run with another port.");
            System.exit(1);
            return;
        }

        System.out.println("====================================================");
        System.out.println("  Silent Signals - Non-Verbal Communication Assistant");
        System.out.println("  Landing Page: http://localhost:" + port + "/");
        System.out.println("  Login Page:   http://localhost:" + port + "/login");
        System.out.println("  Dashboard:    http://localhost:" + port + "/app");
        System.out.println("  H2 Database:  ./data/silentsignals");
        System.out.println("  Press Ctrl+C to stop the server.");
        System.out.println("====================================================");
    }
}
