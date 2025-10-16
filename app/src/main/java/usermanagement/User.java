package usermanagement;

public class User {

    public enum Role {
        GENERAL,
        ADMIN
    }

    private String username;
    private String email;
    private String fullName;
    private String phoneNumber;
    private String idKey;
    private String passwordHash;
    private Role role;  // GENERAL / ADMIN
    private boolean verified; 
    private String securityQuestion;   
    private String securityAnswer;

    public User(String username, String email, String fullName, String passwordHash, String securityQuestion, String securityAnswer) {
        this.username = username;
        this.email = email;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.idKey = idKey;
        this.securityQuestion = securityQuestion;
        this.securityAnswer = securityAnswer;
        this.passwordHash = passwordHash;
        this.role = Role.GENERAL;
        this.verified = false; 
    }

    // ===== Getters =====
    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getIdKey() {
        return idKey;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public boolean isVerified() {
        return verified;
    }
    public String getSecurityQuestion() { return securityQuestion; }  
    public String getSecurityAnswer() { return securityAnswer; }  

    // ===== Setters =====
    public void setUsername(String username) {
        this.username = username;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    void setRole(Role role) {
        this.role = (role == null ? Role.GENERAL : role);
    }

    void setIdKey(String idKey) {
        this.idKey = idKey;
    }

    public void setSecurityQuestion(String securityQuestion) { this.securityQuestion = securityQuestion; }  
    public void setSecurityAnswer(String securityAnswer) { this.securityAnswer = securityAnswer; }     

    public String displayLabel() {
        String name = (fullName != null && !fullName.isEmpty()) ? fullName : username;
        return name + " (" + role.name() + ")";
    }

    public static class UserView {
        public String username;
        public String fullName;
        public String role;
        public boolean verified;
        public String email;
        public String phoneNumber;
        public String idKey;
    }

    public UserView toView() {
        UserView v = new UserView();
        v.username = username;
        v.fullName = (fullName == null || fullName.isEmpty()) ? username : fullName;
        v.role = role.name();
        v.verified = verified;
        v.email = email;
        v.phoneNumber = phoneNumber;
        v.idKey = idKey;
        return v;
    }
}
