package ma.student.k8s;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {
    private final String message;

    public HelloController(@Value("${app.message}") String message) {
        this.message = message;
    }

    @GetMapping("/api/hello")
    public Greeting hello() {
        return new Greeting(message, "UP");
    }

    public record Greeting(String message, String status) {}
}
