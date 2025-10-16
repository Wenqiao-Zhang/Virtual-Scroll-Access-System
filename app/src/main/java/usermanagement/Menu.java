package usermanagement;

import java.util.Scanner;

public class Menu {
    private static final UserService userService = new UserService();
    private static final Scanner scanner = new Scanner(System.in);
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
                    Guest.showPage();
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
            showUserMenu(loggedInUser); 
        } else {
            System.out.println("Login failed. Please check your credentials.");
        }
    }
    
    private static void showUserMenu(User currentUser) {
        boolean userMenuRunning = true;
        while (userMenuRunning) {
            System.out.println("\n--- " + currentUser.displayLabel() + " Menu ---");
            System.out.println("1. View all scrolls");
            System.out.println("2. Upload a new scroll");
            System.out.println("3. Update my profile");
            System.out.println("4. Logout");
            System.out.print("Select an option: ");
            String choice = scanner.nextLine().trim();
    
            switch (choice) {
                case "1":
                    System.out.println("Viewing scrolls...");
                    break;
                case "2":
                    System.out.println("Uploading a scroll...");
                    break;
                case "3":
                    System.out.println("Updating profile...");
                    break;
                case "4":
                    userMenuRunning = false;
                    System.out.println("You have been logged out.");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
                    break;
            }
        }
    }

    private static void handleRegister() {
        System.out.println("\n--- New User Registration ---");
        String email;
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
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter password (8 alphanumeric characters): ");
        String password = scanner.nextLine().trim();
        System.out.print("Enter full name: ");
        String fullName = scanner.nextLine().trim();
        System.out.print("Enter security question: ");
        String securityQuestion = scanner.nextLine().trim();
        System.out.print("Enter answer: ");
        String securityAnswer = scanner.nextLine().trim();
          
       
        String result = userService.registerUser(username, password, email, fullName, securityQuestion,securityAnswer);
    
        switch (result) {
            case "SUCCESS":
                System.out.println("Registration successful! You can now log in.");
                break;
            case "ERROR_PASSWORD_INVALID":
                System.out.println("Password must be exactly 8 characters long and only contain letters or digits.");
                break;
            case "ERROR_USERNAME_EXISTS":
                System.out.println("Username already exists.");
                break;
            case "ERROR_EMAIL_EXISTS":
                System.out.println("This email is already registered.");
                break;
            case "ERROR_ID_KEY_EXISTS":
                System.out.println("This ID Key is already registered.");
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
        System.out.println("Exiting VSAS. Goodbye!");
        running = false;
        scanner.close(); 
    }
}