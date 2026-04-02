package br.com.dfcodelab.config;

import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;

import java.io.*;
import java.nio.file.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ConfigManager {

    private static final Path HOME_DIR = Paths.get(System.getProperty("user.home"), ".dfcodelab");
    private static final Path CONFIG_FILE = HOME_DIR.resolve("config.yaml");
    private static final Path PROGRESS_FILE = HOME_DIR.resolve("progress.json");
    private static final Path FILES_DIR = HOME_DIR.resolve("files");
    private static final Path CHALLENGES_DIR = HOME_DIR.resolve("challenges");

    private AppConfig config;

    public ConfigManager() {
        ensureDirectories();
        config = load();
    }

    public AppConfig getConfig() { return config; }
    public Path getHomeDir() { return HOME_DIR; }
    public Path getFilesDir() { return FILES_DIR; }
    public Path getChallengesDir() { return CHALLENGES_DIR; }
    public Path getProgressFile() { return PROGRESS_FILE; }

    private void ensureDirectories() {
        try {
            Files.createDirectories(HOME_DIR);
            Files.createDirectories(FILES_DIR);
            Files.createDirectories(CHALLENGES_DIR);
        } catch (IOException e) {
            System.err.println("Nao foi possivel criar diretorios: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private AppConfig load() {
        if (!Files.exists(CONFIG_FILE)) {
            var cfg = new AppConfig();
            save(cfg);
            return cfg;
        }
        try (Reader reader = Files.newBufferedReader(CONFIG_FILE)) {
            Yaml yaml = new Yaml();
            Map<String, Object> data = yaml.load(reader);
            if (data == null) return new AppConfig();

            var cfg = new AppConfig();
            if (data.get("editor") instanceof Map<?,?> editor) {
                if (editor.get("syntax") instanceof String s) cfg.setSyntax(s);
                if (editor.get("tab_size") instanceof Integer i) cfg.setTabSize(i);
                if (editor.get("line_numbers") instanceof Boolean b) cfg.setLineNumbers(b);
                if (editor.get("auto_save") instanceof Boolean b) cfg.setAutoSave(b);
            }
            if (data.get("execution") instanceof Map<?,?> exec) {
                if (exec.get("speed") instanceof Number n) cfg.setSpeed(n.doubleValue());
                if (exec.get("timeout") instanceof Number n) cfg.setTimeout(n.longValue());
                if (exec.get("max_history") instanceof Number n) cfg.setMaxHistory(n.intValue());
            }
            if (data.get("translation") instanceof Map<?,?> trans) {
                if (trans.get("language") instanceof String s) cfg.setTranslationLanguage(s);
                if (trans.get("auto_open") instanceof Boolean b) cfg.setTranslationAutoOpen(b);
            }
            if (data.get("challenges") instanceof Map<?,?> chal) {
                if (chal.get("external_paths") instanceof List<?> paths) {
                    cfg.setExternalChallengePaths(paths.stream().map(Object::toString).toList());
                }
            }
            return cfg;
        } catch (IOException e) {
            return new AppConfig();
        }
    }

    public void save(AppConfig cfg) {
        this.config = cfg;
        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        options.setPrettyFlow(true);
        Yaml yaml = new Yaml(options);

        Map<String, Object> data = new LinkedHashMap<>();
        Map<String, Object> editor = new LinkedHashMap<>();
        editor.put("syntax", cfg.getSyntax());
        editor.put("tab_size", cfg.getTabSize());
        editor.put("line_numbers", cfg.isLineNumbers());
        editor.put("auto_save", cfg.isAutoSave());
        data.put("editor", editor);

        Map<String, Object> execution = new LinkedHashMap<>();
        execution.put("speed", cfg.getSpeed());
        execution.put("timeout", cfg.getTimeout());
        execution.put("max_history", cfg.getMaxHistory());
        data.put("execution", execution);

        Map<String, Object> translation = new LinkedHashMap<>();
        translation.put("language", cfg.getTranslationLanguage());
        translation.put("auto_open", cfg.isTranslationAutoOpen());
        data.put("translation", translation);

        Map<String, Object> theme = new LinkedHashMap<>();
        theme.put("mode", cfg.getThemeMode());
        data.put("theme", theme);

        Map<String, Object> challenges = new LinkedHashMap<>();
        challenges.put("external_paths", cfg.getExternalChallengePaths());
        data.put("challenges", challenges);

        try (Writer writer = Files.newBufferedWriter(CONFIG_FILE)) {
            yaml.dump(data, writer);
        } catch (IOException e) {
            System.err.println("Erro ao salvar configuracao: " + e.getMessage());
        }
    }
}
