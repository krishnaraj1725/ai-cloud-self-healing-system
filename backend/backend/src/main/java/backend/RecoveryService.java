
package backend;

import java.time.LocalDateTime;
import java.util.Map;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class RecoveryService {

    private final RestClient restClient;
    private final RecoveryEventLogger eventLogger;
    private final Counter selfHealingCounter;
    private final Counter anomalyCounter;

    public RecoveryService(
            RecoveryEventLogger eventLogger,
            MeterRegistry meterRegistry) {

        this.eventLogger = eventLogger;

        this.restClient = RestClient.builder()
                .baseUrl("http://10.57.185.235:8000")
                .build();

        this.selfHealingCounter =
                meterRegistry.counter("self_healing_total");

        this.anomalyCounter =
                meterRegistry.counter("self_healing_anomalies_total");
    }

    public Map<String, Object> evaluateSystem() {

        Map<String, Object> metrics = restClient.get()
                .uri("/api/metrics")
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});

        boolean anomaly = Boolean.TRUE.equals(
                metrics.get("anomaly_detected"));

        String recoveryStatus;
        String recoveryAction;

        selfHealingCounter.increment();

        if (anomaly) {
            anomalyCounter.increment();
            recoveryStatus = "SIMULATED";
            recoveryAction = "Anomaly detected. Recovery action simulated.";
        } else {
            recoveryStatus = "NOT_REQUIRED";
            recoveryAction = "System is normal. No recovery required.";
        }

        Map<String, Object> event = Map.of(
                "system", "AI Cloud Self-Healing System",
                "cpu_usage", metrics.get("cpu_usage"),
                "memory_usage", metrics.get("memory_usage"),
                "anomaly_detected", anomaly,
                "recovery_status", recoveryStatus,
                "recovery_action", recoveryAction,
                "timestamp", LocalDateTime.now().toString()
        );

        eventLogger.logEvent(event);

        return event;
    }
}
