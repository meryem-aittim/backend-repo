package ma.emsi.devops;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ApiController {

    @Value("${APP_VERSION:1.0.0}")
    private String appVersion;

    @Value("${DB_HOST:db}")
    private String dbHost;

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("status", "UP");
        res.put("service", "backend");
        res.put("version", appVersion);
        res.put("dbHost", dbHost);
        res.put("timestamp", Instant.now().toString());
        return res;
    }
}
