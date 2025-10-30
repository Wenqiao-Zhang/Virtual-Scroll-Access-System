package usermanagement;

import loghistory.ActivityLogger;

public final class SpectatorMode {

    public static boolean ALLOW_SPECTATOR_WRITES = false;

    public enum As { GENERAL, GUEST }

    private final User actualUser;     
    private boolean on = false;       
    private As as = null;              

    public SpectatorMode(User actualUser) {
        if (actualUser == null) throw new IllegalArgumentException("actualUser cannot be null");
        this.actualUser = actualUser;
    }

    public String viewRole() {
        if (on) return (as == As.GENERAL) ? "GENERAL" : "GUEST";
        return (actualUser.getRole() == User.Role.ADMIN) ? "ADMIN" : "GENERAL";
    }

    public boolean isAdminNormalView() {
        return !on && actualUser.getRole() == User.Role.ADMIN;
    }

    public boolean isGeneralView() {
        return (!on && actualUser.getRole() == User.Role.GENERAL)
            || (on && as == As.GENERAL);
    }

    public boolean isGuestView() { return on && as == As.GUEST; }
    public boolean isOn() { return on; }
    public As spectateAs() { return as; }
    public User actualUser() { return actualUser; }

    public void enter(As as) {
        if (actualUser.getRole() != User.Role.ADMIN) {
            throw new IllegalStateException("Only admin can enter spectator mode.");
        }
        if (as == null) throw new IllegalArgumentException("Spectate target cannot be null.");
        this.as = as;
        this.on = true;
        ActivityLogger.task(actualUser.getUsername(), "entered spectator mode as", as.name());
    }

    public void exit() {
        this.as = null;
        this.on = false;
        ActivityLogger.task(actualUser.getUsername(), "exited spectator mode");
    }

    public boolean canSeeAdminPanel() {
        return isAdminNormalView();
    }

    public boolean canUpload() {
        if (on && !ALLOW_SPECTATOR_WRITES) return false;
        //return isGeneralView() || isAdminNormalView();
        return !isGuestView();
    }

    public boolean canDownload() {
        if (on && !ALLOW_SPECTATOR_WRITES) return false;
        return !isGuestView();
    }

    public boolean canEditOwnProfile(String ownerUsername) {
        if (on && !ALLOW_SPECTATOR_WRITES) return false;
        if (isGeneralView()) {
            return actualUser.getUsername().equalsIgnoreCase(ownerUsername);
        }
        return isAdminNormalView();
    }
}
