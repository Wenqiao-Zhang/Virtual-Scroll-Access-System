package usermanagement;

import org.junit.jupiter.api.*;
import scrollmanagement.Scroll;

import java.io.*;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

class MenuTest {

    // Helper: invoke private Menu.previewScroll(Scroll)
    private void callPreviewScroll(Scroll scroll) throws Exception {
        Method m = Menu.class.getDeclaredMethod("previewScroll", Scroll.class);
        m.setAccessible(true);
        m.invoke(null, scroll);
    }

    @Test
    void testPreviewScroll_ShowsMetadataEvenIfFileMissing() throws Exception {
        File fakeFile = new File("no_such_file.txt");
        Scroll scroll = new Scroll("TestScroll", "user123", fakeFile);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));

        callPreviewScroll(scroll);

        String output = out.toString();
        assertTrue(output.contains("TestScroll"));
        assertTrue(output.contains("Uploader: user123"));
        assertTrue(output.contains("[File not found]"));
    }

    @Test
    void testPreviewScroll_ShowsContentWhenFileExists() throws Exception {
        File temp = File.createTempFile("scroll_test", ".txt");
        temp.deleteOnExit();
        try (FileWriter w = new FileWriter(temp)) {
            w.write("Line A\nLine B\nLine C\n");
        }
        Scroll scroll = new Scroll("Example", "alice", temp);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));

        callPreviewScroll(scroll);

        String output = out.toString();
        assertTrue(output.contains("Example"));
        assertTrue(output.contains("alice"));
        assertTrue(output.contains("Line A"));
        assertTrue(output.contains("Line B"));
        assertTrue(output.contains("Line C"));
    }
}
