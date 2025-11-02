package usermanagement;

import org.mindrot.jbcrypt.BCrypt;
import java.util.List;
import java.util.Map;
import java.util.Objects;


import loghistory.ActivityLogger;

enum RegistrationResult {
    SUCCESS,
    USERNAME_ALREADY_EXISTS,
    EMAIL_ALREADY_EXISTS,
    ID_KEY_ALREADY_EXISTS,
    PASSWORD_TOO_SHORT
}

public class UserService {
    private final JsonManagement persistenceManager = new JsonManagement();
    private final Map<String, String> pendingVerificationCodes = new java.util.HashMap<>();

    public String registerUser(String username, String password, String email,String fullName, String securityQuestion, String securityAnswer, String phoneNumber) {
        List<User> users = persistenceManager.readUsers();
        if (password == null || password.length() != 8 || !password.matches("[A-Za-z0-9]{8}")) {
            ActivityLogger.task(username, "register failed", "invalid password");
        return "ERROR_PASSWORD_INVALID";
    }
    for (User u : users) {
        if (Objects.equals(u.getUsername(), username)) {
            ActivityLogger.task(username, "register failed", "username exists");
            return "ERROR_USERNAME_EXISTS";
        }
        if (u.getEmail().equalsIgnoreCase(email)) {
            ActivityLogger.task(username, "register failed", "email exists");
            return "ERROR_EMAIL_EXISTS";
        }
    }
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt(12));  
        User newUser = new User(username, email, fullName, hashedPassword, phoneNumber, securityQuestion,securityAnswer);     
        users.add(newUser);
        persistenceManager.writeUsers(users);
        ActivityLogger.task(username, "registered successfully");
        return "SUCCESS";
    }

    public String sendEmailVerificationCode(String recipientEmail) {
        List<User> users = persistenceManager.readUsers();
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(recipientEmail)) {
                return "ERROR_EMAIL_EXISTS";
            }
        }
        String code = String.format("%06d", new java.util.Random().nextInt(999999));
        String host = "smtp.gmail.com";
        String from = "wenqiao1231@gmail.com";
        String password = "mgsdcpneowlyvfrj"; 
        java.util.Properties props = new java.util.Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", "587");
        jakarta.mail.Session session = jakarta.mail.Session.getInstance(props, new jakarta.mail.Authenticator() {
            @Override
            protected jakarta.mail.PasswordAuthentication getPasswordAuthentication() {
                return new jakarta.mail.PasswordAuthentication(from, password);
            }
        });
        try {
            jakarta.mail.Message message = new jakarta.mail.internet.MimeMessage(session);
            message.setFrom(new jakarta.mail.internet.InternetAddress(from));
            message.setRecipients(
                    jakarta.mail.Message.RecipientType.TO,
                    jakarta.mail.internet.InternetAddress.parse(recipientEmail)
            );
            message.setSubject("Your Verification Code");
            message.setText("Your verification code is: " + code + "\n\nThis code will expire in 5 minutes.");
            jakarta.mail.Transport.send(message);
            System.out.println("Verification code sent to " + recipientEmail);
        } catch (jakarta.mail.MessagingException e) {
            throw new RuntimeException("Failed to send email: " + e.getMessage());
        }
        pendingVerificationCodes.put(recipientEmail.toLowerCase(), code);
        return code;
    }

    public boolean verifyEmailCode(String email, String enteredCode) {
        String correctCode = pendingVerificationCodes.get(email.toLowerCase());
        return correctCode != null && correctCode.equals(enteredCode);
    }    

    public User loginUser(String username, String password) {
        List<User> users = persistenceManager.readUsers();

        for (User user : users) {
            if (Objects.equals(user.getUsername(), username)) {
                if (BCrypt.checkpw(password, user.getPasswordHash())) {
                    ActivityLogger.task(username, "logged in successfully");
                    return user; 
                }
                break; 
            }
        }
        ActivityLogger.task(username, "login failed", "user not found or password incorrect");
        return null; 
    }

    public List<User> getAllUsers() {
        return persistenceManager.readUsers();
    }

    public String getSecurityQuestionByUsername(String username) {
        List<User> users = persistenceManager.readUsers();
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return u.getSecurityQuestion();
            }
        }
        return null;
    }

    public boolean verifySecurityAnswerByUsername(String username, String answer) {
        List<User> users = persistenceManager.readUsers();
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return u.getSecurityAnswer().equalsIgnoreCase(answer.trim());
            }
        }
        return false;
    }

    public String resetPasswordByUsername(String username, String newPassword) {
        List<User> users = persistenceManager.readUsers();
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                if (newPassword == null || !newPassword.matches("[A-Za-z0-9]{8}")) {
                    ActivityLogger.task(username, "password reset failed", "invalid new password");
                    return "ERROR_PASSWORD_INVALID";
                }
                String hashed = org.mindrot.jbcrypt.BCrypt.hashpw(newPassword, org.mindrot.jbcrypt.BCrypt.gensalt(12));
                u.setPasswordHash(hashed);
                persistenceManager.writeUsers(users);
                ActivityLogger.task(username, "password reset success");
                return "SUCCESS";
            }
        }
        ActivityLogger.task(username, "password reset failed", "user not found");
        return "ERROR_USERNAME_NOT_FOUND";
    }

    public boolean deleteUser(String username) {
        List<User> users = persistenceManager.readUsers();
        boolean removed = users.removeIf(u -> u.getUsername().equalsIgnoreCase(username));
        if (removed) {
            ActivityLogger.task(username, "was deleted");
            persistenceManager.writeUsers(users);
        }
        return removed;
    }
    
    public boolean setUserRole(String username, User.Role role) {
        List<User> users = persistenceManager.readUsers();
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                u.setRole(role);
                persistenceManager.writeUsers(users);
                return true;
            }
        }
        return false;
    }

    public boolean updateProfile(String username, String newName, String newPhone) {
        List<User> users = persistenceManager.readUsers();
        for (User u : users) {
            if (u.getUsername().equals(username)) {
                boolean changed = false; 
                if (newName != null && !newName.isBlank()) {
                    u.setFullName(newName);
                    changed = true; 
                }
                if (newPhone != null && !newPhone.isBlank()) {
                    u.setPhoneNumber(newPhone);
                    changed = true; 
                }
                if (changed) { 
                    persistenceManager.writeUsers(users); 
                    ActivityLogger.task(username, "profile updated");
                }
                return true; 
            }
        }
        return false;
    }
    
    public String changePassword(String username, String oldPwd, String newPwd) {
        List<User> users = persistenceManager.readUsers();
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                if (!BCrypt.checkpw(oldPwd, u.getPasswordHash())) {
                    ActivityLogger.task(username, "password change failed", "old password incorrect");
                    return "ERROR_OLD_PASSWORD_INCORRECT";
                }
                if (newPwd == null || !newPwd.matches("[A-Za-z0-9]{8}")) {
                    ActivityLogger.task(username, "password change failed", "invalid new password");
                    return "ERROR_PASSWORD_INVALID";
                }
                u.setPasswordHash(BCrypt.hashpw(newPwd, BCrypt.gensalt(12)));
                persistenceManager.writeUsers(users);
                ActivityLogger.task(username, "password changed successfully");
                return "SUCCESS";
            }
        }
        return "ERROR_USER_NOT_FOUND";
    }

    public boolean completeEmailChange(String username, String newEmail) {
        if (username == null || newEmail == null) return false;
        if (emailExistsIgnoreCase(newEmail)) {
            return false;
        }
    
        List<User> users = persistenceManager.readUsers();
        for (User u : users) {
            if (u.getUsername() != null && u.getUsername().equalsIgnoreCase(username)) {
                u.setEmail(newEmail);             
                persistenceManager.writeUsers(users);
                ActivityLogger.task(username, "email changed to", newEmail);
                return true;
            }
        }
        return false; 
    }

    private boolean emailExistsIgnoreCase(String email) {
        if (email == null) return false;
        List<User> users = persistenceManager.readUsers();
        for (User u : users) {
            if (u.getEmail() != null && u.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }

    public String requestEmailChange(String newEmail) {
        if (emailExistsIgnoreCase(newEmail)) {
            return "ERROR_EMAIL_EXISTS";
        }
        try {
            return sendEmailVerificationCode(newEmail);
        } catch (RuntimeException e) {

            return "ERROR_EMAIL_SEND";
        }
    }

    public boolean updateFullName(String username, String newName) {
        return updateProfile(username, newName, null); 
    }

    public String updatePhoneNumber(String username, String newPhone) {
        boolean ok = updateProfile(username, null, newPhone); 
        return ok ? "SUCCESS" : "ERROR_USER_NOT_FOUND";
    }

   
    public String changeUsername(String oldUsername, String newUsername, scrollmanagement.ScrollManager scrollManager) {
        if (newUsername == null || newUsername.isBlank()) {
            return "ERROR_USERNAME_EMPTY";
        }
        if (newUsername.equalsIgnoreCase(oldUsername)) {
            return "SUCCESS"; 
        }
        List<User> users = persistenceManager.readUsers();
        User userToUpdate = null;
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(newUsername)) {
                return "ERROR_USERNAME_EXISTS"; 
            }
            if (u.getUsername().equals(oldUsername)) {
                userToUpdate = u;
            }
        }
        if (userToUpdate == null) {
            return "ERROR_USER_NOT_FOUND"; 
        }
        userToUpdate.setUsername(newUsername);
        persistenceManager.writeUsers(users);
        scrollManager.updateUploaderId(oldUsername, newUsername);
        ActivityLogger.task(newUsername, "username changed from", oldUsername);
        return "SUCCESS";
    }
}

