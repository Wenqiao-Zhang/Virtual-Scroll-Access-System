package usermanagement;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import scrollmanagement.Scroll;
import scrollmanagement.ScrollManager;

public final class Admin {

    public static void showAdminPanel(SpectatorMode spectator, UserService userService, scrollmanagement.ScrollManager scrollManager, Scanner scanner) {
        if (spectator == null || !spectator.canSeeAdminPanel()) {
            System.out.println("[Denied] Only admin (normal view) can access admin panel.");
            return;
        }

        boolean running = true;
        while (running) {
            System.out.println("\n=== Admin Panel ===");
            System.out.println("1. View all users");
            System.out.println("2. Add new user");
            System.out.println("3. Delete user");
            System.out.println("4. Promote user to ADMIN");
            System.out.println("5. View stats");
            System.out.println("0. Back");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": viewAllUsers(userService); break;
                case "2": addUser(userService, scanner); break;
                case "3": deleteUser(userService, scanner); break;
                case "4": promoteUser(userService, scanner); break;
                case "5": viewStats(scrollManager); break;
                case "0": running = false; break;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void viewAllUsers(UserService userService) {
        List<User> users = userService.getAllUsers();
        System.out.println("\n--- All Registered Users ---");
        System.out.println("\n- NAME         | ROLE       | EMAIL                      | PHONE  ");
        for (User u : users) {
            System.out.printf("- %-12s | %-10s | %-25s | %-12s\n",
                    u.getUsername(), u.getRole(), u.getEmail(), u.getPhoneNumber());
        }
    }

    private static void addUser(UserService userService, Scanner scanner) {
        System.out.println("\n--- Add New User ---");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password (8 alphanumeric): ");
        String password = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Full name: ");
        String fullName = scanner.nextLine().trim();
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Security question: ");
        String secQ = scanner.nextLine().trim();
        System.out.print("Answer: ");
        String secA = scanner.nextLine().trim();
        
        System.out.print("Role (ADMIN/GENERAL): ");
        String roleStr = scanner.nextLine().trim().toUpperCase();
        User.Role role = "ADMIN".equals(roleStr) ? User.Role.ADMIN : User.Role.GENERAL;

        String res = userService.registerUser(username, password, email, fullName, secQ, secA, phone);
        if (!"SUCCESS".equals(res)) {
            System.out.println("[Fail] " + res);
            return;
        }

        if (role == User.Role.ADMIN) {
            userService.setUserRole(username, User.Role.ADMIN);
        }

        System.out.println("[SUCCESS] User created with role: " + role);
    }

    private static void deleteUser(UserService userService, Scanner scanner) {
        System.out.print("Enter username to delete: ");
        String username = scanner.nextLine().trim();
        boolean success = userService.deleteUser(username);
        System.out.println(success ? "[SUCCESS] User deleted." : "[Fail] User not found.");
    }

    private static void promoteUser(UserService userService, Scanner scanner) {
        System.out.print("Enter username to promote: ");
        String username = scanner.nextLine().trim();
        boolean success = userService.setUserRole(username, User.Role.ADMIN);
        System.out.println(success ? "[SUCCESS] Promoted to ADMIN." : "[Fail] User not found.");
    }

    private static void viewStats(ScrollManager scrollManager) {
        List<Scroll> allScrolls = scrollManager.getAllScrolls();
        int totalScrolls = allScrolls.size();
        int totalDownloads = 0;
        
        Map<String, Integer> uploadsByUser = new HashMap<>();
        Map<String, Integer> downloadsByUser = new HashMap<>(); 

        for (Scroll s : allScrolls) {
            totalDownloads += s.getDownloadCount();
            
            String uploader = s.getUploaderId();
            uploadsByUser.put(uploader, uploadsByUser.getOrDefault(uploader, 0) + 1);
            downloadsByUser.put(uploader, downloadsByUser.getOrDefault(uploader, 0) + s.getDownloadCount());
        }

        System.out.println("\n--- VSAS Statistics ---");
        System.out.println("Total Scrolls Registered: " + totalScrolls);
        System.out.println("Total Downloads (All Time): " + totalDownloads);

        System.out.println("\n--- Uploads by User ---");
        if (uploadsByUser.isEmpty()) {
            System.out.println("No uploads yet.");
        } else {
            uploadsByUser.entrySet().stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .forEach(entry -> 
                        System.out.printf("- %-15s: %d scrolls uploaded%n", entry.getKey(), entry.getValue())
                    );
        }

        System.out.println("\n--- Downloads by Uploader (Whose scrolls are popular) ---");
        if (downloadsByUser.isEmpty()) {
            System.out.println("No downloads yet.");
        } else {
            downloadsByUser.entrySet().stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .forEach(entry -> 
                        System.out.printf("- %-15s: %d downloads (on their scrolls)%n", entry.getKey(), entry.getValue())
                    );
        }
    }
>>>>>>> 9ddcdf17b187188a8fa8d5e14adcfb10ae636ae3
}
