package usermanagement;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

import scrollmanagement.Scroll;
import scrollmanagement.ScrollManager;
import java.time.format.DateTimeFormatter;

import loghistory.ActivityLogger;

public class Menu {
    private static final UserService userService = new UserService();
    private static final Scanner scanner = new Scanner(System.in);
    private static final JsonManagement persistenceManager = new JsonManagement();
    private static final ScrollManager scrollManager = new ScrollManager();
    private static boolean running = true;

    public static void show() {
        System.out.println("====================================");
        System.out.println("   Virtual Scroll Access System (VSAS)");
        System.out.println("====================================");

        while (running) {
            System.out.println("\nMain Menu");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Guest");
            System.out.println("4. Forgot Password");
            System.out.println("5. Exit");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleLogin(); 
                    break;
                case "2":
                    handleRegister(); 
                    break;
                case "3":
                    Guest realGuest = new Guest(); 
                    realGuest.startSession(scanner); 
                    break;
                case "4":
                    handleReset();
                    break;
                case "5":
                    exit();
                    break;
                default:
                    System.out.println("Invalid input. Please try again.");
                    break;
            }
        }
    }

    private static void handleLogin() {
        System.out.println("\n--- User Login ---");
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
    
        User loggedInUser = userService.loginUser(username, password);
    
        if (loggedInUser != null) {
            System.out.println("Welcome back, " + loggedInUser.getFullName() + "!");
            SpectatorMode spectator = new SpectatorMode(loggedInUser);
            if (loggedInUser.getRole() == User.Role.ADMIN) {
                while (true) {
                    System.out.println("\nYou are logged in as an ADMIN. Choose your mode:");
                    System.out.println("1. Admin Panel (normal view)");
                    System.out.println("2. Spectator Mode");
                    System.out.println("3. Logout");
                    System.out.print("Select an option: ");
                    String choice = scanner.nextLine().trim();
                    switch (choice) {
                        case "1":
                            Admin.showAdminPanel(spectator, userService, scrollManager, scanner);
                            break;
                        case "2":
                            handleSpectatorMode(spectator);
                            break;
                        case "3":
                            ActivityLogger.task(loggedInUser.getUsername(), "logged out");
                            System.out.println("Logging out...");
                            return;
                        default:
                            System.out.println("Invalid option. Please try again.");
                    }
                }
            } 
            else {
                showUserMenu(loggedInUser);
            }
        } else {
            System.out.println("Login failed. Please check your credentials.");
        }
    }

    private static void showUserMenu(User currentUser) {
        boolean userMenuRunning = true;
        while (userMenuRunning) {
            System.out.println("\n--- " + currentUser.displayLabel() + " Menu ---");
            System.out.println("1. View all scrolls");
            System.out.println("2. Update my profile");
            System.out.println("3. Logout");
            System.out.print("Select an option: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleViewScrolls(currentUser, false);
                    break;
                case "2":
                    handleUpdateProfile(currentUser);
                    break;
                case "3":
                    userMenuRunning = false;
                    ActivityLogger.task(currentUser.getUsername(), "logged out");
                    System.out.println("You have been logged out.");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
                    break;
            }
        }
    }

    public static void handleViewScrolls(User currentUser, boolean isGuest) {
        if (!isGuest) {
            ActivityLogger.task(currentUser.getUsername(), "viewed scroll list");
        }
        while (true) {
            System.out.println("\n--- All Available Scrolls ---");
            List<Scroll> scrolls = scrollManager.getAllScrolls();

            // Handle case where no scrolls exist
            if (scrolls.isEmpty()) {
                System.out.println("No scrolls available.");
                if (!isGuest) {
                    System.out.println("[u] Upload new scroll  |  [q] Return");
                    System.out.print("Enter choice: ");
                    String choice = scanner.nextLine().trim().toLowerCase();
                    if (choice.equals("u")) {
                        handleUploadScroll(currentUser);
                    }
                } else {
                    System.out.println("[q] Return");
                    System.out.print("Enter choice: ");
                    scanner.nextLine();
                }
                return;
            }
    
            System.out.printf("%-4s %-25s %-15s %-25s %-10s%n",
                    "No.", "Scroll Name", "Uploader ID", "Upload Date", "Downloads");
            System.out.println("--------------------------------------------------------------------------");
            for (int i = 0; i < scrolls.size(); i++) {
                Scroll s = scrolls.get(i);
                System.out.printf("%-4d %-25s %-15s %-25s %-10d%n",
                        (i + 1),
                        s.getScrollName(),
                        s.getUploaderId(),
                        s.getUploadDate().toString(),
                        s.getDownloadCount());
            }
    
            // Display options
            System.out.println("\nOptions:");
            System.out.println("  [number]  → Preview scroll");
            if (!isGuest) {
                System.out.println("  [u]       → Upload new scroll");
            } else {
                System.out.println("  (Guests cannot upload scrolls)");
            }
            System.out.println("  [s]       → Search scrolls");
            System.out.println("  [q]       → Return to previous menu");
            System.out.print("Enter choice: ");
            String choice = scanner.nextLine().trim().toLowerCase();
    
            switch (choice) {
                case "q":
                    return;
                case "u":
                    if (isGuest) {
                        System.out.println("Guests cannot upload scrolls.");
                    } else {
                        handleUploadScroll(currentUser);
                    }
                    break;
                case "s":
                    handleSearchScrolls(currentUser, isGuest);
                    break;
                default:
                    try {
                        int index = Integer.parseInt(choice) - 1;
                        if (index < 0 || index >= scrolls.size()) {
                            System.out.println("Invalid scroll number.");
                            continue;
                        }
                        Scroll selected = scrolls.get(index);
    
                        if (isGuest) {
                            // Guests can only preview (no downloads tracked)
                            previewScroll(selected); // lightweight preview method
                        } else {
                            ActivityLogger.task(currentUser.getUsername(), "previewed scroll", selected.getScrollName());
                            previewAndConfirmDownload(selected, currentUser);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input. Please enter a number or command.");
                    }
            }
        }
    }

    private static void handleSearchScrolls(User currentUser, boolean isGuest) {
        System.out.println("\n--- Search Scrolls ---");
        System.out.println("Choose a filter type:");
        System.out.println("1. Uploader ID");
        System.out.println("2. Scroll ID");
        System.out.println("3. Scroll Name");
        System.out.println("4. Upload Date Range");
        System.out.println("5. Back to previous menu");
        System.out.print("Enter your choice: ");
        String option = scanner.nextLine().trim();
        List<Scroll> results = new ArrayList<>();
        String searchType = "N/A";
        String searchTerm = "";
        switch (option) {
            case "1": // uploader ID
                System.out.print("Enter uploader name: ");
                String uploaderId = scanner.nextLine().trim();
                searchType = "by uploader";
                searchTerm = uploaderId;
                results = scrollManager.searchScrolls("", uploaderId, "", "", null, null);
                break;
            case "2": // scroll ID
                System.out.print("Enter scroll ID: ");
                String scrollId = scanner.nextLine().trim();
                searchType = "by scroll_id";
                searchTerm = scrollId;
                results = scrollManager.searchScrolls("", "", scrollId, "", null, null);
                break;
            case "3": // scroll name
                System.out.print("Enter scroll name keyword: ");
                String name = scanner.nextLine().trim();
                searchType = "by name";
                searchTerm = name;
                results = scrollManager.searchScrolls("", "", "", name, null, null);
                break;
            case "4": // upload date range
                System.out.print("Enter start date (yyyy-MM-dd): ");
                String startDate = scanner.nextLine().trim();
                System.out.print("Enter end date (yyyy-MM-dd): ");
                String endDate = scanner.nextLine().trim();
                searchType = "by date range";
                searchTerm = startDate + " to " + endDate;
                LocalDateTime fromDate = null, toDate = null;
                try {
                    if (!startDate.isEmpty()) fromDate = LocalDateTime.parse(startDate + "T00:00:00");
                    if (!endDate.isEmpty()) toDate = LocalDateTime.parse(endDate + "T23:59:59");
                } catch (Exception e) {
                    System.out.println("Invalid date format. Please use yyyy-MM-dd.");
                    return;
                }
                results = scrollManager.searchScrolls("", "", "", "", fromDate, toDate);
                break;
            case "5":
                return;
            default:
                System.out.println("Invalid choice. Please try again.");
                return;
        }
        String searchUser = isGuest ? "GUEST_USER" : currentUser.getUsername();
        ActivityLogger.task(searchUser, "searched scrolls", searchType + ": " + searchTerm);
        if (results.isEmpty()) {
            System.out.println("\nNo scrolls found matching your criteria.");
            return;
        }
        System.out.println("\n--- Search Results ---");
        System.out.printf("%-4s %-25s %-15s %-25s %-10s%n",
                "No.", "Scroll Name", "Uploader ID", "Upload Date", "Downloads");
        System.out.println("--------------------------------------------------------------------------");
        for (int i = 0; i < results.size(); i++) {
            Scroll s = results.get(i);
            System.out.printf("%-4d %-25s %-15s %-25s %-10d%n",
                    (i + 1),
                    s.getScrollName(),
                    s.getUploaderId(),
                    s.getUploadDate().toString(),
                    s.getDownloadCount());
        }
    }

    private static void previewAndConfirmDownload(Scroll scroll, User currentUser) {
        File file = scroll.getBinaryFile();
        if (!file.exists()) {
            System.out.println("Preview failed: file not found.");
            return;
        }
        System.out.println("\n--- Preview of " + scroll.getScrollName() + " ---");
        System.out.println("Uploader: " + scroll.getUploaderId());
        System.out.println("Upload Date: " + scroll.getUploadDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));
        System.out.println("Downloads: " + scroll.getDownloadCount());
        System.out.println("\n--- Content ---");
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            int linesShown = 0;
            String line;
            while ((line = reader.readLine()) != null && linesShown < 10) {
                System.out.println(line);
                linesShown++;
            }
            if (linesShown == 10) {
                System.out.println("... [Preview truncated]");
            }
        } catch (IOException e) {
            System.out.println("Error previewing file: " + e.getMessage());
            return;
        }
        boolean isUploader = scroll.getUploaderId().equals(currentUser.getUsername());
        while (true) {
            System.out.println("\nOptions:");
            System.out.println("  [d] Download this scroll");
            System.out.println("  [e] Edit this scroll");
            System.out.println("  [r] Remove this scroll");
            System.out.println("  [b] Back to scroll list");
            System.out.print("Enter choice: ");
            String choice = scanner.nextLine().trim().toLowerCase();
            switch (choice) {
                case "d":
                    System.out.println("Downloading \"" + scroll.getScrollName() + "\"...");
                    if (scrollManager.downloadScroll(scroll.getScrollId())) {
                        System.out.println("Download complete!");
                        ActivityLogger.task(currentUser.getUsername(), "downloaded scroll", scroll.getScrollName());
                    } else {
                        System.out.println("Download failed.");
                    }
                    break;

                case "e":
                    if (!isUploader) {
                        System.out.println("You do not have permission to perform this action.");
                        break;
                    }
                    System.out.print("Do you want to rename this scroll? (y/n): ");
                    String renameChoice = scanner.nextLine().trim().toLowerCase();
                    if (renameChoice.equals("y")) {
                        System.out.print("Enter new scroll name (leave empty to cancel): ");
                        String newName = scanner.nextLine().trim();
                        if (newName.isEmpty()) {
                            System.out.println("Rename cancelled.");
                        } else {
                            boolean success = scrollManager.updateScrollName(scroll.getScrollId(), newName, currentUser.getUsername());
                            System.out.println(success ? "Scroll name updated successfully!" : "Failed to update scroll name.");
                        }
                    }
                    System.out.print("Do you want to edit the scroll content? (y/n): ");
                    String editChoice = scanner.nextLine().trim().toLowerCase();
                    if (editChoice.equals("y")) {
                        file = scroll.getBinaryFile();
                        if (!file.exists()) {
                            System.out.println("File not found: " + file.getAbsolutePath());
                            break;
                        }
                        try {
                            ProcessBuilder pb = new ProcessBuilder("nano", file.getAbsolutePath());
                            pb.inheritIO();
                            Process process = pb.start();
                            process.waitFor();
                            System.out.println("Changes saved successfully!");
                        } catch (IOException | InterruptedException ex) {
                            System.out.println("Error launching nano: " + ex.getMessage());
                        }
                    }

                    break;

                case "r":
                    if (!isUploader) {
                        System.out.println("You do not have permission to perform this action.");
                        break;
                    }
                    System.out.print("Are you sure you want to delete this scroll? (y/n): ");
                    String confirm = scanner.nextLine().trim().toLowerCase();
                    if (confirm.equals("y")) {
                        boolean removed = scrollManager.removeScroll(scroll.getScrollId(), currentUser.getUsername());
                        System.out.println(removed ? "Scroll deleted successfully." : "Failed to delete scroll.");
                        return; 
                    } else {
                        System.out.println("Delete cancelled.");
                    }
                    break;
                    case "b":
                        return;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            }
        }
    
    private static void handleUploadScroll(User currentUser) {
        System.out.println("\n--- Upload a New Scroll ---");
        System.out.print("Do you want to (1) upload an existing file or (2) create a new one with nano? Enter 1 or 2: ");
        String option = scanner.nextLine().trim();
    
        File file = null;
        String name = null;
    
        if ("1".equals(option)) {
            System.out.print("Enter scroll name: ");
            name = scanner.nextLine().trim();
            System.out.print("Enter file path: ");
            String path = scanner.nextLine().trim();
            file = new File(path);
            if (!file.exists()) {
                System.out.println("File not found. Upload cancelled.");
                return;
            }
    
        } else if ("2".equals(option)) {
            System.out.print("Enter new scroll name: ");
            name = scanner.nextLine().trim();
    
            String safeName = name.replaceAll("[^a-zA-Z0-9_-]", "_");
            file = new File(System.getProperty("user.home") + "/vsas_scroll_" + safeName + ".txt");

            try {
                if (!file.exists()) {
                    file.createNewFile();
                }
                System.out.println("Opening nano editor... (Save with Ctrl+O, exit with Ctrl+X)");
                ProcessBuilder pb = new ProcessBuilder("nano", file.getAbsolutePath());
                pb.inheritIO();
                Process process = pb.start();
                process.waitFor();
            } catch (IOException | InterruptedException e) {
                System.out.println("Error launching nano: " + e.getMessage());
                return;
            }
            System.out.println("Scroll file created successfully at " + file.getAbsolutePath());
    
        } else {
            System.out.println("Invalid choice. Upload cancelled.");
            return;
        }
        scrollManager.addScroll(name, currentUser.getUsername(), file);
        System.out.println("Scroll uploaded successfully!");
    }
        
    

    private static void handleEditScroll(User currentUser) {
        System.out.println("\n--- Edit My Scrolls ---");
        List<Scroll> userScrolls = scrollManager.getScrollsByUploader(currentUser.getUsername());
        if (userScrolls.isEmpty()) {
            System.out.println("You have not uploaded any scrolls.");
            return;
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");

        for (int i = 0; i < userScrolls.size(); i++) {
            Scroll s = userScrolls.get(i);
            System.out.println((i + 1) + ". Scroll Name: " + s.getScrollName());
            System.out.println("   ID: " + s.getScrollId());
            System.out.println("   Uploader: " + s.getUploaderId());
            System.out.println("   Upload Date: " + s.getUploadDate().format(fmt));
            System.out.println("   Last Modified: " + s.getLastModified().format(fmt));
            System.out.println("   Downloads: " + s.getDownloadCount());
            System.out.println("   Content Preview:");
            printScrollPreview(s.getBinaryFile());
            System.out.println();
        }

        System.out.println("Enter the number of the scroll to edit, or 'q' to go back.");
        System.out.print("Select scroll to edit: ");
        String input = scanner.nextLine().trim();

        if (input.equalsIgnoreCase("q")) {
            System.out.println("Returning to previous menu...");
            return;
        }

        int index;
        try {
            index = Integer.parseInt(input) - 1;
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number or 'q' to quit.");
            return;
        }

        if (index < 0 || index >= userScrolls.size()) {
            System.out.println("Invalid scroll number.");
            return;
        }

        Scroll scroll = userScrolls.get(index);
        System.out.println("\nEditing scroll: " + scroll.getScrollName());
        System.out.print("Enter new scroll name (leave empty to cancel): ");
        String newName = scanner.nextLine().trim();

        if (newName.isEmpty()) {
            System.out.println("Edit cancelled.");
            return;
        }

        boolean success = scrollManager.updateScrollName(scroll.getScrollId(), newName, currentUser.getUsername());
        if (success) {
            System.out.println("Scroll name updated successfully!");
        } else {
            System.out.println("Failed to update scroll name.");
        }
    }

    private static void printScrollPreview(File file) {
        if (!file.exists()) {
            System.out.println("     [File not found]");
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int count = 0;
            while ((line = reader.readLine()) != null && count < 10) {
                System.out.println("     " + line);
                count++;
            }
            if (count == 10) {
                System.out.println("     ... [Preview truncated]");
            }
        } catch (IOException e) {
            System.out.println("     [Error reading file: " + e.getMessage() + "]");
        }
    }


    private static void handleRemoveScroll(User currentUser) {
        System.out.println("\n--- Remove My Scrolls ---");
        List<Scroll> userScrolls = scrollManager.getScrollsByUploader(currentUser.getUsername());
        if (userScrolls.isEmpty()) {
            System.out.println("You have not uploaded any scrolls.");
            return;
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");

        for (int i = 0; i < userScrolls.size(); i++) {
            Scroll s = userScrolls.get(i);
            System.out.println((i + 1) + ". Scroll Name: " + s.getScrollName());
            System.out.println("   ID: " + s.getScrollId());
            System.out.println("   Uploader: " + s.getUploaderId());
            System.out.println("   Upload Date: " + s.getUploadDate().format(fmt));
            System.out.println("   Last Modified: " + s.getLastModified().format(fmt));
            System.out.println("   Downloads: " + s.getDownloadCount());
            System.out.println("   Content Preview:");
            printScrollPreview(s.getBinaryFile());
            System.out.println();
        }

        System.out.println("Enter the number of the scroll to delete, or 'q' to go back.");
        System.out.print("Select scroll to delete: ");
        String input = scanner.nextLine().trim();

        if (input.equalsIgnoreCase("q")) {
            System.out.println("Returning to previous menu...");
            return;
        }

        int index;
        try {
            index = Integer.parseInt(input) - 1;
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number or 'q' to quit.");
            return;
        }

        if (index < 0 || index >= userScrolls.size()) {
            System.out.println("Invalid scroll number.");
            return;
        }

        Scroll scroll = userScrolls.get(index);
        System.out.println("\nYou selected: " + scroll.getScrollName());
        System.out.print("Are you sure you want to delete this scroll? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (confirm.equals("y")) {
            if (scrollManager.removeScroll(scroll.getScrollId(), currentUser.getUsername())) {
                System.out.println("Scroll deleted successfully.");
            } else {
                System.out.println("Failed to delete scroll.");
            }
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    
    private static void handleRegister() {
        System.out.println("\n--- New User Registration ---");
        String email;
        String username;
        String password;
        while (true) {
            System.out.print("Enter email: ");
            email = scanner.nextLine().trim();
            if (!email.contains("@")) {
                System.out.println("Invalid email format. Please try again.");
                continue;
            }
            String realCode = userService.sendEmailVerificationCode(email);
            if (realCode.equals("ERROR_EMAIL_EXISTS")) {
                System.out.println("Email already registered. Please use a different email.");
                continue;
            }
            System.out.print("Enter the verification code sent to your email: ");
            String code = scanner.nextLine().trim();
            if (code.equals(realCode)) {
                System.out.println("Email verified successfully!");
                break;
            } else {
                System.out.println("Incorrect code. Please re-enter your email to get a new verification code.\n");
            }
        }
        
        while (true){
            System.out.print("Enter username: ");
            username = scanner.nextLine().trim();
            List<User> users = persistenceManager.readUsers();
            boolean b = false;
            for (User u : users) {
                if (Objects.equals(u.getUsername(), username)) {
                    System.out.println("Username already exists.");
                    b = true;
                }
            }
            if (b){continue;}
            break;
        }

        while (true){
            System.out.print("Enter password (8 alphanumeric characters): ");
            password = scanner.nextLine().trim();
            if (password == null || password.length() != 8 || !password.matches("[A-Za-z0-9]{8}")) {
                System.out.println("Password must be exactly 8 characters long and only contain letters or digits.");
                continue;
            }
            break;
        }

        System.out.print("Enter full name: ");
        String fullName = scanner.nextLine().trim();
        System.out.print("Enter phone number: ");
        String phoneNumber = scanner.nextLine().trim();
        System.out.print("Enter security question: ");
        String securityQuestion = scanner.nextLine().trim();
        System.out.print("Enter answer: ");
        String securityAnswer = scanner.nextLine().trim();
        String result = userService.registerUser(username, password, email, fullName, securityQuestion,securityAnswer, phoneNumber);
        switch (result) {
            case "SUCCESS":
                System.out.println("Registration successful! You can now log in.");
                break;
            default:
                System.out.println("An unknown error occurred during registration.");
        }
    }

    private static void handleReset() {
        System.out.println("\n--- Password Reset ---");
        System.out.print("Enter your username: ");
        String username = scanner.nextLine().trim();

        String question = userService.getSecurityQuestionByUsername(username);
        if (question == null) {
            System.out.println("This username does not exist.");
            return;
        }

        System.out.println("Security Question: " + question);
        System.out.print("Enter your answer: ");
        String answer = scanner.nextLine().trim();

        if (!userService.verifySecurityAnswerByUsername(username, answer)) {
            System.out.println("Incorrect answer. Password reset failed.");
            return;
        }

        System.out.print("Enter your new password (8 alphanumeric characters): ");
        String newPassword = scanner.nextLine().trim();
        String result = userService.resetPasswordByUsername(username, newPassword);

        if ("SUCCESS".equals(result)) {
            System.out.println("Your password has been successfully reset. You can now log in.");
        } else {
            System.out.println("Password reset failed: " + result);
        }
    }

    private static void exit() {
        ActivityLogger.task("Application", "exiting");
        System.out.println("Exiting VSAS. Goodbye!");
        running = false;
        scanner.close(); 
    }

    private static void previewScroll(Scroll selected) {
        File file = selected.getBinaryFile();
        System.out.println("\n--- Previewing Scroll ---");
        System.out.println("Name: " + selected.getScrollName());
        System.out.println("Uploader: " + selected.getUploaderId());
        System.out.println("Upload Date: " + selected.getUploadDate());
        System.out.println("Downloads: " + selected.getDownloadCount());
    
        System.out.println("\n--- Content (Read-Only Preview) ---");
    
        if (!file.exists()) {
            System.out.println("[File not found]");
            return;
        }
    
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int count = 0;
            while ((line = reader.readLine()) != null && count < 10) {
                System.out.println(line);
                count++;
            }
            if (count == 10) {
                System.out.println("... [Preview truncated]");
            }
        } catch (IOException e) {
            System.out.println("[Error reading scroll: " + e.getMessage() + "]");
        }
    
        System.out.println("\n[Guests cannot download or edit this scroll.]");
        ActivityLogger.task("GUEST", "previewed scroll", selected.getScrollName());
    }
    

    private static void handleSpectatorMode(SpectatorMode spectator) {
        while (true) {
            System.out.println("\n--- Spectator Mode ---");
            System.out.println("1. View as GENERAL user");
            System.out.println("2. View as GUEST user");
            System.out.println("3. Back to previous menu");
            System.out.print("Select: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    spectator.enter(SpectatorMode.As.GENERAL);
                    System.out.println("Now spectating as GENERAL user.");
                    showUserMenu(spectator.actualUser());
                    spectator.exit();
                    return;
                case "2":
                    spectator.enter(SpectatorMode.As.GUEST);
                    System.out.println("Now spectating as GUEST user.");
                    Guest guestMode = new Guest();
                    guestMode.startSession(scanner);
                    spectator.exit();
                    return;
                case "3":
                    spectator.exit();
                    System.out.println("Returning to admin options...");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void handleUpdateProfile(User me) {
        while (true) {
            System.out.println("\n--- Update Profile ---");
            System.out.println("Current Name: " + (me.getFullName() != null && !me.getFullName().isEmpty() ? me.getFullName() : "N/A"));
            System.out.println("Current Phone: " + (me.getPhoneNumber() != null && !me.getPhoneNumber().isEmpty() ? me.getPhoneNumber() : "N/A"));
            System.out.println("Current Email: " + me.getEmail());
            System.out.println("\n1. Edit full name");
            System.out.println("2. Edit phone");
            System.out.println("3. Change password");
            System.out.println("4. Change email"); 
            System.out.println("5. Back"); 
            System.out.print("Select: ");
            String c = scanner.nextLine().trim();
            switch (c) {
                case "1":
                    editNameFlow(me);
                    break;
                case "2":
                    editPhoneFlow(me);
                    break;
                case "3":
                    changePasswordFlow(me);
                    break;
                case "4":
                    changeEmailFlow(me);
                    break;
                case "5":
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void editNameFlow(User me) {
        System.out.print("New full name (blank=cancel): ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Edit cancelled.");
            return;
        }
        boolean ok = userService.updateFullName(me.getUsername(), name);
        if (ok) {
            me.setFullName(name);
            System.out.println("[OK] Name updated.");
        } else {
            System.out.println("[ERROR] Could not update name (User not found).");
        }
    }
    
    private static void editPhoneFlow(User me) {
        System.out.print("New phone (blank=cancel): ");
        String phone = scanner.nextLine().trim();
        if (phone.isEmpty()) {
            System.out.println("Edit cancelled.");
            return;
        }
        String result = userService.updatePhoneNumber(me.getUsername(), phone);
        switch (result) {
            case "SUCCESS":
                me.setPhoneNumber(phone);
                System.out.println("[OK] Phone updated.");
                break;
            default:
                System.out.println("[ERROR] Could not update phone (User not found).");
        }
    }
    
    private static void changePasswordFlow(User me) {
        System.out.print("Old password: ");
        String oldPwd = scanner.nextLine();
        System.out.print("New password (8 alphanumeric): ");
        String newPwd = scanner.nextLine().trim();
        String result = userService.changePassword(me.getUsername(), oldPwd, newPwd);
        switch (result) {
            case "SUCCESS":
                System.out.println("[OK] Password changed successfully.");
                break;
            case "ERROR_OLD_PASSWORD_INCORRECT":
                System.out.println("[ERROR] Old password incorrect.");
                break;
            case "ERROR_PASSWORD_INVALID":
                System.out.println("[ERROR] New password must be exactly 8 alphanumeric characters.");
                break;
            default:
                System.out.println("[ERROR] Could not change password (User not found).");
        }
    }
    
    private static void changeEmailFlow(User me) {
        System.out.print("Enter new email address: ");
        String newEmail = scanner.nextLine().trim();

        if (newEmail.equalsIgnoreCase(me.getEmail())) {
            System.out.println("This is already your current email address.");
            return;
        }
        if (!newEmail.contains("@")) {
            System.out.println("Invalid email format.");
            return;
        }

        String expectedCode = userService.requestEmailChange(newEmail);

        if ("ERROR_EMAIL_EXISTS".equals(expectedCode)) {
            System.out.println("[ERROR] This email address is already in use by another account.");
            return;
        }
        if ("ERROR_EMAIL_SEND".equals(expectedCode)) {
            System.out.println("[ERROR] Failed to send verification email. Please try again later.");
            return;
        }

        System.out.print("Enter the 6-digit code sent to " + newEmail + ": ");
        String inputCode = scanner.nextLine().trim();

        if (inputCode.equals(expectedCode)) {
            boolean success = userService.completeEmailChange(me.getUsername(), newEmail);
            if (success) {
                System.out.println("[OK] Email address updated successfully.");
                me.setEmail(newEmail); 
            } else {
                System.out.println("[ERROR] Failed to finalize email change (User not found).");
            }
        } else {
            System.out.println("Incorrect code. Email change cancelled.");
        }
    }
}