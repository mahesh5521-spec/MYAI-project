package org.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;

@SpringBootApplication
@RestController
@CrossOrigin(origins = "*")
public class Main {

    private static final String GROQ_API_KEY = System.getenv("GROQ_API_KEY");


    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    public String home() throws Exception {
        ClassPathResource resource = new ClassPathResource("static/index.html");
        if (!resource.exists()) {
            resource = new ClassPathResource("index.html");
        }
        return StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
    }

    @GetMapping("/api/ai/ask")
    public String askQuestion(@RequestParam String question) {
        try {
            String url = "https://api" + ".groq" + ".com/openai/v1/chat/completions";



            ObjectMapper mapper = new ObjectMapper();

            String aiName = "DEVA"; // <-- Ikkada mee AI ki pettalanukunna name rayandi

            String jsonBody = mapper.writeValueAsString(java.util.Map.of(
                    "model", "openai/gpt-oss-120b",
                    "messages", java.util.List.of(
                            java.util.Map.of("role", "system", "content", "Your name is " + aiName + ". Always introduce yourself as " + aiName + " when asked about your name or identity. Never say you are made by OpenAI or Groq."),
                            java.util.Map.of("role", "user", "content", question)
                    )
            ));



            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Bearer " + GROQ_API_KEY)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            JsonNode root = mapper.readTree(response.body());
            if (root.has("error")) {
                return "Groq API Error: " + root.path("error").path("message").asText();
            }
            return root.path("choices").get(0).path("message").path("content").asText();
        } catch (Exception e) {
            e.printStackTrace();
            return "Error: " + e.getClass().getSimpleName() + " - " + e.getMessage();
        }

    }
}