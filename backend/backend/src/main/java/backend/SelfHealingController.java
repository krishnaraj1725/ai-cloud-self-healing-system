package backend;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SelfHealingController {

    @GetMapping("/api/self-healing/status")
    public Map<String, Object> getHealingStatus() {

        return Map.of(
            "system", "AI Cloud Self-Healing System",
            "healing_enabled", true,
            "recovery_status", "READY",
            "last_recovery", "No recovery performed yet",
            "timestamp", LocalDateTime.now().toString()
        );
    }
}
