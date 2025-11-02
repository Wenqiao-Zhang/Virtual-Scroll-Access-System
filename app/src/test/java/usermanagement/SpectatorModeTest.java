package usermanagement;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SpectatorModeTest {

    private User makeAdmin() {
        User u = new User(
            "alice",
            "alice.admin@example.com",
            "Alice Admin",
            "passHASH",
            "0412 345 678",
            "Favourite colour?",
            "Blue"
        );
        u.setRole(User.Role.ADMIN);
        return u;
    }

    private User makeGeneral() {
        return new User(
            "bob",
            "bob@example.com",
            "Bob Carter",
            "passHASH",
            "0499 111 222",
            "First pet?",
            "Milo"
        );
    }

    @Test
    void testAdminDefaultViewIsAdmin() {
        SpectatorMode sm = new SpectatorMode(makeAdmin());
        assertEquals("ADMIN", sm.viewRole());
        assertTrue(sm.isAdminNormalView());
        assertFalse(sm.isOn());
    }

    @Test
    void testGeneralDefaultViewIsGeneral() {
        SpectatorMode sm = new SpectatorMode(makeGeneral());
        assertEquals("GENERAL", sm.viewRole());
        assertTrue(sm.isGeneralView());
        assertFalse(sm.isOn());
    }

    @Test
    void testEnterSpectatorAsGeneral() {
        SpectatorMode sm = new SpectatorMode(makeAdmin());
        sm.enter(SpectatorMode.As.GENERAL);
        assertTrue(sm.isOn());
        assertEquals("GENERAL", sm.viewRole());
        assertTrue(sm.isGeneralView());
        assertFalse(sm.isGuestView());
    }

    @Test
    void testEnterSpectatorAsGuest() {
        SpectatorMode sm = new SpectatorMode(makeAdmin());
        sm.enter(SpectatorMode.As.GUEST);
        assertTrue(sm.isOn());
        assertTrue(sm.isGuestView());
        assertEquals("GUEST", sm.viewRole());
    }

    @Test
    void testExitReturnsToAdminView() {
        SpectatorMode sm = new SpectatorMode(makeAdmin());
        sm.enter(SpectatorMode.As.GENERAL);
        sm.exit();
        assertFalse(sm.isOn());
        assertNull(sm.spectateAs());
        assertEquals("ADMIN", sm.viewRole());
    }

    @Test
    void testNonAdminCannotEnterSpectatorMode() {
        SpectatorMode sm = new SpectatorMode(makeGeneral());
        assertThrows(IllegalStateException.class, () -> sm.enter(SpectatorMode.As.GUEST));
    }

    @Test
    void testEnterNullModeThrows() {
        SpectatorMode sm = new SpectatorMode(makeAdmin());
        assertThrows(IllegalArgumentException.class, () -> sm.enter(null));
    }

    @Test
    void testGuestSpectatorCannotUploadWhenWritesDisabled() {
        SpectatorMode.ALLOW_SPECTATOR_WRITES = false;
        SpectatorMode sm = new SpectatorMode(makeAdmin());
        sm.enter(SpectatorMode.As.GUEST);
        assertFalse(sm.canUpload());
    }

    @Test
    void testGeneralSpectatorCannotUploadWhenWritesDisabled() {
        SpectatorMode.ALLOW_SPECTATOR_WRITES = false;
        SpectatorMode sm = new SpectatorMode(makeAdmin());
        sm.enter(SpectatorMode.As.GENERAL);
        assertFalse(sm.canUpload());
    }

    @Test
    void testSpectatorUploadAllowedWhenWritesEnabled() {
        SpectatorMode.ALLOW_SPECTATOR_WRITES = true;
        SpectatorMode sm = new SpectatorMode(makeAdmin());
        sm.enter(SpectatorMode.As.GENERAL);
        assertTrue(sm.canUpload());
    }

    @Test
    void testGeneralUserCanEditOnlyOwnProfile() {
        SpectatorMode.ALLOW_SPECTATOR_WRITES = true;
        SpectatorMode sm = new SpectatorMode(makeGeneral());
        assertTrue(sm.canEditOwnProfile("bob"));
        assertFalse(sm.canEditOwnProfile("alice"));
    }

    @Test
    void testAdminCanEditAnyoneOutsideSpectatorMode() {
        SpectatorMode sm = new SpectatorMode(makeAdmin());
        assertTrue(sm.canEditOwnProfile("someone"));
    }
}
