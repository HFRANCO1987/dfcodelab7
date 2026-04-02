package br.com.dfcodelab.fx;

import br.com.dfcodelab.challenge.Challenge;
import br.com.dfcodelab.challenge.TestCase;
import br.com.dfcodelab.controller.ChallengeController;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class ChallengesPane extends VBox {

    private static final Map<String, String> LEVEL_DISPLAY_NAMES = new LinkedHashMap<>();
    static {
        LEVEL_DISPLAY_NAMES.put("01-entrada-saida", "Entrada e Saida");
        LEVEL_DISPLAY_NAMES.put("02-operacoes-basicas", "Operacoes Basicas");
        LEVEL_DISPLAY_NAMES.put("03-condicionais", "Condicionais");
        LEVEL_DISPLAY_NAMES.put("04-repeticao", "Repeticao");
        LEVEL_DISPLAY_NAMES.put("05-vetores", "Vetores");
        LEVEL_DISPLAY_NAMES.put("06-matrizes", "Matrizes");
        LEVEL_DISPLAY_NAMES.put("07-funcoes", "Funcoes");
        LEVEL_DISPLAY_NAMES.put("08-strings", "Strings");
        LEVEL_DISPLAY_NAMES.put("09-avancado", "Avancado");
    }

    private final ChallengeController challengeController;
    private final EditorPane editorPane;

    private final ListView<String> categoryList;
    private final ListView<String> challengeList;
    private final VBox detailArea;

    private final List<String> levelKeys = new ArrayList<>();
    private List<Challenge> currentChallenges = new ArrayList<>();
    private Consumer<Challenge> onChallengeSelected;

    public ChallengesPane(ChallengeController challengeController, EditorPane editorPane) {
        this.challengeController = challengeController;
        this.editorPane = editorPane;
        getStyleClass().add("challenges-pane");
        setSpacing(6);
        setPadding(new Insets(6));

        Label title = new Label("Desafios");
        title.getStyleClass().add("pane-title");

        categoryList = new ListView<>();
        categoryList.getStyleClass().add("challenge-category-list");
        categoryList.setPrefHeight(120);

        challengeList = new ListView<>();
        challengeList.getStyleClass().add("challenge-item-list");
        VBox.setVgrow(challengeList, Priority.ALWAYS);

        detailArea = new VBox(4);
        detailArea.getStyleClass().add("challenge-detail");
        detailArea.setPadding(new Insets(6));
        detailArea.setVisible(false);
        detailArea.setManaged(false);

        populateCategories();

        categoryList.getSelectionModel().selectedIndexProperty().addListener((obs, oldVal, newVal) -> {
            int idx = newVal.intValue();
            if (idx >= 0 && idx < levelKeys.size()) {
                populateChallengeList(levelKeys.get(idx));
            }
        });

        challengeList.getSelectionModel().selectedIndexProperty().addListener((obs, oldVal, newVal) -> {
            int idx = newVal.intValue();
            if (idx >= 0 && idx < currentChallenges.size()) {
                showDetail(currentChallenges.get(idx));
            }
        });

        challengeList.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                loadSelectedChallenge();
            }
        });

        challengeList.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                loadSelectedChallenge();
            }
        });

        getChildren().addAll(title, categoryList, challengeList, detailArea);
    }

    private void populateCategories() {
        levelKeys.clear();
        categoryList.getItems().clear();

        Map<String, List<Challenge>> byLevel = challengeController.getByLevel();
        for (String key : byLevel.keySet()) {
            levelKeys.add(key);
            String displayName = LEVEL_DISPLAY_NAMES.getOrDefault(key, formatLevelKey(key));
            int completed = challengeController.getCompletedCount(key);
            int total = byLevel.get(key).size();
            categoryList.getItems().add(displayName + " (" + completed + "/" + total + ")");
        }
    }

    private void populateChallengeList(String levelKey) {
        challengeList.getItems().clear();
        currentChallenges = challengeController.getByLevel().getOrDefault(levelKey, List.of());

        for (int i = 0; i < currentChallenges.size(); i++) {
            Challenge c = currentChallenges.get(i);
            String status = challengeController.getProgressTracker().getStatus(c.id());
            String icon = switch (status) {
                case "completed" -> "\u2714";
                case "in_progress" -> "\u25C6";
                default -> "\u25CB";
            };
            challengeList.getItems().add(icon + " " + (i + 1) + ". " + c.title());
        }

        detailArea.setVisible(false);
        detailArea.setManaged(false);
    }

    public void setOnChallengeSelected(Consumer<Challenge> listener) {
        this.onChallengeSelected = listener;
    }

    private void showDetail(Challenge challenge) {
        if (onChallengeSelected != null) {
            onChallengeSelected.accept(challenge);
        }
        detailArea.getChildren().clear();

        Label titleLabel = new Label(challenge.title());
        titleLabel.getStyleClass().add("challenge-detail-title");
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Label descLabel = new Label(challenge.description());
        descLabel.setWrapText(true);
        descLabel.getStyleClass().add("challenge-detail-desc");

        detailArea.getChildren().addAll(titleLabel, descLabel);

        if (challenge.hint() != null && !challenge.hint().isBlank()) {
            Label hintLabel = new Label("Dica: " + challenge.hint());
            hintLabel.setWrapText(true);
            hintLabel.getStyleClass().add("challenge-detail-hint");
            hintLabel.setStyle("-fx-text-fill: #ffcc00;");
            detailArea.getChildren().add(hintLabel);
        }

        if (challenge.testCases() != null && !challenge.testCases().isEmpty()) {
            Label testTitle = new Label("Casos de teste:");
            testTitle.getStyleClass().add("challenge-detail-test-title");
            testTitle.setStyle("-fx-font-weight: bold;");
            detailArea.getChildren().add(testTitle);

            for (int i = 0; i < challenge.testCases().size(); i++) {
                TestCase tc = challenge.testCases().get(i);
                String inputStr = tc.input() != null ? String.join(", ", tc.input()) : "-";
                String outputStr = tc.expectedOutput() != null ? String.join(", ", tc.expectedOutput()) : "-";
                Label tcLabel = new Label("  #" + (i + 1) + "  Entrada: [" + inputStr + "]  Saida: [" + outputStr + "]");
                tcLabel.getStyleClass().add("challenge-detail-test-case");
                detailArea.getChildren().add(tcLabel);
            }
        }

        detailArea.setVisible(true);
        detailArea.setManaged(true);
    }

    private void loadSelectedChallenge() {
        int idx = challengeList.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= currentChallenges.size()) return;

        Challenge challenge = currentChallenges.get(idx);

        String starterCode = "";
        if (challenge.starterCode() != null) {
            starterCode = challenge.starterCode().getOrDefault("dfcode",
                    challenge.starterCode().getOrDefault("portugol", ""));
        }

        editorPane.setSourceCode(starterCode);
        editorPane.getEditorController().setFileName("desafio-" + challenge.id() + ".alg");

        challengeController.getProgressTracker().markInProgress(challenge.id());
    }

    public void refresh() {
        challengeController.reload();
        populateCategories();

        int selectedCat = categoryList.getSelectionModel().getSelectedIndex();
        if (selectedCat >= 0 && selectedCat < levelKeys.size()) {
            populateChallengeList(levelKeys.get(selectedCat));
        }
    }

    private static String formatLevelKey(String key) {
        if (key.length() > 3 && key.charAt(2) == '-') {
            key = key.substring(3);
        }
        return key.replace("-", " ").substring(0, 1).toUpperCase()
                + key.replace("-", " ").substring(1);
    }
}
