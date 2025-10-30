package usermanagement;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import loghistory.ActivityLogger;
import scrollmanagement.Scroll;
import scrollmanagement.ScrollManager;

public final class Admin {

    private static String currentAdminName = "UNKNOWN_ADMIN";

    public static void showAdminPanel(SpectatorMode spectator, UserService userService, scrollmanagement.ScrollManager scrollManager, Scanner scanner) {
        if (spectator == null || !spectator.canSeeAdminPanel()) {
            System.out.println("[Denied] Only admin (normal view) can access admin panel.");
            return;
        }

        currentAdminName = spectator.actualUser().getUsername();
        ActivityLogger.task(currentAdminName, "entered Admin Panel");

        boolean running = true;
        while (running) {
            System.out.println("\n=== Admin Panel ===");
            System.out.println("1. View all users");
            System.out.println("2. Add new user");
            System.out.println("3. Delete user");
            System.out.println("4. Promote user to ADMIN");
            System.out.println("5. View stats");
            System.out.println("6. Download Task Log");
            System.out.println("0. Back");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": viewAllUsers(userService); break;
                case "2": addUser(userService, scanner); break;
                case "3": deleteUser(userService, scanner); break;
                case "4": promoteUser(userService, scanner); break;
                case "5": viewStats(scrollManager); break;
                case "6": downloadTaskLog(scanner); break;
                case "0": running = false; break;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void downloadTaskLog(Scanner scanner) {
        Path sourcePath = Paths.get("task_log.txt");
        if (!Files.exists(sourcePath)) {
            System.out.println("[Fail] Log file not found at: " + sourcePath.toAbsolutePath());
            return;
        }
        String userHome = System.getProperty("user.home");
        Path baseDir = Paths.get(userHome, "Desktop");
        if (!Files.exists(baseDir) || !Files.isDirectory(baseDir)) {
            System.out.println("'Desktop' directory not found. Using user's home directory as base.");
            baseDir = Paths.get(userHome);
        }
        Path destinationLogDir = baseDir.resolve("log");
        try {
            Files.createDirectories(destinationLogDir);
        } catch (IOException e) {
            System.out.println("[Fail] Could not create target directory at: " + destinationLogDir);
            System.out.println("Error: " + e.getMessage());
            return;
        }
        Path destPath = destinationLogDir.resolve("task_log_downloaded.txt");
        try {
            Files.copy(sourcePath, destPath, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("[SUCCESS] Log file successfully copied to: " + destPath.toAbsolutePath());
            ActivityLogger.task(currentAdminName, "downloaded task log", destPath.toString());
        } catch (IOException e) {
            System.out.println("[Fail] Error while copying file: " + e.getMessage());
        }
    }


    private static void viewAllUsers(UserService userService) {
        ActivityLogger.task(currentAdminName, "viewed all users");
        List<User> users = userService.getAllUsers();
        System.out.println("\n--- All Registered Users ---");

        final String fmt = "- %-12s | %-10s | %-30s | %-12s%n";
        System.out.printf(fmt, "NAME", "ROLE", "EMAIL", "PHONE");
        
        for (User u : users) {
            System.out.printf(fmt,u.getUsername(),u.getRole(),
                    u.getEmail(),u.getPhoneNumber());
        }
    }

    private static void addUser(UserService userService, Scanner scanner) {
        System.out.println("\n--- Add New User ---");
        
        String email;
        while (true) {
            System.out.print("Email: ");
            String input = scanner.nextLine().trim();
        
            if (!input.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                System.out.println("[Error] Invalid email format.");
                continue;
            }
        
            boolean exists = userService.getAllUsers().stream()
                .anyMatch(u -> u.getEmail() != null && u.getEmail().equalsIgnoreCase(input));
            if (exists) {
                System.out.println("[Error] This email already exists.");
                continue;
            }
        
            email = input;
            break;
        }
        
        String result;
        try {
            result = userService.sendEmailVerificationCode(email);
        } catch (RuntimeException ex) {
            System.out.println("[Fail] Could not send verification email.");
            return;
        }
        if (!"SUCCESS".equals(result)) {
            System.out.println("[Fail] " + result);
            return;
        }
        
        System.out.print("Enter the 6-digit code: ");
        String codeInput = scanner.nextLine().trim();
        if (!userService.verifyEmailCode(email, codeInput)) {
            System.out.println("[Fail] Wrong verification code.");
            return;
        }
        
        String username;
        while (true) {
            System.out.print("Username: ");
            username = scanner.nextLine().trim();
        
            if (username.isEmpty()) {
                System.out.println("Username cannot be empty.");
                continue;
            }
        
            boolean exists = false;
            for (User u : userService.getAllUsers()) {
                if (u.getUsername().equalsIgnoreCase(username)) {
                    exists = true;
                    break;
                }
            }
        
            if (exists) {
                System.out.println("Username already exists.");
                continue;
            }
            break;
        }
        
        
        String password;
        while (true) {
            System.out.print("Password (8 alphanumeric): ");
            password = scanner.nextLine().trim();
            if (!password.matches("[A-Za-z0-9]{8}")) {
                System.out.println("Password must be EXACTLY 8 letters/numbers, no symbols.");
                continue;
            }
            break;
        }
        
        String fullName;
        while (true) {
            System.out.print("Full name: ");
            fullName = scanner.nextLine().trim();
            if (fullName.isEmpty()) {
                System.out.println("Full name cannot be blank.");
                continue;
            }
            break;
        }
        
        String phone;
        while (true) {
            System.out.print("Phone: ");
            phone = scanner.nextLine().trim();
            if (!phone.matches("\\d{8,15}")) {
                System.out.println("Phone must be digits only (8–15 digits).");
                continue;
            }
            break;
        }
        
        String secQ;
        while (true) {
            System.out.print("Security question: ");
            secQ = scanner.nextLine().trim();
            if (secQ.isEmpty()) {
                System.out.println("Security question cannot be blank.");
                continue;
            }
            break;
        }
        
        String secA;
        while (true) {
            System.out.print("Answer: ");
            secA = scanner.nextLine().trim();
            if (secA.isEmpty()) {
                System.out.println("Security answer cannot be blank.");
                continue;
            }
            break;
        }
        
        
        System.out.print("Role (ADMIN/GENERAL, default: GENERAL): ");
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

        ActivityLogger.task(currentAdminName, "created user", username + " (role: " + role.name() + ")");
    }

    private static void deleteUser(UserService userService, Scanner scanner) {
        System.out.print("Enter username to delete: ");
        String username = scanner.nextLine().trim();
        boolean success = userService.deleteUser(username);
        System.out.println(success ? "[SUCCESS] User deleted." : "[Fail] User not found.");

        if (success) {
            ActivityLogger.task(currentAdminName, "deleted user", username);
        }
    }

    private static void promoteUser(UserService userService, Scanner scanner) {
        System.out.print("Enter username to promote: ");
        String username = scanner.nextLine().trim();
        boolean success = userService.setUserRole(username, User.Role.ADMIN);
        System.out.println(success ? "[SUCCESS] Promoted to ADMIN." : "[Fail] User not found.");

        if (success) {
            ActivityLogger.task(currentAdminName, "promoted user", username + " to ADMIN");
        }
    }

    private static void viewStats(ScrollManager scrollManager) {
        ActivityLogger.task(currentAdminName, "viewed stats");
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
}
