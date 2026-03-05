package com.cashagacha.api.service;

import com.cashagacha.api.model.Figurine;
import com.cashagacha.api.model.Rarity;
import com.cashagacha.api.model.UserProfile;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GameService {

    private final Map<String, UserProfile> users = new ConcurrentHashMap<>();
    private final List<Figurine> catalog = new ArrayList<>();
    private final Random random = new Random();

    public GameService() {
        seedCatalog();
    }

    private void seedCatalog() {
        catalog.addAll(List.of(
                new Figurine("f01", "Mochi Cat", Rarity.FIGURITA),
                new Figurine("f02", "Pixel Duck", Rarity.FIGURITA),
                new Figurine("f03", "Cloud Panda", Rarity.FIGURITA),
                new Figurine("u01", "Neon Fox", Rarity.UWU),
                new Figurine("u02", "Kawaii Shark", Rarity.UWU),
                new Figurine("e01", "Cyber Oni", Rarity.EPICO),
                new Figurine("e02", "Samurai Bunny", Rarity.EPICO),
                new Figurine("l01", "Dragon of Sakura", Rarity.LEGENDARIO)
        ));
    }

    public UserProfile register(String username) {
        String id = UUID.randomUUID().toString();
        UserProfile profile = new UserProfile(id, username);
        users.put(id, profile);
        return profile;
    }

    public List<Figurine> getCatalog() {
        return catalog;
    }

    public UserProfile getUser(String userId) {
        return Optional.ofNullable(users.get(userId))
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
    }

    public List<Figurine> pullDaily(String userId) {
        UserProfile user = getUser(userId);
        updateStreak(user);
        int pulls = user.getDailyPullsBase() + streakBonus(user.getStreakDays());
        return doPulls(user, pulls);
    }

    public List<Figurine> pullByAd(String userId) {
        UserProfile user = getUser(userId);
        if (user.getAdPullsToday() >= 3) {
            throw new IllegalArgumentException("Límite de tiradas por anuncios alcanzado (3/día)");
        }
        user.setAdPullsToday(user.getAdPullsToday() + 1);
        return doPulls(user, 1);
    }

    public Map<String, Object> completeTask(String userId, String taskType) {
        UserProfile user = getUser(userId);
        int rewarded = switch (taskType.toLowerCase()) {
            case "survey" -> 2;
            case "share" -> 1;
            case "invite" -> 3;
            default -> 1;
        };

        user.setTotalPulls(user.getTotalPulls() + rewarded);
        return Map.of(
                "task", taskType,
                "rewardedPulls", rewarded,
                "message", "Tarea completada"
        );
    }

    public List<Map<String, Object>> leaderboard() {
        return users.values().stream()
                .sorted(Comparator.comparingInt((UserProfile u) -> u.getCollectedFigurineIds().size()).reversed())
                .limit(20)
                .map(u -> Map.of(
                        "userId", u.getId(),
                        "username", u.getUsername(),
                        "collectionSize", u.getCollectedFigurineIds().size(),
                        "streakDays", u.getStreakDays()
                ))
                .toList();
    }

    public Map<String, Object> activeEvent() {
        return Map.of(
                "eventName", "Sakura Night",
                "theme", "colección temporal primavera",
                "reward", "10 tiradas + posibilidad de premio temático",
                "endsInDays", 7
        );
    }

    private List<Figurine> doPulls(UserProfile user, int pulls) {
        List<Figurine> result = new ArrayList<>();
        for (int i = 0; i < pulls; i++) {
            Figurine figurine = rollFigurine();
            result.add(figurine);
            user.getCollectedFigurineIds().add(figurine.id());
        }
        user.setTotalPulls(user.getTotalPulls() + pulls);
        user.setLastPullDate(LocalDate.now());
        return result;
    }

    private Figurine rollFigurine() {
        int p = random.nextInt(100);
        Rarity rarity;
        if (p < 55) rarity = Rarity.FIGURITA;
        else if (p < 85) rarity = Rarity.UWU;
        else if (p < 97) rarity = Rarity.EPICO;
        else rarity = Rarity.LEGENDARIO;

        List<Figurine> pool = catalog.stream().filter(f -> f.rarity() == rarity).toList();
        return pool.get(random.nextInt(pool.size()));
    }

    private void updateStreak(UserProfile user) {
        LocalDate today = LocalDate.now();
        LocalDate last = user.getLastPullDate();
        if (last == null) {
            user.setStreakDays(1);
            user.setAdPullsToday(0);
            return;
        }

        if (last.equals(today.minusDays(1))) {
            user.setStreakDays(user.getStreakDays() + 1);
            user.setAdPullsToday(0);
        } else if (!last.equals(today)) {
            user.setStreakDays(1);
            user.setAdPullsToday(0);
        }
    }

    private int streakBonus(int streakDays) {
        if (streakDays >= 30) return 3;
        if (streakDays >= 14) return 2;
        if (streakDays >= 7) return 1;
        return 0;
    }
}
