package usermanagement;

import java.util.UUID;
import java.util.Scanner; 
import loghistory.ActivityLogger;

public final class Guest {
    private final String guestId = "G-" + UUID.randomUUID(); 
    public String getGuestId() {
        return guestId; 
    }
    public String displayLabel() {
        return "Guest"; 
    }

    public void startSession(Scanner scanner) {
        ActivityLogger.task(this.guestId, "started guest session");
        boolean loop = true;
        while (loop) {
            System.out.println("\n------------------------------------");
            System.out.println("[Guest Mode]");
            System.out.println("You are logged in as a guest user. (ID: " + this.guestId + ")");
            System.out.println("Guest users can only browse the scroll list.");
            
            System.out.println("\n1. View all scrolls");
            System.out.println("0. Logout (Exit Guest Mode)");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    System.out.println("Viewing scrolls...");
                    Menu.handleViewScrolls(null, true);
                    ActivityLogger.task(this.guestId, "viewed scrolls");
                    break;
                case "0":
                    ActivityLogger.task(this.guestId, "exited guest mode");
                    loop = false; 
                    System.out.println("Exiting guest mode.");
                    break;
                default:
                    System.out.println("[Guest Mode] You cannot perform this action.");
            }
        }
    }

    public static void showSpectatorPage(String viewerName) {
        System.out.println("\n[Guest Mode]");
        String name = (viewerName != null && !viewerName.isEmpty()) ? viewerName : "Admin";
        System.out.println("Viewing as GUEST (Spectator) — " + name);
        System.out.println("Guest users can only browse the scroll list.");
    }
}