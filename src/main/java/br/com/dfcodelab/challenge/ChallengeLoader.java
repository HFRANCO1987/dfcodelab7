package br.com.dfcodelab.challenge;

import br.com.dfcodelab.config.ConfigManager;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ChallengeLoader {

    private static final String[] BUILTIN_LEVELS = {
            "01-entrada-saida", "02-operacoes-basicas", "03-estruturas-decisao",
            "04-estruturas-repeticao", "05-acumuladores-contadores",
            "06-vetores-arrays", "07-matrizes", "08-exercicios-mistos"
    };

    private final ObjectMapper mapper = new ObjectMapper();
    private final ConfigManager configManager;

    public ChallengeLoader(ConfigManager configManager) {
        this.configManager = configManager;
    }

    public List<Challenge> loadAll() {
        List<Challenge> all = new ArrayList<>();
        all.addAll(loadBuiltin());
        all.addAll(loadExternal());
        all.sort(Comparator.comparing(Challenge::id));
        return all;
    }

    private List<Challenge> loadBuiltin() {
        List<Challenge> challenges = new ArrayList<>();
        for (String level : BUILTIN_LEVELS) {
            String basePath = "/challenges/" + level + "/";
            for (int i = 1; i <= 20; i++) {
                String resource = basePath + String.format("%02d.json", i);
                try (InputStream is = getClass().getResourceAsStream(resource)) {
                    if (is != null) {
                        challenges.add(mapper.readValue(is, Challenge.class));
                    }
                } catch (IOException e) {
                    // skip invalid files
                }
            }
        }
        return challenges;
    }

    private List<Challenge> loadExternal() {
        List<Challenge> challenges = new ArrayList<>();

        Path externalDir = configManager.getChallengesDir();
        loadFromDirectory(externalDir, challenges);

        for (String path : configManager.getConfig().getExternalChallengePaths()) {
            loadFromDirectory(Paths.get(path), challenges);
        }

        return challenges;
    }

    private void loadFromDirectory(Path dir, List<Challenge> challenges) {
        if (!Files.exists(dir)) return;
        try (var stream = Files.walk(dir)) {
            stream.filter(p -> p.toString().endsWith(".json"))
                    .forEach(p -> {
                        try {
                            challenges.add(mapper.readValue(p.toFile(), Challenge.class));
                        } catch (IOException e) {
                            // skip
                        }
                    });
        } catch (IOException e) {
            // skip
        }
    }
}
