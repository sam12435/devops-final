package com.som.devops;

import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {
    private final JdbcTemplate jdbc;
    public HelloController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping("/")
    public String hello() { return "Hello World from Sam's Spring Boot application!"; }

    @GetMapping("/api/database")
    public Map<String, Object> database() {
        return Map.of("database", jdbc.execute((org.springframework.jdbc.core.ConnectionCallback<String>) c -> c.getMetaData().getDatabaseProductName()),
                      "connected", jdbc.queryForObject("SELECT 1", Integer.class) == 1);
    }

    @PostMapping("/api/messages")
    public Map<String, Object> add(@RequestParam("content") String content) {
        jdbc.update("INSERT INTO messages (content) VALUES (?)", content);
        return Map.of("saved", content);
    }

    @GetMapping("/api/messages")
    public Object messages() { return jdbc.queryForList("SELECT id, content FROM messages ORDER BY id"); }
}
