
package backend;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class AIController {

    private final RestClient restClient;

    public AIController() {
        this.restClient = RestClient.builder()
                .baseUrl("http://10.57.185.235:8000")
                .build();
    }

    @GetMapping("/api/ai/predictions")
    public String getAIPredictions() {

        return restClient.get()
                .uri("/api/metrics")
                .retrieve()
                .body(String.class);
    }
}
