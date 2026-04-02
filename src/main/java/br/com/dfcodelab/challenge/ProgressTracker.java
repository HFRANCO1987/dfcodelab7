package br.com.dfcodelab.challenge;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class ProgressTracker {

    private final Path progressFile;
    private final ObjectMapper mapper;
    private ProgressData data;

    public ProgressTracker(Path progressFile) {
        this.progressFile = progressFile;
        this.mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        this.data = load();
    }

    public boolean isCompleted(String challengeId) {
        var entry = data.challenges.get(challengeId);
        return entry != null && "completed".equals(entry.status);
    }

    public void markCompleted(String challengeId, int attempts) {
        var entry = data.challenges.computeIfAbsent(challengeId, k -> new ChallengeProgress());
        entry.status = "completed";
        entry.attempts = attempts;
        entry.completedAt = LocalDate.now().toString();
        data.stats.totalCompleted = (int) data.challenges.values().stream()
                .filter(e -> "completed".equals(e.status)).count();
        save();
    }

    public void markAttempt(String challengeId) {
        var entry = data.challenges.computeIfAbsent(challengeId, k -> new ChallengeProgress());
        if (!"completed".equals(entry.status)) {
            entry.status = "in_progress";
        }
        entry.attempts++;
        save();
    }

    /** Carregou exercicio no editor: em andamento sem contar tentativa de execução. */
    public void markInProgress(String challengeId) {
        var entry = data.challenges.computeIfAbsent(challengeId, k -> new ChallengeProgress());
        if (!"completed".equals(entry.status)) {
            entry.status = "in_progress";
        }
        save();
    }

    public int getAttempts(String challengeId) {
        var entry = data.challenges.get(challengeId);
        return entry != null ? entry.attempts : 0;
    }

    public String getStatus(String challengeId) {
        var entry = data.challenges.get(challengeId);
        return entry != null ? entry.status : "pending";
    }

    public void resetAll() {
        data = new ProgressData();
        save();
    }

    public void resetChallenge(String challengeId) {
        data.challenges.remove(challengeId);
        data.stats.totalCompleted = (int) data.challenges.values().stream()
                .filter(e -> "completed".equals(e.status)).count();
        save();
    }

    private ProgressData load() {
        if (Files.exists(progressFile)) {
            try {
                return mapper.readValue(progressFile.toFile(), ProgressData.class);
            } catch (IOException e) {
                // corrupt file, start fresh
            }
        }
        return new ProgressData();
    }

    private void save() {
        try {
            Files.createDirectories(progressFile.getParent());
            mapper.writeValue(progressFile.toFile(), data);
        } catch (IOException e) {
            System.err.println("Erro ao salvar progresso: " + e.getMessage());
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class ProgressData {
        public Map<String, ChallengeProgress> challenges = new LinkedHashMap<>();
        public Stats stats = new Stats();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class ChallengeProgress {
        public String status = "pending";
        public int attempts = 0;
        public String completedAt;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    static class Stats {
        public int totalCompleted = 0;
        public int streakDays = 0;
        public int totalTimeMinutes = 0;
    }
}
