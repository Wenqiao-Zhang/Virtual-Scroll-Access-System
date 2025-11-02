package usermanagement;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RegistrationResultTest {

    @Test
    void enumValues_and_valueOf_should_work() {
        // make sure enum class loads fully
        RegistrationResult[] values = RegistrationResult.values();
        assertEquals(5, values.length);

        assertNotNull(RegistrationResult.valueOf("SUCCESS"));
        assertNotNull(RegistrationResult.valueOf("PASSWORD_TOO_SHORT"));

        assertEquals(RegistrationResult.SUCCESS, values[0]);
        assertTrue(values.toString() != null);
    }
}