package usermanagement;

import org.junit.jupiter.api.*;
import java.io.*;
import java.nio.channels.ClosedByInterruptException;
import java.util.Scanner;
import static org.junit.jupiter.api.Assertions.*;

class GuestTest {

    @Test
    void getGuestId_has_prefix_and_is_unique() {
        Guest g1 = new Guest();
        Guest g2 = new Guest();
        assertTrue(g1.getGuestId().startsWith("G-"));
        assertTrue(g2.getGuestId().startsWith("G-"));
        assertNotEquals(g1.getGuestId(), g2.getGuestId());
    }

    @Test
    void displayLabel_is_constant_Guest() {
        assertEquals("Guest", new Guest().displayLabel());
    }

    @Test
    void showSpectatorPage_uses_name_or_Admin_fallback() {
        PrintStream old = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buf));
        try {
            Guest.showSpectatorPage("Alice");
            String s1 = buf.toString();
            assertTrue(s1.contains("Alice"));

            buf.reset();
            Guest.showSpectatorPage("");
            String s2 = buf.toString();
            assertTrue(s2.contains("Admin"));

            buf.reset();
            Guest.showSpectatorPage(null);
            String s3 = buf.toString();
            assertTrue(s3.contains("Admin"));
        } finally {
            System.setOut(old);
        }
    }

    @Test
    void startSession_exit_immediately_prints_exit_message() {
        Scanner scanner = new Scanner(new ByteArrayInputStream("0\n".getBytes()));

        PrintStream old = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buf));
        try {
            new Guest().startSession(scanner);
            String out = buf.toString();
            assertTrue(out.contains("[Guest Mode]"));
            assertTrue(out.contains("Exiting guest mode."));
        } finally {
            System.setOut(old);
        }
    }

    @Test
    void startSession_invalid_choice_then_exit_prints_warning() {
        Scanner scanner = new Scanner(new ByteArrayInputStream("xyz\n0\n".getBytes()));
        PrintStream old = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buf));
        try {
            new Guest().startSession(scanner);
            String out = buf.toString();
            assertTrue(out.contains("[Guest Mode] You cannot perform this action"));
            assertTrue(out.contains("Exiting guest mode."));
        } finally {
            System.setOut(old);
        }
    }

    @Test
    void startSession_view_scrolls_then_exit_hits_case1_path() {
        Scanner scanner = new Scanner(new ByteArrayInputStream("1\n0\n".getBytes()));

        InputStream oldIn = System.in;
        System.setIn(new ByteArrayInputStream("0\n".getBytes()));

        PrintStream oldOut = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buf));
        try {
            new Guest().startSession(scanner);
            String out = buf.toString();
            assertTrue(out.contains("Viewing scrolls..."));
            assertTrue(out.contains("Exiting guest mode."));
        } finally {
            System.setOut(oldOut);
        }
    }
}