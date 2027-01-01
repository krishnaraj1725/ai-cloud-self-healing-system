package backend;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/self-healing")
public class RecoveryEventController {

    private final RecoveryEventLogger eventLogger;

    public RecoveryEventController(RecoveryEventLogger eventLogger) {
        this.eventLogger = eventLogger;
    }

    @GetMapping("/events")
    public List<Map<String, Object>> getRecoveryEvents() {
        return eventLogger.getEvents();
    }
}
