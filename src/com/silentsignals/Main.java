package com.silentsignals;

import com.silentsignals.service.MessageService;
import com.silentsignals.web.SilentSignalsServer;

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
            port = Integer.parseInt(args[0]);
        }

        Path webRoot = Paths.get("web").toAbsolutePath().normalize();
        if (!Files.exists(webRoot)) {
            throw new IllegalStateException("Web directory not found at: " + webRoot);
        }

        MessageService messageService = new MessageService();
        SilentSignalsServer server = new SilentSignalsServer(port, webRoot, messageService);
        server.start();

        System.out.println("====================================================");
        System.out.println("  Silent Signals - Non-Verbal Communication Assistant");
        System.out.println("  Server running at: http://localhost:" + port);
        System.out.println("  Press Ctrl+C to stop the server.");
        System.out.println("====================================================");
    }
}
