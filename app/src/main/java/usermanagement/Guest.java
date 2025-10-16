package usermanagement;

import java.util.UUID;

public class Guest {
    private final String guestId = "G-" + UUID.randomUUID();

    public String getGuestId() {
        return guestId;
    }

    public String displayLabel() {
        return "Guest";
    }
    public static void showPage() {
        System.out.println("\n[Guest Mode]");
        System.out.println("You are logged in as a guest user.");
        System.out.println("Guest users can only browse the scroll list.");
    }
}
