package ma.emsi.devops;

import org.junit.Test;
import static org.junit.Assert.assertTrue;

public class BackendApplicationTests {

    @Test
    public void healthJsonContainsUpAndBackend() {
        String json = BackendApplication.buildHealthJson();
        assertTrue(json.contains("\"status\":\"UP\""));
        assertTrue(json.contains("\"service\":\"backend\""));
    }
}
