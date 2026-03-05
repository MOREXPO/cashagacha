package com.cashagacha.api.controller;

import com.cashagacha.api.model.Figurine;
import com.cashagacha.api.model.UserProfile;
import com.cashagacha.api.service.GameService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping("/users/register")
    public Map<String, Object> register(@RequestParam @NotBlank String username) {
        UserProfile user = gameService.register(username);
        return Map.of(
                "userId", user.getId(),
                "username", user.getUsername(),
                "dailyPullsBase", user.getDailyPullsBase()
        );
    }

    @GetMapping("/catalog")
    public List<Figurine> catalog() {
        return gameService.getCatalog();
    }

    @PostMapping("/pulls/daily/{userId}")
    public Map<String, Object> dailyPull(@PathVariable String userId) {
        List<Figurine> pulled = gameService.pullDaily(userId);
        UserProfile user = gameService.getUser(userId);
        return Map.of(
                "pulled", pulled,
                "streakDays", user.getStreakDays(),
                "collectionSize", user.getCollectedFigurineIds().size()
        );
    }

    @PostMapping("/pulls/ad/{userId}")
    public Map<String, Object> adPull(@PathVariable String userId) {
        List<Figurine> pulled = gameService.pullByAd(userId);
        return Map.of("pulled", pulled, "type", "ad");
    }

    @PostMapping("/tasks/complete/{userId}")
    public Map<String, Object> completeTask(@PathVariable String userId,
                                            @RequestParam(defaultValue = "survey") String taskType) {
        return gameService.completeTask(userId, taskType);
    }

    @GetMapping("/users/{userId}/collection")
    public Map<String, Object> collection(@PathVariable String userId) {
        UserProfile user = gameService.getUser(userId);
        return Map.of(
                "userId", user.getId(),
                "username", user.getUsername(),
                "collectedIds", user.getCollectedFigurineIds(),
                "collectionSize", user.getCollectedFigurineIds().size(),
                "streakDays", user.getStreakDays()
        );
    }

    @GetMapping("/leaderboard")
    public List<Map<String, Object>> leaderboard() {
        return gameService.leaderboard();
    }

    @GetMapping("/events/active")
    public Map<String, Object> event() {
        return gameService.activeEvent();
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "service", "cashagacha-backend");
    }
}
