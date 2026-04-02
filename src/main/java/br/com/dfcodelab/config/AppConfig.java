package br.com.dfcodelab.config;

import java.util.ArrayList;
import java.util.List;

public class AppConfig {
    private String syntax = "visualg";
    private int tabSize = 4;
    private boolean lineNumbers = true;
    private boolean autoSave = true;
    private double speed = 1.0;
    private long timeout = 30000;
    private int maxHistory = 100;
    private String translationLanguage = "java";
    private boolean translationAutoOpen = false;
    /** matrix (padrão produto) | classic (IDE neutro). "dark" tratado como matrix. */
    private String themeMode = "matrix";
    private List<String> externalChallengePaths = new ArrayList<>();

    public String getSyntax() { return syntax; }
    public void setSyntax(String syntax) { this.syntax = syntax; }
    public int getTabSize() { return tabSize; }
    public void setTabSize(int tabSize) { this.tabSize = tabSize; }
    public boolean isLineNumbers() { return lineNumbers; }
    public void setLineNumbers(boolean lineNumbers) { this.lineNumbers = lineNumbers; }
    public boolean isAutoSave() { return autoSave; }
    public void setAutoSave(boolean autoSave) { this.autoSave = autoSave; }
    public double getSpeed() { return speed; }
    public void setSpeed(double speed) { this.speed = speed; }
    public long getTimeout() { return timeout; }
    public void setTimeout(long timeout) { this.timeout = timeout; }
    public int getMaxHistory() { return maxHistory; }
    public void setMaxHistory(int maxHistory) { this.maxHistory = maxHistory; }
    public String getTranslationLanguage() { return translationLanguage; }
    public void setTranslationLanguage(String lang) { this.translationLanguage = lang; }
    public boolean isTranslationAutoOpen() { return translationAutoOpen; }
    public void setTranslationAutoOpen(boolean auto) { this.translationAutoOpen = auto; }
    public String getThemeMode() { return themeMode; }
    public void setThemeMode(String mode) { this.themeMode = mode; }
    public List<String> getExternalChallengePaths() { return externalChallengePaths; }
    public void setExternalChallengePaths(List<String> paths) { this.externalChallengePaths = paths; }
}
