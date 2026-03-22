package com.cognizant.app;

import com.cognizant.common.db.DBConnection;

/**
 * Main — Application Entry Point
 *
 * RESPONSIBILITIES:
 *   1. Bootstrap AppContext (creates all services, registers EventBus)
 *   2. Start MainMenu (the CLI loop)
 *   3. Register shutdown hook to close DB connection cleanly
 *
 * HOW TO RUN:
 *   Option 1: IntelliJ — right-click Main.java → Run
 *   Option 2: Maven build → java -jar target/online-shopping-platform.jar
 *   Option 3: mvn compile exec:java -Dexec.mainClass="com.cognizant.app.Main"
 *
 * V2 MIGRATION:
 *   Replace the contents of this method with:
 *     @SpringBootApplication
 *     public class Main {
 *         public static void main(String[] args) {
 *             SpringApplication.run(Main.class, args);
 *         }
 *     }
 *   Delete AppContext.java (Spring takes over wiring).
 *   Delete all *Menu.java files (Controllers replace them).
 *   Everything else stays identical.
 */
public class Main {

    public static void main(String[] args) {

        // ── Step 1: Register shutdown hook ────────────────────────────
        // Ensures DB connection is closed cleanly on Ctrl+C or System.exit()
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n[Main] Shutting down — closing database connection...");
            DBConnection.getInstance().closeConnection();
            System.out.println("[Main] Shutdown complete.");
        }));

        try {
            // ── Step 2: Bootstrap the application ────────────────────
            // AppContext creates all repos, services, menus, and registers
            // EventBus listeners — in the correct dependency order.
            System.out.println("[Main] Initializing application...");
            AppContext ctx = new AppContext();

            // ── Step 3: Start the CLI loop ────────────────────────────
            MainMenu mainMenu = new MainMenu(ctx);
            mainMenu.run();

        } catch (Exception e) {
            System.err.println("\n[Main] FATAL ERROR: " + e.getMessage());
            System.err.println("[Main] Check db.properties and ensure MySQL is running.");
            System.err.println("[Main] Details: " + e.getClass().getName());
            if (e.getCause() != null) {
                System.err.println("[Main] Cause: " + e.getCause().getMessage());
            }
            System.exit(1);
        }
    }
}
