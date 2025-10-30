import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AppTest {
    @Test
    public void testAppExists() {
        // TODO: Test that App class can be instantiated
        App app = new App();
        assertNotNull(app, "Expected new App() to create an instance");
    }
}