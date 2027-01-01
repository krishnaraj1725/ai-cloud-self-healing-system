package backend;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class RecoveryEventLogger {

    private final Path logFile = Path.of("logs", "recovery-events.csv");

    public RecoveryEventLogger() {
        try {
            Files.createDirectories(logFile.getParent());

            if (Files.notExists(logFile)) {
                Files.writeString(
                    logFile,
                    "timestamp,cpu_usage,memory_usage,anomaly_detected,recovery_status,recovery_action\n"
                );
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize recovery event log", e);
        }
    }

    public synchronized void logEvent(Map<String, Object> event) {
        String line = String.join(",",
            String.valueOf(event.get("timestamp")),
            String.valueOf(event.get("cpu_usage")),
            String.valueOf(event.get("memory_usage")),
            String.valueOf(event.get("anomaly_detected")),
            String.valueOf(event.get("recovery_status")),
            "\"" + String.valueOf(event.get("recovery_action")).replace("\"", "\"\"") + "\""
        ) + "\n";

        try {
            Files.writeString(
                logFile,
                line,
                java.nio.file.StandardOpenOption.CREATE,
                java.nio.file.StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            throw new RuntimeException("Could not save recovery event", e);
        }
    }

    public List<Map<String, Object>> getEvents() {
        try {
            List<String> lines = Files.readAllLines(logFile);
            List<Map<String, Object>> events = new ArrayList<>();

            for (int i = 1; i < lines.size(); i++) {
                String[] fields = lines.get(i).split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", 6);

                if (fields.length != 6) {
                    continue;
                }

                Map<String, Object> event = new LinkedHashMap<>();
                event.put("timestamp", fields[0]);
                event.put("cpu_usage", Double.parseDouble(fields[1]));
                event.put("memory_usage", Double.parseDouble(fields[2]));
                event.put("anomaly_detected", Boolean.parseBoolean(fields[3]));
                event.put("recovery_status", fields[4]);
                event.put("recovery_action",
                    fields[5].replaceAll("^\"|\"$", "").replace("\"\"", "\""));

                events.add(event);
            }

            return events;

        } catch (IOException e) {
            throw new RuntimeException("Could not read recovery events", e);
        }
    }
}
