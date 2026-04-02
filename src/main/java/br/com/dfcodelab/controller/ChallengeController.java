package br.com.dfcodelab.controller;

import br.com.dfcodelab.challenge.*;
import br.com.dfcodelab.config.ConfigManager;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

public class ChallengeController {

    private final ChallengeLoader loader;
    private final ProgressTracker progressTracker;
    private List<Challenge> allChallenges = new ArrayList<>();
    private Map<String, List<Challenge>> byLevel = new LinkedHashMap<>();
    private int selectedLevelIndex = 0;
    private int selectedChallengeIndex = 0;

    public ChallengeController(ConfigManager configManager) {
        this.loader = new ChallengeLoader(configManager);
        this.progressTracker = new ProgressTracker(configManager.getProgressFile());
        reload();
    }

    public void reload() {
        allChallenges = loader.loadAll();
        byLevel = new LinkedHashMap<>();
        for (var c : allChallenges) {
            byLevel.computeIfAbsent(c.level(), k -> new ArrayList<>()).add(c);
        }
    }

    public Map<String, List<Challenge>> getByLevel() { return byLevel; }
    public List<Challenge> getAllChallenges() { return allChallenges; }
    public ProgressTracker getProgressTracker() { return progressTracker; }
    public int getSelectedLevelIndex() { return selectedLevelIndex; }

    public void moveUp() {
        if (selectedLevelIndex > 0) selectedLevelIndex--;
    }

    public void moveDown() {
        if (selectedLevelIndex < byLevel.size() - 1) selectedLevelIndex++;
    }

    public String getSelectedLevel() {
        var keys = new ArrayList<>(byLevel.keySet());
        if (selectedLevelIndex < keys.size()) return keys.get(selectedLevelIndex);
        return null;
    }

    public List<Challenge> getSelectedLevelChallenges() {
        String level = getSelectedLevel();
        return level != null ? byLevel.getOrDefault(level, List.of()) : List.of();
    }

    public int getCompletedCount(String level) {
        var challenges = byLevel.getOrDefault(level, List.of());
        int count = 0;
        for (var c : challenges) {
            if (progressTracker.isCompleted(c.id())) count++;
        }
        return count;
    }

    public int getTotalCompleted() {
        int count = 0;
        for (var c : allChallenges) {
            if (progressTracker.isCompleted(c.id())) count++;
        }
        return count;
    }

    /** Arquivo no formato desafio-{id}.alg (ou .ptg). */
    public Optional<Challenge> findChallengeForDesafioFile(String fileName) {
        if (fileName == null || !fileName.startsWith("desafio-")) {
            return Optional.empty();
        }
        int dot = fileName.lastIndexOf('.');
        if (dot <= "desafio-".length()) return Optional.empty();
        String id = fileName.substring("desafio-".length(), dot);
        return allChallenges.stream().filter(c -> c.id().equals(id)).findFirst();
    }

    /** Após execução sem erro: valida testes automáticos e envia mensagens ao console. */
    public void maybeValidateAfterSuccessfulRun(String fileName, String source, long timeout,
                                                Consumer<String> consoleLine,
                                                Runnable onChallengePassed) {
        findChallengeForDesafioFile(fileName).ifPresent(ch -> {
            progressTracker.markAttempt(ch.id());
            var validator = new ChallengeValidator();
            boolean ok = validator.validate(source, ch, timeout).stream()
                    .allMatch(ChallengeValidator.Result::passed);
            if (ok) {
                progressTracker.markCompleted(ch.id(), progressTracker.getAttempts(ch.id()));
                consoleLine.accept("[ok] Desafio concluido: \"" + ch.title() + "\"");
                if (onChallengePassed != null) onChallengePassed.run();
            } else {
                consoleLine.accept("[i] Saida ainda nao confere com o esperado. Consulte os testes (F2).");
            }
        });
    }

    /** Primeiro desafio pendente ou em andamento na lista da categoria (ordem da lista). */
    public Optional<Challenge> getSuggestedChallenge(String levelKey) {
        var list = byLevel.getOrDefault(levelKey, List.of());
        for (var c : list) {
            String st = progressTracker.getStatus(c.id());
            if (!"completed".equals(st)) {
                return Optional.of(c);
            }
        }
        return Optional.empty();
    }
}
